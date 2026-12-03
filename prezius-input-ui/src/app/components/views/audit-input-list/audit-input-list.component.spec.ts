import { Component, CUSTOM_ELEMENTS_SCHEMA, EventEmitter, Input, NO_ERRORS_SCHEMA, Output } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { HttpClientModule } from '@angular/common/http';
import { StoreModule } from '@ngrx/store';
import { BehaviorSubject, Observable, of } from 'rxjs';
import {
  QdApplicationRolesService,
  QdAuthModule,
  QdAuthorizationService,
  QdConfigService,
  QdRoleFilter
} from '@quadrel-enterprise-ui/auth';
import { TranslateLoader, TranslateModule, TranslateNoOpLoader, TranslateService } from '@ngx-translate/core';
import { GetDocumentsByCorrelationIdService } from '../../../modules/openapi/api/get-documents-by-correlation-id.service';
import { AuditInputListComponent } from './audit-input-list.component';
import { FileUploaderComponent } from '../../files/file-uploader/file-uploader.component';
import { InputService } from '../../../services/input.service';
import { ServiceUrlsService } from '../../../services/service-urls.service';
import { WindowNavigationService } from '../../../services/window-navigation.service';
import { fakeAppSetup, fakeAuthConfig, mockConfigService } from '../../../test/service-mocks';
import { DocumentType } from '../../../models/enums/DocumentType';
import { LegalBasis } from '../../../models/enums/LegalBasis';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { AUDIT_FORM_DOWNLOAD_LINKS } from '../../../models/audit-form-download-links';

@Component({ selector: 'app-file-uploader', template: '' })
class FileUploaderStubComponent {
  @Input() document: Observable<PreziusDocument> = null;
  @Input() showClassificationToggle: boolean = false;
  @Input() deleteRoleFilter: QdRoleFilter = null;
  @Output() readonly fileCountChange = new EventEmitter<number>();
}

