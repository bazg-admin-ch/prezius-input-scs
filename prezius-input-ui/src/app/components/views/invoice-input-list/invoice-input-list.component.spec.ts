import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StoreModule } from '@ngrx/store';
import { provideMockStore } from '@ngrx/store/testing';
import { QD_FILE_MANAGER_TOKEN } from '@quadrel-enterprise-ui/framework';
import { HttpClientModule } from '@angular/common/http';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { TranslateNoOpLoader, TranslateLoader, TranslateModule, TranslatePipe } from '@ngx-translate/core';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { InputService } from '../../../services/input.service';
import { mockAuthorizationService } from '../../../test/service-mocks';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { readJsonFile } from '../../../test/test-utils';
import { DocumentType } from '../../../models/enums/DocumentType';
import { BehaviorSubject, of } from 'rxjs';
import { InvoiceInputListComponent } from './invoice-input-list.component';

describe('InvoiceInputListComponent', (): void => {
  let component: InvoiceInputListComponent;
  let fixture: ComponentFixture<InvoiceInputListComponent>;

  const mockFetchDocumentResponse: PreziusDocument = readJsonFile('/response/get_document_by_type_response.json');
  let documentsSubject: BehaviorSubject<Map<DocumentType, PreziusDocument>>;

  beforeEach(async (): Promise<void> => {
    documentsSubject = new BehaviorSubject<Map<DocumentType, PreziusDocument>>(new Map());
    const inputServiceMock = {
      get documents$() {
        return documentsSubject.asObservable();
      },
      positionNumber: 'initialValue'
    };

    await TestBed.configureTestingModule({
      imports: [
        InvoiceInputListComponent,
        HttpClientModule,
        StoreModule.forRoot({}),
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: TranslateNoOpLoader }
        })
      ],
      providers: [
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: InputService, useValue: inputServiceMock },
        TranslatePipe,
        provideMockStore({}),
        { provide: QD_FILE_MANAGER_TOKEN, useValue: {} }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
  });

  beforeEach((): void => {
    (mockAuthorizationService.hasRole as jest.Mock).mockReturnValue(of(true));
    fixture = TestBed.createComponent(InvoiceInputListComponent);
    component = fixture.componentInstance;
    fixture.autoDetectChanges();
  });

  it('component title is correct', (): void => {
    expect((component as any).pageConfig.title.i18n).toBe('i18n.prezius.input.invoice-input-list.title');
  });

  describe('readonly$', (): void => {
    it('when user has invoice:delete role, then readonly$ emits false', done => {
      (mockAuthorizationService.hasRole as jest.Mock).mockReturnValue(of(true));
      const localComponent = TestBed.createComponent(InvoiceInputListComponent).componentInstance;

      localComponent.readonly$.subscribe(readonly => {
        expect(readonly).toBe(false);
        done();
      });
    });

    it('when user does not have invoice:delete role, then readonly$ emits true', done => {
      (mockAuthorizationService.hasRole as jest.Mock).mockReturnValue(of(false));
      const localComponent = TestBed.createComponent(InvoiceInputListComponent).componentInstance;

      localComponent.readonly$.subscribe(readonly => {
        expect(readonly).toBe(true);
        done();
      });
    });
  });

  describe('documentAsObservable()', (): void => {
    it('when given a document, then wraps it in an observable', done => {
      component.documentAsObservable(mockFetchDocumentResponse).subscribe(document => {
        expect(document).toBe(mockFetchDocumentResponse);
        done();
      });
    });
  });

  describe('documents$', (): void => {
    it('when map contains documents, then documents$ emits all documents as array', done => {
      const mockDocuments = new Map<DocumentType, PreziusDocument>();
      mockDocuments.set(DocumentType.INVOICE, mockFetchDocumentResponse);
      mockDocuments.set(DocumentType.ADDITIONAL_INVOICE_DOCUMENTS, mockFetchDocumentResponse);
      documentsSubject.next(mockDocuments);

      component.documents$.subscribe(documents => {
        expect(documents).toHaveLength(2);
        expect(documents).toContain(mockFetchDocumentResponse);
        done();
      });
    });

    it('when map is empty, then documents$ emits empty array', done => {
      documentsSubject.next(new Map());

      component.documents$.subscribe(documents => {
        expect(documents).toHaveLength(0);
        done();
      });
    });
  });
});
