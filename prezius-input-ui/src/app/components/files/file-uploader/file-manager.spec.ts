import { TestBed } from '@angular/core/testing';
import { QdNotificationsService } from '@quadrel-enterprise-ui/framework';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { of } from 'rxjs';
import { FileManager } from './file-manager';
import { InputService } from '../../../services/input.service';
import { PreziusDocument } from '../../../models/PreziusDocument';

describe('FileManager', (): void => {
  let fileManager: FileManager;
  let inputService: jest.Mocked<Partial<InputService>>;
  let authorizationService: jest.Mocked<Partial<QdAuthorizationService>>;
  let notificationsService: jest.Mocked<Partial<QdNotificationsService>>;

  const mockDocument: PreziusDocument = {
    documentId: 'doc-123',
    locked: false,
    files: [],
    documentType: 'MATERIAL_CERTIFICATE'
  } as PreziusDocument;

  const mockFile = new File(['content'], 'test.pdf');

  const mockCollectedFile = { id: 'file-456', name: 'test.pdf', size: 100, type: 'application/pdf', downloadUrl: '' };

  beforeEach((): void => {
    inputService = {
      deleteFile: jest.fn().mockReturnValue(of(true)),
      uploadFile: jest.fn().mockReturnValue(of({ progress: 100 }))
    };
    authorizationService = {
      hasRole: jest.fn()
    };
    notificationsService = {
      add: jest.fn()
    };

    TestBed.configureTestingModule({
      providers: [
        FileManager,
        { provide: InputService, useValue: inputService },
        { provide: QdAuthorizationService, useValue: authorizationService },
        { provide: QdNotificationsService, useValue: notificationsService }
      ]
    });

    fileManager = TestBed.inject(FileManager);
    fileManager.setPreziusDocument(mockDocument);
  });

  describe('delete', (): void => {
    it('when no deleteRoleFilter is set, then it deletes the file directly', (done): void => {
      fileManager.delete(mockCollectedFile).subscribe((result): void => {
        expect(result).toBe(true);
        expect(inputService.deleteFile).toHaveBeenCalledWith('file-456');
        expect(authorizationService.hasRole).not.toHaveBeenCalled();
        done();
      });
    });

    it('when deleteRoleFilter is set and user has the role, then it deletes the file', (done): void => {
      fileManager.setDeleteRoleFilter({ system: 'prezius', resource: 'certificate', operation: 'delete' });
      authorizationService.hasRole.mockReturnValue(of(true));

      fileManager.delete(mockCollectedFile).subscribe((result): void => {
        expect(result).toBe(true);
        expect(authorizationService.hasRole).toHaveBeenCalledWith({
          system: 'prezius',
          resource: 'certificate',
          operation: 'delete'
        });
        expect(inputService.deleteFile).toHaveBeenCalledWith('file-456');
        expect(notificationsService.add).not.toHaveBeenCalled();
        done();
      });
    });

    it('when deleteRoleFilter is set and user lacks the role, then it shows a notification and does not delete', (done): void => {
      fileManager.setDeleteRoleFilter({ system: 'prezius', resource: 'certificate', operation: 'delete' });
      authorizationService.hasRole.mockReturnValue(of(false));

      fileManager.delete(mockCollectedFile).subscribe((result): void => {
        expect(result).toBe(false);
        expect(inputService.deleteFile).not.toHaveBeenCalled();
        expect(notificationsService.add).toHaveBeenCalledWith('doc-123', {
          state: 'warning',
          i18n: 'i18n.prezius.input.notifications.delete-not-allowed'
        });
        done();
      });
    });
  });

  describe('preziusFileToQdCollectedFile', (): void => {
    it('should map a PreziusFile to a QdCollectedFile', (): void => {
      const preziusFile = { fileId: 'abc', fileName: 'report.pdf', fileSize: 2048 };

      const result = FileManager.preziusFileToQdCollectedFile(preziusFile as any);

      expect(result.id).toBe('abc');
      expect(result.name).toBe('report.pdf');
      expect(result.size).toBe(2048);
      expect(result.type).toBeUndefined();
      expect(result.downloadUrl).toContain('files/abc');
    });
  });

  describe('upload', (): void => {
    it('when no details are provided, then publishForBusinessPartner is false', (): void => {
      fileManager.upload(mockFile).subscribe();

      expect(inputService.uploadFile).toHaveBeenCalledWith(mockFile, 'doc-123', false);
    });

    it('when classification metadata is EXTERN, then publishForBusinessPartner is true', (): void => {
      fileManager.upload(mockFile, { metadata: { classification: 'EXTERN' } }).subscribe();

      expect(inputService.uploadFile).toHaveBeenCalledWith(mockFile, 'doc-123', true);
    });

    it('when classification metadata is INTERN, then publishForBusinessPartner is false', (): void => {
      fileManager.upload(mockFile, { metadata: { classification: 'INTERN' } }).subscribe();

      expect(inputService.uploadFile).toHaveBeenCalledWith(mockFile, 'doc-123', false);
    });

    it('when metadata does not contain classification, then publishForBusinessPartner is false', (): void => {
      fileManager.upload(mockFile, { metadata: {} }).subscribe();

      expect(inputService.uploadFile).toHaveBeenCalledWith(mockFile, 'doc-123', false);
    });
  });

  describe('fileCount$', (): void => {
    it('when setPreziusDocument is called, then it seeds the file count from the document files', (done): void => {
      fileManager.setPreziusDocument({ ...mockDocument, files: [{ fileId: 'a' }, { fileId: 'b' }] } as PreziusDocument);

      fileManager.fileCount$.subscribe((count): void => {
        expect(count).toBe(2);
        done();
      });
    });

    it('when setPreziusDocument is called with no files, then the file count is 0', (done): void => {
      fileManager.setPreziusDocument({ ...mockDocument, files: undefined } as PreziusDocument);

      fileManager.fileCount$.subscribe((count): void => {
        expect(count).toBe(0);
        done();
      });
    });

    it('when a file upload completes, then the file count is incremented', (done): void => {
      inputService.uploadFile.mockReturnValue(of({ progress: 100, collectedFile: mockCollectedFile }));

      fileManager.upload(mockFile).subscribe((): void => {
        fileManager.fileCount$.subscribe((count): void => {
          expect(count).toBe(1);
          done();
        });
      });
    });

    it('when an upload progress event is not yet complete, then the file count is not incremented', (done): void => {
      inputService.uploadFile.mockReturnValue(of({ progress: 50 }));

      fileManager.upload(mockFile).subscribe((): void => {
        fileManager.fileCount$.subscribe((count): void => {
          expect(count).toBe(0);
          done();
        });
      });
    });

    it('when a file is successfully deleted, then the file count is decremented', (done): void => {
      fileManager.setPreziusDocument({ ...mockDocument, files: [{ fileId: 'a' }] } as PreziusDocument);

      fileManager.delete(mockCollectedFile).subscribe((): void => {
        fileManager.fileCount$.subscribe((count): void => {
          expect(count).toBe(0);
          done();
        });
      });
    });

    it('when a file is not deleted, then the file count is not decremented below 0', (done): void => {
      inputService.deleteFile.mockReturnValue(of(false));

      fileManager.delete(mockCollectedFile).subscribe((): void => {
        fileManager.fileCount$.subscribe((count): void => {
          expect(count).toBe(0);
          done();
        });
      });
    });
  });
});
