import { HttpEventType, HttpResponse } from '@angular/common/http';
import { InputService } from './input.service';
import { TestBed } from '@angular/core/testing';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { readJsonFile } from '../test/test-utils';
import { mockAuthorizationService } from '../test/service-mocks';
import { DocumentType } from '../models/enums/DocumentType';
import { DeleteFileByIdService } from '../modules/openapi/api/delete-file-by-id.service';
import { FilesService } from '../modules/openapi/api/files.service';
import { GetFileApiService } from '../modules/openapi/api/get-file-api.service';
import { QdNotificationsService } from '@quadrel-enterprise-ui/framework';
import { firstValueFrom, from, of, take, throwError } from 'rxjs';
import { PreziusDocument } from '../models/PreziusDocument';
import { PreziusFile } from '../models/PreziusFile';
import { FileManager } from '../components/files/file-uploader/file-manager';
import { DocumentsService } from '../modules/openapi';

// Mock FileManager static method
jest.mock('../components/files/file-uploader/file-manager', () => ({
  FileManager: {
    preziusFileToQdCollectedFile: jest.fn(preziusFile => ({
      id: preziusFile.fileId,
      type: undefined,
      name: preziusFile.fileName,
      size: preziusFile.fileSize,
      downloadUrl: `files/${preziusFile.fileId}`
    }))
  }
}));

