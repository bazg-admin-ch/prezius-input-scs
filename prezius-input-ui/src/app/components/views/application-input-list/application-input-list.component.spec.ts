import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StoreModule } from '@ngrx/store';
import { provideMockStore } from '@ngrx/store/testing';
import { QD_FILE_MANAGER_TOKEN } from '@quadrel-enterprise-ui/framework';
import { HttpClientModule } from '@angular/common/http';
import { QdAuthModule, QdAuthorizationService, QdConfigService } from '@quadrel-enterprise-ui/auth';
import {
  TranslateNoOpLoader,
  TranslateLoader,
  TranslateModule,
  TranslatePipe,
  TranslateService
} from '@ngx-translate/core';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { InputService } from '../../../services/input.service';
import { fakeAppSetup, fakeAuthConfig, mockAuthorizationService, mockConfigService } from '../../../test/service-mocks';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { DocumentType } from '../../../models/enums/DocumentType';
import { RegistrationDetailType } from '../../../models/enums/RegistrationDetailType';
import { firstValueFrom, of } from 'rxjs';
import { ApplicationInputListComponent } from './application-input-list.component';
import { ServiceUrlsService } from '../../../services/service-urls.service';
import { WindowNavigationService } from '../../../services/window-navigation.service';
import { GetDocumentsByCorrelationIdService } from '../../../modules/openapi/api/get-documents-by-correlation-id.service';