describe('AuditInputListComponent', (): void => {
  const correlationId = 'b2d4b2e8-8f53-4b0f-9b39-3f5bd5f5c7a1';
  const proofDocument: PreziusDocument = { documentId: 'proof-id', documentType: DocumentType.AUDIT_PROOF, files: [] };
  const reportDocument: PreziusDocument = {
    documentId: 'report-id',
    documentType: DocumentType.AUDIT_REPORT,
    files: []
  };

  let fixture: ComponentFixture<AuditInputListComponent>;
  let component: AuditInputListComponent;
  let documentsSubject: BehaviorSubject<{ documents: PreziusDocument[] }>;
  let inputServiceMock: { correlationId: string; legalBasis: string | null };
  let authorizationServiceMock: {
    hasRole: jest.Mock;
    hasRoleForAllPartners: jest.Mock;
    isAuthorizedForSomeFilter: jest.Mock;
  };
  let navigateTo: jest.Mock;

  const byTestId = (testId: string) => fixture.debugElement.query(By.css(`[data-test-id="${testId}"]`));
  const reportUploader = (): FileUploaderStubComponent | undefined =>
    byTestId('e2e-file-uploader-audit-report')?.componentInstance;
  const proofUploader = (): FileUploaderStubComponent | undefined =>
    byTestId('e2e-file-uploader-audit-proof')?.componentInstance;
  const backButton = (): HTMLButtonElement => byTestId('e2e-back-to-audit-case-button').nativeElement;

  const createComponent = async (legalBasis: string | null, isControlOffice: boolean): Promise<void> => {
    inputServiceMock.legalBasis = legalBasis;
    authorizationServiceMock.hasRoleForAllPartners.mockReturnValue(of(isControlOffice));
    fixture = TestBed.createComponent(AuditInputListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  };

  const setDocuments = (...documents: PreziusDocument[]): void => {
    documentsSubject.next({ documents });
    fixture.detectChanges();
  };

  beforeEach(async (): Promise<void> => {
    documentsSubject = new BehaviorSubject<{ documents: PreziusDocument[] }>({ documents: [] });
    navigateTo = jest.fn();
    inputServiceMock = {
      correlationId,
      legalBasis: null
    };
    authorizationServiceMock = {
      hasRole: jest.fn().mockReturnValue(of(true)),
      hasRoleForAllPartners: jest.fn(),
      isAuthorizedForSomeFilter: jest.fn().mockReturnValue(of(true))
    };

    await TestBed.configureTestingModule({
      imports: [
        AuditInputListComponent,
        HttpClientModule,
        StoreModule.forRoot({}),
        QdAuthModule.forRoot(fakeAppSetup, fakeAuthConfig),
        TranslateModule.forRoot({ loader: { provide: TranslateLoader, useClass: TranslateNoOpLoader } })
      ],
      providers: [
        { provide: QdAuthorizationService, useValue: authorizationServiceMock },
        { provide: QdConfigService, useValue: mockConfigService },
        {
          provide: QdApplicationRolesService,
          useValue: { roleFilterModelsToExpressions: jest.fn().mockReturnValue(of([])) }
        },
        { provide: InputService, useValue: inputServiceMock },
        {
          provide: GetDocumentsByCorrelationIdService,
          useValue: { getDocuments: jest.fn().mockImplementation(() => documentsSubject.asObservable()) }
        },
        {
          provide: ServiceUrlsService,
          useValue: {
            getServiceUrls: jest
              .fn()
              .mockReturnValue(of({ preziusAuditServiceBaseUrl: 'http://localhost:4265/prezius-audit/' }))
          }
        },
        { provide: WindowNavigationService, useValue: { navigateTo } }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    })
      .overrideComponent(AuditInputListComponent, {
        remove: { imports: [FileUploaderComponent] },
        add: { imports: [FileUploaderStubComponent] }
      })
      .compileComponents();
  });

  describe('as business partner', (): void => {
    it('should show the explanation and the form download link for the legal basis', async (): Promise<void> => {
      await createComponent(LegalBasis.GWG, false);

      const link: HTMLAnchorElement = byTestId('e2e-audit-form-download-link').nativeElement;

      expect(byTestId('e2e-audit-explanation-section')).not.toBeNull();
      expect(link.href).toBe(AUDIT_FORM_DOWNLOAD_LINKS[LegalBasis.GWG]['de']);
      expect(link.textContent.trim()).toBe('i18n.prezius.input.audit-input-list.form-download.linkLabel.GWG');
    });

    it('should show the form download link matching the current language', async (): Promise<void> => {
      await createComponent(LegalBasis.EMKG, false);

      TestBed.inject(TranslateService).use('fr');
      fixture.detectChanges();

      const link: HTMLAnchorElement = byTestId('e2e-audit-form-download-link').nativeElement;
      expect(link.href).toBe(AUDIT_FORM_DOWNLOAD_LINKS[LegalBasis.EMKG]['fr']);
    });

    it.each<[LegalBasis, string]>([
      [LegalBasis.EMKG, 'https://www.bazg.admin.ch/dam/it/sd-web/wg3e7rh3q0EW/ispezione_fonditore_saggiatore.docx'],
      [LegalBasis.GWG, 'https://www.bazg.admin.ch/dam/it/sd-web/BQjhmBTp6GyD/audit_commercio_metalli_bancari.docx']
    ])(
      'should show the Italian questionnaire for %s audits',
      async (legalBasis: LegalBasis, expectedUrl: string): Promise<void> => {
        await createComponent(legalBasis, false);

        TestBed.inject(TranslateService).use('it');
        fixture.detectChanges();

        const link: HTMLAnchorElement = byTestId('e2e-audit-form-download-link').nativeElement;
        expect(link.href).toBe(expectedUrl);
      }
    );

    it('should not show a form download link when the legal basis is unknown', async (): Promise<void> => {
      await createComponent('UNKNOWN', false);

      expect(byTestId('e2e-audit-explanation-section')).not.toBeNull();
      expect(byTestId('e2e-audit-form-download-link')).toBeNull();
    });

    it('should render only the documents returned by the backend without classification', async (): Promise<void> => {
      await createComponent(LegalBasis.GWG, false);

      setDocuments(proofDocument);

      expect(proofUploader()).toBeDefined();
      expect(proofUploader().showClassificationToggle).toBe(false);
      expect(reportUploader()).toBeUndefined();
    });
  });

  describe('as control office (MA EMK)', (): void => {
    it('should not show the business partner explanation', async (): Promise<void> => {
      await createComponent(LegalBasis.GWG, true);

      expect(byTestId('e2e-audit-explanation-section')).toBeNull();
    });

    it('should show only the proof collector when the report document does not exist yet', async (): Promise<void> => {
      await createComponent(LegalBasis.GWG, true);

      setDocuments(proofDocument);

      expect(proofUploader()).toBeDefined();
      expect(reportUploader()).toBeUndefined();
    });

    it('should show the report collector with classification when the audit is a GwG audit', async (): Promise<void> => {
      await createComponent(LegalBasis.GWG, true);

      setDocuments(proofDocument, reportDocument);

      expect(proofUploader().showClassificationToggle).toBe(false);
      expect(reportUploader().showClassificationToggle).toBe(true);
    });

    it('should show the report collector without classification when the audit is an EMKG audit', async (): Promise<void> => {
      await createComponent(LegalBasis.EMKG, true);

      setDocuments(proofDocument, reportDocument);

      expect(reportUploader()).toBeDefined();
      expect(reportUploader().showClassificationToggle).toBe(false);
    });
  });

  describe('"Zurück zur Hauptseite" button', (): void => {
    it('should be disabled when no file exists', async (): Promise<void> => {
      await createComponent(LegalBasis.GWG, true);

      expect(backButton().disabled).toBe(true);
    });

    it('should be enabled when any collector contains a file', async (): Promise<void> => {
      await createComponent(LegalBasis.GWG, true);
      setDocuments(proofDocument, reportDocument);

      reportUploader().fileCountChange.emit(1);
      proofUploader().fileCountChange.emit(0);
      fixture.detectChanges();

      expect(backButton().disabled).toBe(false);
    });

    it('should be disabled again when the last file has been deleted', async (): Promise<void> => {
      await createComponent(LegalBasis.EMKG, false);
      setDocuments(proofDocument);

      component.onFileCountChange(DocumentType.AUDIT_PROOF, 1);
      component.onFileCountChange(DocumentType.AUDIT_PROOF, 0);
      fixture.detectChanges();

      expect(backButton().disabled).toBe(true);
    });

    it('should be rendered in the page footer', async (): Promise<void> => {
      await createComponent(LegalBasis.GWG, false);

      expect(backButton().closest('footer')).not.toBeNull();
    });

    it('should navigate to the audit case detail view', async (): Promise<void> => {
      await createComponent(LegalBasis.GWG, false);

      component.navigateBackToAuditCase();

      expect(navigateTo).toHaveBeenCalledWith(`http://localhost:4265/prezius-audit/views/audit-case/${correlationId}`);
    });
  });
});