describe('InputService', (): void => {
  let serviceUnderTest: InputService;
  let documentsService: jest.Mocked<DocumentsService>;
  let filesService: jest.Mocked<FilesService>;
  let getFileApiService: jest.Mocked<GetFileApiService>;
  let deleteFileByIdService: jest.Mocked<DeleteFileByIdService>;
  let notificationsService: jest.Mocked<QdNotificationsService>;

  beforeEach((): void => {
    const documentsServiceMock = {
      getDocument: jest.fn(),
      getDocuments: jest.fn()
    };
    const filesServiceMock = {
      uploadFile: jest.fn()
    };
    const getFileApiServiceMock = {
      downloadFile: jest.fn()
    };
    const deleteFileByIdServiceMock = {
      deleteFile: jest.fn()
    };
    const notificationsServiceMock = {
      add: jest.fn()
    };

    TestBed.configureTestingModule({
      imports: [],
      providers: [
        InputService,
        { provide: DocumentsService, useValue: documentsServiceMock },
        { provide: FilesService, useValue: filesServiceMock },
        { provide: GetFileApiService, useValue: getFileApiServiceMock },
        { provide: DeleteFileByIdService, useValue: deleteFileByIdServiceMock },
        { provide: QdNotificationsService, useValue: notificationsServiceMock },
        { provide: QdAuthorizationService, useValue: mockAuthorizationService }
      ]
    });

    serviceUnderTest = TestBed.inject(InputService);
    documentsService = TestBed.inject(DocumentsService) as jest.Mocked<DocumentsService>;
    filesService = TestBed.inject(FilesService) as jest.Mocked<FilesService>;
    getFileApiService = TestBed.inject(GetFileApiService) as jest.Mocked<GetFileApiService>;
    deleteFileByIdService = TestBed.inject(DeleteFileByIdService) as jest.Mocked<DeleteFileByIdService>;
    notificationsService = TestBed.inject(QdNotificationsService) as jest.Mocked<QdNotificationsService>;

    // Clear all mock calls between tests
    jest.clearAllMocks();
  });

  describe('fetchDocument', () => {
    it('should call getDocument service with correct parameters and return document', async () => {
      const documentType = DocumentType.MATERIAL_CERTIFICATE;
      const correlationId = 'c5d741a5-3649-4a5e-a542-665b27ef9bc6';
      const mockResponse: PreziusDocument = readJsonFile('/response/get_document_by_type_response.json');
      serviceUnderTest.correlationId = correlationId;

      documentsService.getDocument.mockReturnValue(of(mockResponse) as any);

      const result = await firstValueFrom(serviceUnderTest.fetchDocument(documentType));

      expect(result).toEqual(mockResponse);
      expect(result.documentId).toBe('3fa85f64-5717-4562-b3fc-2c963f66afa6');
      expect(result.documentType).toBe(documentType);
      expect(result.files).toHaveLength(1);
      expect(result.files[0].documentId).toBe('3fa85f64-5717-4562-b3fc-2c963f66afa6');
      expect(result.files[0].fileId).toBe('441877c9-9853-446a-a1f1-48e1e8f331d7');
      expect(result.files[0].fileName).toBe('file.pdf');
      expect(result.files[0].fileSize).toBe(4);
      expect(documentsService.getDocument).toHaveBeenCalledWith(correlationId, documentType);
      expect(documentsService.getDocument).toHaveBeenCalledTimes(1);
    });

    it('should update documents$ BehaviorSubject with fetched document', async () => {
      const documentType = DocumentType.DRAWING;
      const mockResponse: PreziusDocument = {
        documentId: 'doc-123',
        files: [],
        documentType: documentType
      };
      serviceUnderTest.correlationId = 'test-correlation-id';

      documentsService.getDocument.mockReturnValue(of(mockResponse) as any);

      await firstValueFrom(serviceUnderTest.fetchDocument(documentType));

      const documentsMap = await firstValueFrom(serviceUnderTest.documents$.pipe(take(1)));
      expect(documentsMap.has(documentType)).toBe(true);
      expect(documentsMap.get(documentType)).toEqual(mockResponse);
    });

    it('should update existing document in documents$ when called multiple times', async () => {
      const documentType = DocumentType.DRAWING;
      serviceUnderTest.correlationId = 'test-correlation-id';

      const firstDocument: PreziusDocument = {
        documentId: 'doc-123',
        files: [],
        documentType: documentType
      };

      const updatedDocument: PreziusDocument = {
        documentId: 'doc-123',
        files: [
          {
            fileId: 'file-456',
            fileName: 'test.pdf',
            fileSize: 100,
            documentId: 'doc-123'
          }
        ],
        documentType: documentType
      };

      documentsService.getDocument.mockReturnValueOnce(of(firstDocument) as any);
      await firstValueFrom(serviceUnderTest.fetchDocument(documentType));

      documentsService.getDocument.mockReturnValueOnce(of(updatedDocument) as any);
      await firstValueFrom(serviceUnderTest.fetchDocument(documentType));

      const documentsMap = await firstValueFrom(serviceUnderTest.documents$.pipe(take(1)));
      expect(documentsMap.get(documentType)).toEqual(updatedDocument);
      expect(documentsMap.get(documentType).files).toHaveLength(1);
    });

    it('should handle errors from getDocument service', async () => {
      const documentType = DocumentType.MATERIAL_CERTIFICATE;
      const correlationId = 'test-correlation-id';
      const error = new Error('API Error');
      serviceUnderTest.correlationId = correlationId;

      documentsService.getDocument.mockReturnValue(throwError(() => error));

      await expect(firstValueFrom(serviceUnderTest.fetchDocument(documentType))).rejects.toThrow('API Error');
    });
  });

  describe('fetchAllDocuments', () => {
    it('should map to document map and update documents$ when getDocuments returns a response', async () => {
      const correlationId = 'c5d741a5-3649-4a5e-a542-665b27ef9bc6';
      const mockResponse = readJsonFile('/response/get_documents_response.json');
      serviceUnderTest.correlationId = correlationId;

      documentsService.getDocuments.mockReturnValue(of(mockResponse) as any);

      const result = await firstValueFrom(serviceUnderTest.fetchAllDocuments());

      expect(documentsService.getDocuments).toHaveBeenCalledWith(correlationId);
      expect(documentsService.getDocuments).toHaveBeenCalledTimes(1);
      expect(result).toBeInstanceOf(Map);
      expect(result.size).toBe(2);
      expect(result.get(DocumentType.INVOICE)).toBeDefined();
      expect(result.get(DocumentType.MATERIAL_CERTIFICATE)).toBeDefined();

      const documentsMap = await firstValueFrom(serviceUnderTest.documents$.pipe(take(1)));
      expect(documentsMap.size).toBe(2);
      expect(documentsMap.get(DocumentType.INVOICE)).toEqual(result.get(DocumentType.INVOICE));
    });

    it('should return empty map when getDocuments returns empty documents', async () => {
      serviceUnderTest.correlationId = 'test-correlation-id';
      documentsService.getDocuments.mockReturnValue(of({ documents: [] }) as any);

      const result = await firstValueFrom(serviceUnderTest.fetchAllDocuments());

      expect(result.size).toBe(0);
    });
  });

  describe('downloadFile', () => {
    it('should call downloadFile from GetFileApiService with correct parameters', async () => {
      const fileId = '441877c9-9853-446a-a1f1-48e1e8f331d7';
      const mockBlob = new Blob(['test content'], { type: 'application/pdf' });
      const mockResponse = new HttpResponse({
        body: mockBlob,
        status: 200,
        statusText: 'OK'
      });

      getFileApiService.downloadFile.mockReturnValue(of(mockResponse));

      const response = await firstValueFrom(serviceUnderTest.downloadFile(fileId));

      expect(response.body).toEqual(mockBlob);
      expect(response.status).toBe(200);
      expect(getFileApiService.downloadFile).toHaveBeenCalledWith(fileId, 'response', false);
      expect(getFileApiService.downloadFile).toHaveBeenCalledTimes(1);
    });

    it('should handle errors from downloadFile service', async () => {
      const fileId = 'file-123';
      const error = new Error('Download failed');

      getFileApiService.downloadFile.mockReturnValue(throwError(() => error));

      await expect(firstValueFrom(serviceUnderTest.downloadFile(fileId))).rejects.toThrow('Download failed');
    });
  });

  describe('uploadFile', () => {
    const mockFile = new File(['test'], 'test.pdf', { type: 'application/pdf' });
    const documentId = 'doc-123';
    const fileId = 'file-456';

    it('should not emit undefined for Sent and ResponseHeader events', done => {
      const sentEvent = { type: HttpEventType.Sent };
      const headerEvent = { type: HttpEventType.ResponseHeader, status: 200 };
      const responseEvent = {
        type: HttpEventType.Response,
        body: { fileId: fileId, fileName: 'test.pdf', fileSize: 100, documentId: documentId }
      };

      filesService.uploadFile.mockReturnValue(from([sentEvent, headerEvent, responseEvent]) as any);

      const results: any[] = [];
      serviceUnderTest.uploadFile(mockFile, documentId).subscribe({
        next: progress => results.push(progress),
        complete: () => {
          expect(results).toHaveLength(1);
          expect(results[0].progress).toBe(100);
          done();
        }
      });
    });

    it('should handle upload progress and emit progress updates', done => {
      const uploadProgressEvent = {
        type: HttpEventType.UploadProgress,
        loaded: 50,
        total: 100
      };

      const responseEvent = {
        type: HttpEventType.Response,
        body: {
          fileId: fileId,
          fileName: 'test.pdf',
          fileSize: 100,
          documentId: documentId
        }
      };

      filesService.uploadFile.mockReturnValue(of(uploadProgressEvent as any, responseEvent as any));

      const results: any[] = [];
      serviceUnderTest.uploadFile(mockFile, documentId).subscribe({
        next: progress => {
          results.push(progress);
        },
        complete: () => {
          expect(results).toHaveLength(2);
          expect(results[0].progress).toBe(50);
          expect(results[0].collectedFile).toBeUndefined();
          expect(results[1].progress).toBe(100);
          expect(results[1].collectedFile).toBeDefined();
          expect(results[1].collectedFile.id).toBe(fileId);
          expect(results[1].collectedFile.name).toBe('test.pdf');
          expect(filesService.uploadFile).toHaveBeenCalledWith(documentId, mockFile, false, 'events', true);
          expect(filesService.uploadFile).toHaveBeenCalledTimes(1);
          done();
        }
      });
    });

    it('should cap upload progress at 99% before completion', done => {
      const uploadProgressEvent = {
        type: HttpEventType.UploadProgress,
        loaded: 100,
        total: 100
      };

      filesService.uploadFile.mockReturnValue(of(uploadProgressEvent as any));

      serviceUnderTest.uploadFile(mockFile, documentId).subscribe({
        next: progress => {
          expect(progress.progress).toBe(99); // Should cap at 99
          expect(progress.collectedFile).toBeUndefined();
          done();
        }
      });
    });

    it('should forward publishForBusinessPartner to the upload API', async () => {
      filesService.uploadFile.mockReturnValue(
        of({
          type: HttpEventType.Response,
          body: { fileId, fileName: 'test.pdf', fileSize: 100, documentId }
        } as any)
      );

      await firstValueFrom(serviceUnderTest.uploadFile(mockFile, documentId, true));

      expect(filesService.uploadFile).toHaveBeenCalledWith(documentId, mockFile, true, 'events', true);
    });

    it('should calculate correct progress percentage', done => {
      const uploadProgressEvent = {
        type: HttpEventType.UploadProgress,
        loaded: 25,
        total: 100
      };

      filesService.uploadFile.mockReturnValue(of(uploadProgressEvent as any));

      serviceUnderTest.uploadFile(mockFile, documentId).subscribe({
        next: progress => {
          expect(progress.progress).toBe(25);
          done();
        }
      });
    });

    it('should call FileManager.preziusFileToQdCollectedFile on successful upload', done => {
      const preziusFile: PreziusFile = {
        fileId: fileId,
        fileName: 'test.pdf',
        fileSize: 100,
        documentId: documentId
      };

      const responseEvent = {
        type: HttpEventType.Response,
        body: preziusFile
      };

      filesService.uploadFile.mockReturnValue(of(responseEvent as any));

      serviceUnderTest.uploadFile(mockFile, documentId).subscribe({
        next: progress => {
          expect(progress.progress).toBe(100);
          expect(progress.collectedFile).toBeDefined();
          expect(FileManager.preziusFileToQdCollectedFile).toHaveBeenCalledWith(preziusFile);
          done();
        }
      });
    });

    it('should add notification on upload failure (non-200 status)', done => {
      const responseHeaderEvent = {
        type: HttpEventType.ResponseHeader,
        status: 400
      };

      filesService.uploadFile.mockReturnValue(of(responseHeaderEvent as any));

      serviceUnderTest.uploadFile(mockFile, documentId).subscribe({
        next: progress => {
          expect(progress.progress).toBe(0);
          expect(progress.collectedFile).toBeNull();
          expect(notificationsService.add).toHaveBeenCalledWith(documentId, {
            state: 'critical',
            lifeTime: 2,
            i18n: 'i18n.prezius.input.notifications.file-upload-failed'
          });
          expect(notificationsService.add).toHaveBeenCalledTimes(1);
          done();
        }
      });
    });

    it('should not add notification on upload success (200 status)', done => {
      const responseHeaderEvent = {
        type: HttpEventType.ResponseHeader,
        status: 200
      };

      filesService.uploadFile.mockReturnValue(of(responseHeaderEvent as any));

      serviceUnderTest.uploadFile(mockFile, documentId).subscribe({
        complete: () => {
          expect(notificationsService.add).not.toHaveBeenCalled();
          done();
        }
      });
    });

    it('should handle multiple upload progress events', done => {
      const progressEvent1 = { type: HttpEventType.UploadProgress, loaded: 25, total: 100 };
      const progressEvent2 = { type: HttpEventType.UploadProgress, loaded: 50, total: 100 };
      const progressEvent3 = { type: HttpEventType.UploadProgress, loaded: 75, total: 100 };
      const responseEvent = {
        type: HttpEventType.Response,
        body: { fileId, fileName: 'test.pdf', fileSize: 100, documentId }
      };

      filesService.uploadFile.mockReturnValue(
        of(progressEvent1 as any, progressEvent2 as any, progressEvent3 as any, responseEvent as any)
      );

      const results: any[] = [];
      serviceUnderTest.uploadFile(mockFile, documentId).subscribe({
        next: progress => results.push(progress),
        complete: () => {
          expect(results).toHaveLength(4);
          expect(results[0].progress).toBe(25);
          expect(results[1].progress).toBe(50);
          expect(results[2].progress).toBe(75);
          expect(results[3].progress).toBe(100);
          expect(results[3].collectedFile).toBeDefined();
          done();
        }
      });
    });

    it('should handle upload error', async () => {
      const error = new Error('Upload failed');

      filesService.uploadFile.mockReturnValue(throwError(() => error));

      await expect(firstValueFrom(serviceUnderTest.uploadFile(mockFile, documentId))).rejects.toThrow('Upload failed');
    });
  });

  describe('deleteFile', () => {
    it('should call deleteFile from DeleteFileByIdService and return true', async () => {
      const fileId = '441877c9-9853-446a-a1f1-48e1e8f331d7';

      deleteFileByIdService.deleteFile.mockReturnValue(of(null));

      const result = await firstValueFrom(serviceUnderTest.deleteFile(fileId));

      expect(result).toBe(true);
      expect(deleteFileByIdService.deleteFile).toHaveBeenCalledWith(fileId);
      expect(deleteFileByIdService.deleteFile).toHaveBeenCalledTimes(1);
    });

    it('should handle errors from deleteFile service', async () => {
      const fileId = 'file-123';
      const error = new Error('Delete failed');

      deleteFileByIdService.deleteFile.mockReturnValue(throwError(() => error));

      await expect(firstValueFrom(serviceUnderTest.deleteFile(fileId))).rejects.toThrow('Delete failed');
    });
  });

  describe('documents$ observable', () => {
    it('should return observable of documents map', async () => {
      const documentsMap = await firstValueFrom(serviceUnderTest.documents$.pipe(take(1)));

      expect(documentsMap).toBeInstanceOf(Map);
      expect(documentsMap.size).toBe(0);
    });

    it('should contain multiple documents of different types', async () => {
      serviceUnderTest.correlationId = 'test-correlation-id';

      const materialCertDoc: PreziusDocument = {
        documentId: 'doc-1',
        files: [],
        documentType: DocumentType.MATERIAL_CERTIFICATE
      };

      const drawingDoc: PreziusDocument = {
        documentId: 'doc-2',
        files: [],
        documentType: DocumentType.DRAWING
      };

      documentsService.getDocument.mockReturnValueOnce(of(materialCertDoc) as any);
      await firstValueFrom(serviceUnderTest.fetchDocument(DocumentType.MATERIAL_CERTIFICATE));

      documentsService.getDocument.mockReturnValueOnce(of(drawingDoc) as any);
      await firstValueFrom(serviceUnderTest.fetchDocument(DocumentType.DRAWING));

      const documentsMap = await firstValueFrom(serviceUnderTest.documents$.pipe(take(1)));
      expect(documentsMap.size).toBe(2);
      expect(documentsMap.has(DocumentType.MATERIAL_CERTIFICATE)).toBe(true);
      expect(documentsMap.has(DocumentType.DRAWING)).toBe(true);
      expect(documentsMap.get(DocumentType.MATERIAL_CERTIFICATE)).toEqual(materialCertDoc);
      expect(documentsMap.get(DocumentType.DRAWING)).toEqual(drawingDoc);
    });
  });

  describe('service properties', () => {
    it('should initialize with null values', () => {
      expect(serviceUnderTest.backUrl).toBeNull();
      expect(serviceUnderTest.correlationId).toBeNull();
      expect(serviceUnderTest.positionNumber).toBeNull();
    });

    it('should allow setting correlationId', () => {
      const correlationId = 'test-correlation-id-123';
      serviceUnderTest.correlationId = correlationId;

      expect(serviceUnderTest.correlationId).toBe(correlationId);
    });

    it('should allow setting backUrl', () => {
      const backUrl = '/back-to-previous';
      serviceUnderTest.backUrl = backUrl;

      expect(serviceUnderTest.backUrl).toBe(backUrl);
    });

    it('should allow setting positionNumber', () => {
      const positionNumber = '12345';
      serviceUnderTest.positionNumber = positionNumber;

      expect(serviceUnderTest.positionNumber).toBe(positionNumber);
    });
  });
});