describe('ApplicationInputListComponent', (): void => {
  let component: ApplicationInputListComponent;
  let fixture: ComponentFixture<ApplicationInputListComponent>;
  let inputService: InputService;
  let getDocumentsService: GetDocumentsByCorrelationIdService;
  let translateService: TranslateService;

  const mockDocuments: PreziusDocument[] = [
    {
      documentId: 'doc1',
      documentType: 'MATERIAL_CERTIFICATE' as any,
      files: [],
      locked: false
    },
    {
      documentId: 'doc2',
      documentType: 'INVOICE' as any,
      files: [],
      locked: false
    }
  ];

  const applicationFormDocument: PreziusDocument = {
    documentId: 'doc3',
    documentType: DocumentType.APPLICATION_FORM,
    files: [],
    locked: false
  };

  beforeEach(async (): Promise<void> => {
    const inputServiceMock = {
      correlationId: 'test-correlation-id',
      positionNumber: '123',
      registrationDetailType: null as string | null
    };

    const getDocumentsServiceMock = {
      getDocuments: jest.fn().mockReturnValue(of({ documents: mockDocuments }))
    };

    await TestBed.configureTestingModule({
      imports: [
        ApplicationInputListComponent,
        HttpClientModule,
        StoreModule.forRoot({}),
        QdAuthModule.forRoot(fakeAppSetup, fakeAuthConfig),
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: TranslateNoOpLoader }
        })
      ],
      providers: [
        {
          provide: QdAuthorizationService,
          useValue: {
            ...mockAuthorizationService,
            isAuthorizedForSomeFilter: jest.fn().mockReturnValue(of(false))
          }
        },
        { provide: QdConfigService, useValue: mockConfigService },
        { provide: InputService, useValue: inputServiceMock },
        { provide: GetDocumentsByCorrelationIdService, useValue: getDocumentsServiceMock },
        {
          provide: ServiceUrlsService,
          useValue: {
            getServiceUrls: jest
              .fn()
              .mockReturnValue(of({ preziusApplicationServiceBaseUrl: 'http://localhost:4297/prezius-application/' }))
          }
        },
        { provide: WindowNavigationService, useValue: { navigateTo: jest.fn() } },
        TranslatePipe,
        provideMockStore({}),
        { provide: QD_FILE_MANAGER_TOKEN, useValue: {} }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
    inputService = TestBed.inject(InputService);
    getDocumentsService = TestBed.inject(GetDocumentsByCorrelationIdService);
    translateService = TestBed.inject(TranslateService);
  });

  beforeEach((): void => {
    fixture = TestBed.createComponent(ApplicationInputListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('component title is correct', async (): Promise<void> => {
    const config = await firstValueFrom(component.pageConfig$);
    expect(config.pageType).toBe('custom');
  });

  describe('headerFacets', (): void => {
    it('should expose businessId and registrationDetailType header facets', async (): Promise<void> => {
      const config = await firstValueFrom(component.pageConfig$);

      expect(config.headerFacets).toEqual([
        {
          name: 'businessId',
          label: { i18n: 'i18n.prezius.input.application-input-list.businessId' },
          options: { type: 'value' }
        },
        {
          name: 'registrationDetailType',
          label: { i18n: 'i18n.prezius.input.application-input-list.typeLabel' },
          options: { type: 'value', i18ns: 'i18n.prezius.input.application-input-list.types' }
        }
      ]);
    });

    it.each([RegistrationDetailType.RESPONSIBILITY_MARK, RegistrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK])(
      'should push businessId and registrationDetailType %s from the input service on init',
      async (registrationDetailType: RegistrationDetailType): Promise<void> => {
        inputService.businessId = 'business-id-123';
        inputService.registrationDetailType = registrationDetailType;
        const freshFixture = TestBed.createComponent(ApplicationInputListComponent);
        freshFixture.componentInstance.ngOnInit();

        const config = await firstValueFrom(freshFixture.componentInstance.pageConfig$);
        const metadata = await firstValueFrom(config.metadata$);

        expect(metadata).toEqual({ businessId: 'business-id-123', registrationDetailType });
      }
    );
  });

  it('should use the documents title regardless of the registrationDetailType', async (): Promise<void> => {
    inputService.registrationDetailType = RegistrationDetailType.MELTERS_LICENCE;
    const freshFixture = TestBed.createComponent(ApplicationInputListComponent);

    const config = await firstValueFrom(freshFixture.componentInstance.pageConfig$);

    expect(config.title.i18n).toBe('i18n.prezius.input.application-input-list.title');
  });

  it('should fetch documents on init', (): void => {
    expect(getDocumentsService.getDocuments).toHaveBeenCalledWith('test-correlation-id');
  });

  it('should expose documents with observables', async (): Promise<void> => {
    const documentsWithObs = await firstValueFrom(component.documentsWithObservables$);
    expect(documentsWithObs).toHaveLength(2);
    expect(documentsWithObs[0].document.documentId).toBe('doc1');
    expect(documentsWithObs[1].document.documentId).toBe('doc2');

    // Verify each document has an observable
    expect(documentsWithObs[0].document$).toBeDefined();
    expect(documentsWithObs[1].document$).toBeDefined();

    // Verify observable emits the document
    const doc1 = await firstValueFrom(documentsWithObs[0].document$);
    expect(doc1.documentId).toBe('doc1');
  });

  it('should handle empty documents response', async (): Promise<void> => {
    (getDocumentsService.getDocuments as jest.Mock).mockReturnValue(of({ documents: [] }));
    component.ngOnInit();

    const documentsWithObs = await firstValueFrom(component.documentsWithObservables$);
    expect(documentsWithObs).toHaveLength(0);
  });

  it('should handle missing documents in response', async (): Promise<void> => {
    (getDocumentsService.getDocuments as jest.Mock).mockReturnValue(of({}));
    component.ngOnInit();

    const documentsWithObs = await firstValueFrom(component.documentsWithObservables$);
    expect(documentsWithObs).toHaveLength(0);
  });

  it('get positionNumber()', (): void => {
    expect(component.positionNumber).toBe('123');
  });

  describe('formDownloadLink$', (): void => {
    it('should not emit a link when no APPLICATION_FORM document is present', async (): Promise<void> => {
      inputService.registrationDetailType = RegistrationDetailType.PURCHASE_LICENCE;
      component.ngOnInit();

      const formDownloadLink = await firstValueFrom(component.formDownloadLink$);
      expect(formDownloadLink).toBeNull();
    });

    it('should not emit a link when registrationDetailType is unknown', async (): Promise<void> => {
      (getDocumentsService.getDocuments as jest.Mock).mockReturnValue(
        of({ documents: [...mockDocuments, applicationFormDocument] })
      );
      inputService.registrationDetailType = null;
      component.ngOnInit();

      const formDownloadLink = await firstValueFrom(component.formDownloadLink$);
      expect(formDownloadLink).toBeNull();
    });

    it('should emit the German link by default for PURCHASE_LICENCE when an APPLICATION_FORM document is present', async (): Promise<void> => {
      (getDocumentsService.getDocuments as jest.Mock).mockReturnValue(
        of({ documents: [...mockDocuments, applicationFormDocument] })
      );
      inputService.registrationDetailType = RegistrationDetailType.PURCHASE_LICENCE;
      component.ngOnInit();

      const formDownloadLink = await firstValueFrom(component.formDownloadLink$);
      expect(formDownloadLink).toBe(
        'https://www.bazg.admin.ch/dam/de/sd-web/wdt12sNoy5P8/01_Gesuch_Ankaufsbewilligung.docx'
      );
    });

    it('should emit the French link for ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING when the language is French', async (): Promise<void> => {
      await firstValueFrom(translateService.use('fr'));
      const freshFixture = TestBed.createComponent(ApplicationInputListComponent);
      const freshComponent = freshFixture.componentInstance;
      (getDocumentsService.getDocuments as jest.Mock).mockReturnValue(
        of({ documents: [...mockDocuments, applicationFormDocument] })
      );
      inputService.registrationDetailType = RegistrationDetailType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING;
      freshComponent.ngOnInit();

      const formDownloadLink = await firstValueFrom(freshComponent.formDownloadLink$);
      expect(formDownloadLink).toBe(
        'https://www.bazg.admin.ch/dam/fr/sd-web/LpqPoy2IfMVl/01_Requ%C3%AAte_n%C3%A9goce_MPB.docx'
      );
    });

    it('should emit the German link by default for MELTERS_LICENCE when an APPLICATION_FORM document is present', async (): Promise<void> => {
      (getDocumentsService.getDocuments as jest.Mock).mockReturnValue(
        of({ documents: [...mockDocuments, applicationFormDocument] })
      );
      inputService.registrationDetailType = RegistrationDetailType.MELTERS_LICENCE;
      component.ngOnInit();

      const formDownloadLink = await firstValueFrom(component.formDownloadLink$);
      expect(formDownloadLink).toBe(
        'https://www.bazg.admin.ch/dam/de/sd-web/gWhlcVHmXIqp/gesuch_schmelzbewilligung.docx'
      );
    });

    it('should emit the French link for ASSAYER_LICENCE when the language is French', async (): Promise<void> => {
      await firstValueFrom(translateService.use('fr'));
      const freshFixture = TestBed.createComponent(ApplicationInputListComponent);
      const freshComponent = freshFixture.componentInstance;
      (getDocumentsService.getDocuments as jest.Mock).mockReturnValue(
        of({ documents: [...mockDocuments, applicationFormDocument] })
      );
      inputService.registrationDetailType = RegistrationDetailType.ASSAYER_LICENCE;
      freshComponent.ngOnInit();

      const formDownloadLink = await firstValueFrom(freshComponent.formDownloadLink$);
      expect(formDownloadLink).toBe(
        'https://www.bazg.admin.ch/dam/fr/sd-web/7sVTY0CYz37s/demande_essayeur_commerce.docx'
      );
    });

    it('should fall back to the German link when the language is English', async (): Promise<void> => {
      await firstValueFrom(translateService.use('en'));
      const freshFixture = TestBed.createComponent(ApplicationInputListComponent);
      const freshComponent = freshFixture.componentInstance;
      (getDocumentsService.getDocuments as jest.Mock).mockReturnValue(
        of({ documents: [...mockDocuments, applicationFormDocument] })
      );
      inputService.registrationDetailType = RegistrationDetailType.PURCHASE_LICENCE;
      freshComponent.ngOnInit();

      const formDownloadLink = await firstValueFrom(freshComponent.formDownloadLink$);
      expect(formDownloadLink).toBe(
        'https://www.bazg.admin.ch/dam/de/sd-web/wdt12sNoy5P8/01_Gesuch_Ankaufsbewilligung.docx'
      );
    });
  });

  describe('form-download text rendering', (): void => {
    it('should render the sentence about required form attachments alongside the download instructions', async (): Promise<void> => {
      translateService.setTranslation(
        'de',
        {
          'i18n.prezius.input.application-input-list.form-download.text':
            'Bitte laden Sie das Gesuchsformular herunter, füllen Sie es aus und stellen Sie es anschliessend hier erneut zur Verfügung. Alle im Formular geforderten Beilagen können ebenfalls hier hochgeladen werden.',
          'i18n.prezius.input.application-input-list.form-download.linkLabel': 'Gesuchsformular herunterladen'
        },
        true
      );
      await firstValueFrom(translateService.use('de'));
      (getDocumentsService.getDocuments as jest.Mock).mockReturnValue(
        of({ documents: [...mockDocuments, applicationFormDocument] })
      );
      inputService.registrationDetailType = RegistrationDetailType.PURCHASE_LICENCE;
      const freshFixture = TestBed.createComponent(ApplicationInputListComponent);
      freshFixture.componentInstance.ngOnInit();
      freshFixture.detectChanges();
      await firstValueFrom(freshFixture.componentInstance.formDownloadLink$);
      freshFixture.detectChanges();

      expect(freshFixture.nativeElement.textContent).toContain(
        'Alle im Formular geforderten Beilagen können ebenfalls hier hochgeladen werden.'
      );
    });
  });

  describe('"Zurück zum Gesuch" button', (): void => {
    const getBackButton = (): HTMLElement | null =>
      fixture.nativeElement.querySelector('[data-test-id="e2e-back-to-application-button"]');

    it('when no files have been uploaded, then the button is not rendered', (): void => {
      expect(component.hasUploadedFiles()).toBe(false);
      expect(getBackButton()).toBeNull();
    });

    it('when a file count greater than 0 is reported, then the button is rendered', (): void => {
      component.onFileCountChange('INVOICE', 1);
      fixture.detectChanges();

      expect(component.hasUploadedFiles()).toBe(true);
      expect(getBackButton()).not.toBeNull();
    });

    it('when all file counts are back to 0, then the button is not rendered', (): void => {
      component.onFileCountChange('INVOICE', 1);
      component.onFileCountChange('INVOICE', 0);
      fixture.detectChanges();

      expect(getBackButton()).toBeNull();
    });

    it('when navigateBackToApplication is called, then it navigates to the application detail page', (): void => {
      component.navigateBackToApplication();

      expect(TestBed.inject(WindowNavigationService).navigateTo).toHaveBeenCalledWith(
        'http://localhost:4297/prezius-application/views/application/test-correlation-id'
      );
    });
  });
});
