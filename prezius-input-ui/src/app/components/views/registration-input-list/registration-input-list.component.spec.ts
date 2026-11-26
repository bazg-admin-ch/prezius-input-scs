import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StoreModule } from '@ngrx/store';
import { provideMockStore } from '@ngrx/store/testing';
import { QD_FILE_MANAGER_TOKEN } from '@quadrel-enterprise-ui/framework';
import { HttpClientModule } from '@angular/common/http';
import { QdAuthModule, QdAuthorizationService, QdConfigService } from '@quadrel-enterprise-ui/auth';
import { TranslateNoOpLoader, TranslateLoader, TranslateModule, TranslatePipe } from '@ngx-translate/core';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { RegistrationInputListComponent } from './registration-input-list.component';
import { InputService } from '../../../services/input.service';
import { fakeAppSetup, fakeAuthConfig, mockAuthorizationService, mockConfigService } from '../../../test/service-mocks';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { readJsonFile } from '../../../test/test-utils';
import { DocumentType } from '../../../models/enums/DocumentType';
import { BehaviorSubject, of } from 'rxjs';
import { ServiceUrlsService } from '../../../services/service-urls.service';
import { WindowNavigationService } from '../../../services/window-navigation.service';

describe('RegistrationInputListComponent', (): void => {
  let component: RegistrationInputListComponent;
  let fixture: ComponentFixture<RegistrationInputListComponent>;
  let inputServiceMock: { documents$: unknown; correlationId: string; registrationType: string | null };
  let navigateTo: jest.Mock;

  const mockFetchDocumentResponse: PreziusDocument = readJsonFile('/response/get_document_by_type_response.json');
  let documentsSubject: BehaviorSubject<Map<DocumentType, PreziusDocument>>;

  beforeEach(async (): Promise<void> => {
    documentsSubject = new BehaviorSubject<Map<DocumentType, PreziusDocument>>(new Map());
    navigateTo = jest.fn();
    inputServiceMock = {
      get documents$() {
        return documentsSubject.asObservable();
      },
      correlationId: 'test-correlation-id',
      registrationType: null
    };

    await TestBed.configureTestingModule({
      imports: [
        RegistrationInputListComponent,
        HttpClientModule,
        StoreModule.forRoot({}),
        QdAuthModule.forRoot(fakeAppSetup, fakeAuthConfig),
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: TranslateNoOpLoader }
        })
      ],
      providers: [
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: QdConfigService, useValue: mockConfigService },
        { provide: InputService, useValue: inputServiceMock },
        {
          provide: ServiceUrlsService,
          useValue: {
            getServiceUrls: jest
              .fn()
              .mockReturnValue(of({ preziusRegisterServiceBaseUrl: 'http://localhost:4290/prezius-register/' }))
          }
        },
        { provide: WindowNavigationService, useValue: { navigateTo } },
        TranslatePipe,
        provideMockStore({}),
        { provide: QD_FILE_MANAGER_TOKEN, useValue: {} }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
  });

  beforeEach((): void => {
    fixture = TestBed.createComponent(RegistrationInputListComponent);
    component = fixture.componentInstance;
    fixture.autoDetectChanges();
  });

  it('component title is correct', (): void => {
    expect(component.pageConfig.title.i18n).toBe('i18n.prezius.input.registration-input-list.title');
  });

  describe('get registrationDocument()', (): void => {
    it('when map is set and contains key ADDITIONAL_REGISTRATION_DOCUMENTS, then return correct document', done => {
      const mockDocuments = new Map<DocumentType, PreziusDocument>();
      mockDocuments.set(DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS, mockFetchDocumentResponse);
      documentsSubject.next(mockDocuments);

      component.registrationDocument.subscribe(document => {
        expect(document).toEqual(mockFetchDocumentResponse);
        done();
      });
    });

    it('when map is set but does not contain ADDITIONAL_REGISTRATION_DOCUMENTS, then return empty', done => {
      const mockDocuments = new Map<DocumentType, PreziusDocument>();
      mockDocuments.set(DocumentType.INVOICE, mockFetchDocumentResponse);
      documentsSubject.next(mockDocuments);

      component.registrationDocument.subscribe((data: PreziusDocument) => {
        expect(data).toBeUndefined();
        done();
      });
    });
  });

  describe('navigateBack()', (): void => {
    it('when registrationType is MARK, then it navigates to the mark registration detail page', (): void => {
      inputServiceMock.registrationType = 'MARK';

      component.navigateBack();

      expect(navigateTo).toHaveBeenCalledWith(
        'http://localhost:4290/prezius-register/views/mark-registrations/test-correlation-id'
      );
    });

    it('when registrationType is LICENCE, then it navigates to the licence registration detail page', (): void => {
      inputServiceMock.registrationType = 'LICENCE';

      component.navigateBack();

      expect(navigateTo).toHaveBeenCalledWith(
        'http://localhost:4290/prezius-register/views/licence-registrations/test-correlation-id'
      );
    });

    it('when registrationType is missing or unknown, then it does not navigate', (): void => {
      inputServiceMock.registrationType = 'UNKNOWN';

      component.navigateBack();

      expect(navigateTo).not.toHaveBeenCalled();
    });
  });

  describe('"Zurück zum Gesuch" button visibility', (): void => {
    const getBackButton = (): HTMLElement | null =>
      fixture.nativeElement.querySelector('[data-test-id="e2e-back-to-application-button"]');

    it('when no files have been uploaded, then the button is not rendered', (): void => {
      expect(component.hasUploadedFiles()).toBe(false);
      expect(getBackButton()).toBeNull();
    });

    it('when onFileCountChange is called with 0, then the button is not rendered', (): void => {
      component.onFileCountChange(0);
      fixture.detectChanges();

      expect(component.hasUploadedFiles()).toBe(false);
      expect(getBackButton()).toBeNull();
    });

    it('when onFileCountChange is called with a count greater than 0, then the button is rendered', (): void => {
      component.onFileCountChange(1);
      fixture.detectChanges();

      expect(component.hasUploadedFiles()).toBe(true);
      expect(getBackButton()).not.toBeNull();
    });
  });
});
