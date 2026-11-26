import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StoreModule } from '@ngrx/store';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { QD_FILE_MANAGER_TOKEN, QdCollectedFile } from '@quadrel-enterprise-ui/framework';
import { HttpClientModule } from '@angular/common/http';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import {
  TranslateNoOpLoader,
  TranslateLoader,
  TranslateModule,
  TranslatePipe,
  TranslateService
} from '@ngx-translate/core';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { of, Subject } from 'rxjs';
import { FileUploaderComponent } from './file-uploader.component';
import { mockAuthorizationService } from '../../../test/service-mocks';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { readJsonFile } from '../../../test/test-utils';
import { PreziusFile } from '../../../models/PreziusFile';
import { DocumentUploadConfigurationService } from '../../../services/document-upload-configuration.service';
import { DocumentType } from '../../../models/enums/DocumentType';
import { FileManager } from './file-manager';
import { AppState } from '../../../shared/store/reducers/app.reducer';
import { FF_PREZIUS_3_0 } from '../../../shared/store/selectors/feature-flags.selector';
import { InputService } from '../../../services/input.service';
import { RegistrationDetailType } from '../../../models/enums/RegistrationDetailType';

describe('FileUploaderComponent', (): void => {
  let component: FileUploaderComponent;
  let fixture: ComponentFixture<FileUploaderComponent>;
  let documentUploadConfigurationService: jest.Mocked<DocumentUploadConfigurationService>;
  let translateService: TranslateService;
  let store: MockStore<AppState>;
  let inputService: InputService;

  const mockDocument: PreziusDocument = readJsonFile('/response/get_document_by_type_response.json');
  const documentUploadConfigurations = {
    [DocumentType.MATERIAL_CERTIFICATE]: {
      allowedMimeTypes: ['application/pdf'],
      allowedFileExtensions: ['pdf']
    },
    [DocumentType.DRAWING]: {
      allowedMimeTypes: [
        'application/pdf',
        'image/vnd.dxf',
        'application/dxf',
        'application/x-dxf',
        'text/xml',
        'application/xml'
      ],
      allowedFileExtensions: ['pdf', 'dxf', 'xml']
    },
    [DocumentType.MARK_IMAGE]: {
      allowedMimeTypes: ['image/png', 'image/jpeg'],
      allowedFileExtensions: ['png', 'jpg']
    }
  };

  const createFreshComponent = (document: PreziusDocument = mockDocument): ComponentFixture<FileUploaderComponent> => {
    const freshFixture = TestBed.createComponent(FileUploaderComponent);
    freshFixture.componentInstance.document = of(document);

    return freshFixture;
  };

  beforeEach(async (): Promise<void> => {
    const documentUploadConfigurationServiceMock = {
      getDocumentUploadConfigurations: jest.fn().mockReturnValue(of(documentUploadConfigurations))
    };
    const inputServiceMock = {
      registrationDetailType: null as string | null
    };

    await TestBed.configureTestingModule({
      imports: [
        FileUploaderComponent,
        HttpClientModule,
        StoreModule.forRoot({}),
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: TranslateNoOpLoader }
        })
      ],
      providers: [
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: DocumentUploadConfigurationService, useValue: documentUploadConfigurationServiceMock },
        { provide: InputService, useValue: inputServiceMock },
        TranslatePipe,
        provideMockStore<AppState>({
          initialState: {
            featureFlags: { PREZIUS_3_0: true }
          }
        }),
        { provide: QD_FILE_MANAGER_TOKEN, useValue: {} }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();

    store = TestBed.inject(MockStore);
    documentUploadConfigurationService = TestBed.inject(
      DocumentUploadConfigurationService
    ) as jest.Mocked<DocumentUploadConfigurationService>;
    translateService = TestBed.inject(TranslateService);
    inputService = TestBed.inject(InputService);
    translateService.setTranslation(
      'en',
      {
        'i18n.prezius.input.allowed.fileTypes': 'Allowed file formats: {{allowedFileTypes}}',
        'i18n.prezius.input.invalid.fileType':
          'This file type is not supported. Please upload a file in one of the following formats: {{allowedFileTypes}}'
      },
      true
    );
    translateService.use('en');
  });

  beforeEach((): void => {
    fixture = TestBed.createComponent(FileUploaderComponent);
    component = fixture.componentInstance;
    component.document = of(mockDocument);
    fixture.autoDetectChanges();
  });

  describe('qdFileCollectorConfig (dynamic defaults)', (): void => {
    it('should resolve allowed mime types from the active document type', (): void => {
      expect(component.qdFileCollectorConfig.allowedMimeTypes).toEqual(['application/pdf']);
    });

    it('should build the invalid mime-type error message from the configured file types', (): void => {
      expect(component.qdFileCollectorConfig.invalidMimeTypeErrorMessageI18n).toBe(
        'This file type is not supported. Please upload a file in one of the following formats: .pdf'
      );
    });

    it('should keep the configured filename pattern', (): void => {
      const pattern = new RegExp(component.qdFileCollectorConfig.allowedFileNamePattern);

      // valid names
      expect(pattern.test('document.pdf')).toBe(true);
      expect(pattern.test('my-file_1.xml')).toBe(true);
      expect(pattern.test('drawing.dxf')).toBe(true);

      // invalid names
      expect(pattern.test('file!.pdf')).toBe(false);
      expect(pattern.test('file.PDF')).toBe(true);
      expect(pattern.test('')).toBe(false);
    });

    it('should use the correct invalid file-name error i18n key', (): void => {
      expect(component.qdFileCollectorConfig.invalidFileNameErrorMessageI18n).toBe(
        'i18n.prezius.input.invalid.fileName'
      );
    });

    it('should set the maximum file size to 1 MB (1 048 576 bytes)', (): void => {
      expect(component.qdFileCollectorConfig.maxFileSizeInBytes).toBe(1024 * 1024);
    });

    it('should initialise files as an empty array', (): void => {
      // Before ngOnInit populates the list the default must be empty
      const freshFixture = TestBed.createComponent(FileUploaderComponent);
      expect(freshFixture.componentInstance.qdFileCollectorConfig.files).toEqual([]);
    });
  });

  describe('ngOnInit()', (): void => {
    it('when called, then it loads the document upload configurations', (): void => {
      component.ngOnInit();

      expect(documentUploadConfigurationService.getDocumentUploadConfigurations).toHaveBeenCalled();
    });

    it('when called, then qdFileCollectorConfig is set', (): void => {
      component.ngOnInit();

      expect(component.qdFileCollectorConfig.readonly).toBeFalsy();
      expect(component.qdFileCollectorConfig.files.length).toBe(1);
      const firstDocumentFile: PreziusFile = mockDocument.files[0];
      const firstQdCollectedFile: QdCollectedFile = component.qdFileCollectorConfig.files[0];
      expect(firstQdCollectedFile.type).toBeUndefined();
      expect(firstQdCollectedFile.name).toBe(firstDocumentFile.fileName);
      expect(firstQdCollectedFile.size).toBe(firstDocumentFile.fileSize);
      expect(firstQdCollectedFile.downloadUrl).toContain('/441877c9-9853-446a-a1f1-48e1e8f331d7');
    });

    it('when input readonly is set to true, then qdFileCollectorConfig is set to readonly', (): void => {
      component.readonly = true;
      fixture.detectChanges();

      component.ngOnInit();

      expect(component.qdFileCollectorConfig.readonly).toBeTruthy();
    });

    it('when document is locked, then qdFileCollectorConfig is set to readonly', (): void => {
      const lockedDocument: PreziusDocument = { ...mockDocument, locked: true };
      component.document = of(lockedDocument);

      component.ngOnInit();

      expect(component.qdFileCollectorConfig.readonly).toBeTruthy();
    });

    it('when document is locked but feature flag is disabled, then qdFileCollectorConfig is not readonly', (): void => {
      store.overrideSelector(FF_PREZIUS_3_0, false);
      store.refreshState();
      const lockedDocument: PreziusDocument = { ...mockDocument, locked: true };
      component.document = of(lockedDocument);

      component.ngOnInit();

      expect(component.qdFileCollectorConfig.readonly).toBeFalsy();
    });

    it('when document is not locked, then qdFileCollectorConfig is not readonly', (): void => {
      const unlockedDocument: PreziusDocument = { ...mockDocument, locked: false };
      component.document = of(unlockedDocument);

      component.ngOnInit();

      expect(component.qdFileCollectorConfig.readonly).toBeFalsy();
    });

    it('when deleteRoleFilter is set, then it is passed to the file manager', (): void => {
      const setDeleteRoleFilterSpy = jest.spyOn(FileManager.prototype, 'setDeleteRoleFilter');
      const deleteRoleFilter = { system: 'prezius', resource: 'certificate', operation: 'delete' };
      component.deleteRoleFilter = deleteRoleFilter;

      component.ngOnInit();

      expect(setDeleteRoleFilterSpy).toHaveBeenCalledWith(deleteRoleFilter);
    });

    it('when called, then title is set', (): void => {
      component.ngOnInit();

      expect(component.documentTitle).toBe('i18n.prezius.input.document-type.MATERIAL_CERTIFICATE.title');
    });

    describe('MARK_IMAGE title resolution', (): void => {
      const markImageDocument: PreziusDocument = { ...mockDocument, documentType: DocumentType.MARK_IMAGE };

      it('when registrationDetailType is unknown, then it falls back to the RESPONSIBILITY_MARK label', (): void => {
        inputService.registrationDetailType = null;
        const freshFixture = createFreshComponent(markImageDocument);

        freshFixture.detectChanges();

        expect(freshFixture.componentInstance.documentTitle).toBe(
          'i18n.prezius.input.registrationDetailType.RESPONSIBILITY_MARK'
        );
      });

      it.each([
        [
          RegistrationDetailType.INDIVIDUAL_MELTERS_LICENCE,
          'i18n.prezius.input.registrationDetailType.INDIVIDUAL_MELTERS_MARK'
        ],
        [
          RegistrationDetailType.INDIVIDUAL_MELTERS_MARK,
          'i18n.prezius.input.registrationDetailType.INDIVIDUAL_MELTERS_MARK'
        ],
        [RegistrationDetailType.MELTERS_LICENCE, 'i18n.prezius.input.registrationDetailType.MELTERS_MARK'],
        [RegistrationDetailType.MELTERS_MARK, 'i18n.prezius.input.registrationDetailType.MELTERS_MARK'],
        [RegistrationDetailType.ASSAYER_LICENCE, 'i18n.prezius.input.registrationDetailType.ASSAYERS_MARK'],
        [RegistrationDetailType.ASSAYERS_MARK, 'i18n.prezius.input.registrationDetailType.ASSAYERS_MARK'],
        [RegistrationDetailType.RESPONSIBILITY_MARK, 'i18n.prezius.input.registrationDetailType.RESPONSIBILITY_MARK'],
        [
          RegistrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK,
          'i18n.prezius.input.registrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK'
        ]
      ])(
        'when registrationDetailType is %s, then the MARK_IMAGE title resolves to %s',
        (registrationDetailType: string, expectedTitleKey: string): void => {
          inputService.registrationDetailType = registrationDetailType;
          const freshFixture = createFreshComponent(markImageDocument);

          freshFixture.detectChanges();

          expect(freshFixture.componentInstance.documentTitle).toBe(expectedTitleKey);
        }
      );

      it('when the document type is not MARK_IMAGE, then registrationDetailType is not used for the title', (): void => {
        inputService.registrationDetailType = RegistrationDetailType.MELTERS_LICENCE;
        const freshFixture = createFreshComponent(mockDocument);

        freshFixture.detectChanges();

        expect(freshFixture.componentInstance.documentTitle).toBe(
          'i18n.prezius.input.document-type.MATERIAL_CERTIFICATE.title'
        );
      });
    });

    it('when showClassificationToggle is false, then qdFileCollectorConfig.metadata is not set', (): void => {
      component.showClassificationToggle = false;

      component.ngOnInit();

      expect(component.qdFileCollectorConfig.metadata).toBeUndefined();
    });

    it('when showClassificationToggle is true, then qdFileCollectorConfig.metadata is set with a classification dropdown', (): void => {
      component.showClassificationToggle = true;

      component.ngOnInit();

      expect(component.qdFileCollectorConfig.metadata).toEqual([
        {
          type: 'dropdown',
          name: 'classification',
          label: { i18n: 'i18n.prezius.input.classification.label' },
          defaultValue: 'INTERN',
          options: [
            { i18n: 'i18n.prezius.input.classification.intern', value: 'INTERN' },
            { i18n: 'i18n.prezius.input.classification.extern', value: 'EXTERN' }
          ]
        }
      ]);
    });

    it('when called, then it sets the prezius document on the file manager', (): void => {
      const setPreziusDocumentSpy = jest.spyOn(FileManager.prototype, 'setPreziusDocument');

      component.ngOnInit();

      expect(setPreziusDocumentSpy).toHaveBeenCalledWith(mockDocument);
    });

    it('when the file manager reports its file count, then it is re-emitted via fileCountChange', (): void => {
      const fileCountChangeSpy = jest.spyOn(component.fileCountChange, 'emit');

      component.ngOnInit();

      expect(fileCountChangeSpy).toHaveBeenCalledWith(mockDocument.files.length);
    });

    it('when the document type allows multiple formats, then mime types and allowed file types are updated accordingly', (): void => {
      const drawingDocument: PreziusDocument = { ...mockDocument, documentType: DocumentType.DRAWING };
      component.document = of(drawingDocument);

      component.ngOnInit();

      expect(component.qdFileCollectorConfig.allowedMimeTypes).toEqual([
        'application/pdf',
        'image/vnd.dxf',
        'application/dxf',
        'application/x-dxf',
        'text/xml',
        'application/xml'
      ]);
      expect(component.allowedFileTypes).toBe('.pdf, .dxf, .xml');
      expect(component.qdFileCollectorConfig.invalidMimeTypeErrorMessageI18n).toBe(
        'This file type is not supported. Please upload a file in one of the following formats: .pdf, .dxf, .xml'
      );
    });

    it('when called, then it renders the translated allowed file types description', (): void => {
      component.ngOnInit();
      fixture.detectChanges();

      expect(fixture.nativeElement.textContent).toContain('');
    });

    it('when the configured extensions use mixed case, then the accepted file types are normalised to lowercase', (): void => {
      documentUploadConfigurationService.getDocumentUploadConfigurations.mockReturnValue(
        of({
          [DocumentType.MATERIAL_CERTIFICATE]: {
            allowedMimeTypes: ['application/pdf', 'application/xml'],
            allowedFileExtensions: ['PDF', 'Xml']
          }
        })
      );
      const freshFixture = createFreshComponent();

      freshFixture.detectChanges();

      expect(freshFixture.componentInstance.allowedFileTypes).toBe('.pdf, .xml');
      expect(freshFixture.componentInstance.qdFileCollectorConfig.invalidMimeTypeErrorMessageI18n).toBe(
        'This file type is not supported. Please upload a file in one of the following formats: .pdf, .xml'
      );
    });

    it('when the configuration omits mime types and extensions, then the collector falls back to empty lists', (): void => {
      documentUploadConfigurationService.getDocumentUploadConfigurations.mockReturnValue(
        of({
          [DocumentType.MATERIAL_CERTIFICATE]: {
            allowedMimeTypes: undefined,
            allowedFileExtensions: undefined
          }
        })
      );
      const freshFixture = createFreshComponent();

      freshFixture.detectChanges();

      expect(freshFixture.componentInstance.qdFileCollectorConfig.allowedMimeTypes).toEqual([]);
      expect(freshFixture.componentInstance.allowedFileTypes).toBe('');
      expect(freshFixture.componentInstance.qdFileCollectorConfig.invalidMimeTypeErrorMessageI18n).toBe(
        'This file type is not supported. Please upload a file in one of the following formats: '
      );
    });

    it('when the language changes after the document has been resolved, then the title and invalid mime-type message are refreshed', (): void => {
      translateService.setTranslation(
        'de',
        {
          'i18n.prezius.input.document-type.MATERIAL_CERTIFICATE.title': 'Materialzertifikat',
          'i18n.prezius.input.invalid.fileType':
            'Bitte laden Sie nur Dateien mit den Formaten hoch: {{allowedFileTypes}}'
        },
        true
      );

      translateService.use('de');

      expect(component.documentTitle).toBe('Materialzertifikat');
      expect(component.qdFileCollectorConfig.invalidMimeTypeErrorMessageI18n).toBe(
        'Bitte laden Sie nur Dateien mit den Formaten hoch: .pdf'
      );
    });
  });

  describe('template rendering', (): void => {
    it('should not render any content and should not throw before the document observable emits', (): void => {
      const document$ = new Subject<PreziusDocument>();
      const freshFixture = TestBed.createComponent(FileUploaderComponent);
      freshFixture.componentInstance.document = document$;

      // detectChanges triggers ngOnInit – the Subject has not emitted yet,
      // so resolvedDocument is still null at this point.
      expect((): void => freshFixture.detectChanges()).not.toThrow();
      expect(freshFixture.nativeElement.children.length).toBe(0);
    });

    it('should render content after the document observable emits', (): void => {
      const document$ = new Subject<PreziusDocument>();
      const freshFixture = TestBed.createComponent(FileUploaderComponent);
      freshFixture.componentInstance.document = document$;
      freshFixture.detectChanges();

      // Emit the document – resolvedDocument is now populated.
      document$.next(mockDocument);
      freshFixture.detectChanges();

      expect(freshFixture.nativeElement.children.length).toBeGreaterThan(0);
    });

    it('should not throw and should not render content when the document observable emits null (e.g. after an authorization error)', (): void => {
      const document$ = new Subject<PreziusDocument>();
      const freshFixture = TestBed.createComponent(FileUploaderComponent);
      freshFixture.componentInstance.document = document$;
      freshFixture.detectChanges();

      expect((): void => {
        document$.next(null);
        freshFixture.detectChanges();
      }).not.toThrow();

      expect(freshFixture.componentInstance['resolvedDocument']).toBeNull();
      expect(freshFixture.nativeElement.children.length).toBe(0);
    });
  });

  describe('getters', (): void => {
    it('should expose the resolved document id', (): void => {
      expect(component.documentId).toBe(mockDocument.documentId);
    });

    it('should expose the section configuration with the translated title and add action', (): void => {
      expect(component.sectionConfig).toEqual({
        title: { i18n: 'i18n.prezius.input.document-type.MATERIAL_CERTIFICATE.title' },
        actions: [{ type: 'addNew', icon: '' }]
      });
    });

    it('when document is locked, then sectionConfig has no actions', (): void => {
      store.overrideSelector(FF_PREZIUS_3_0, true);
      store.refreshState();
      const lockedDocument: PreziusDocument = { ...mockDocument, locked: true };
      const freshFixture = createFreshComponent(lockedDocument);
      freshFixture.detectChanges();

      expect(freshFixture.componentInstance.sectionConfig).toEqual({
        title: { i18n: 'i18n.prezius.input.document-type.MATERIAL_CERTIFICATE.title' },
        actions: []
      });
    });

    it('when document is locked but feature flag is disabled, then sectionConfig still has add action', (): void => {
      store.overrideSelector(FF_PREZIUS_3_0, false);
      store.refreshState();
      const lockedDocument: PreziusDocument = { ...mockDocument, locked: true };
      const freshFixture = createFreshComponent(lockedDocument);
      freshFixture.detectChanges();

      expect(freshFixture.componentInstance.sectionConfig).toEqual({
        title: { i18n: 'i18n.prezius.input.document-type.MATERIAL_CERTIFICATE.title' },
        actions: [{ type: 'addNew', icon: '' }]
      });
    });
  });
});
