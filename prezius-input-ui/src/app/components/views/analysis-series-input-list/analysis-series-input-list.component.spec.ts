import { ComponentFixture, TestBed } from '@angular/core/testing';
import { StoreModule } from '@ngrx/store';
import { provideMockStore } from '@ngrx/store/testing';
import { QD_FILE_MANAGER_TOKEN } from '@quadrel-enterprise-ui/framework';
import { HttpClientModule } from '@angular/common/http';
import { QdAuthModule, QdAuthorizationService, QdConfigService } from '@quadrel-enterprise-ui/auth';
import { TranslateNoOpLoader, TranslateLoader, TranslateModule, TranslatePipe } from '@ngx-translate/core';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { AnalysisSeriesInputListComponent } from './analysis-series-input-list.component';
import { InputService } from '../../../services/input.service';
import { fakeAppSetup, fakeAuthConfig, mockAuthorizationService, mockConfigService } from '../../../test/service-mocks';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { readJsonFile } from '../../../test/test-utils';
import { DocumentType } from '../../../models/enums/DocumentType';
import { BehaviorSubject, firstValueFrom } from 'rxjs';

describe('AnalysisSeriesInputListComponent', (): void => {
  let component: AnalysisSeriesInputListComponent;
  let fixture: ComponentFixture<AnalysisSeriesInputListComponent>;
  let inputService: InputService;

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
        AnalysisSeriesInputListComponent,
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
        TranslatePipe,
        provideMockStore({}),
        { provide: QD_FILE_MANAGER_TOKEN, useValue: {} }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();
    inputService = TestBed.inject(InputService);
  });

  beforeEach((): void => {
    fixture = TestBed.createComponent(AnalysisSeriesInputListComponent);
    component = fixture.componentInstance;
    fixture.autoDetectChanges();
  });

  it('component title is correct', async (): Promise<void> => {
    const config = await firstValueFrom(component.pageConfig$);
    expect(config.title.i18n).toBe('i18n.prezius.input.analysis-series-input-list.title');
  });

  describe('get protocolDocument()', (): void => {
    const protocolDocumentType = DocumentType.ANALYSIS_PROTOCOL;
    it('when map is set and contains key ${protocolDocumentType}, then return correct document', done => {
      const mockDocuments = new Map<DocumentType, PreziusDocument>();
      mockDocuments.set(protocolDocumentType, mockFetchDocumentResponse);
      documentsSubject.next(mockDocuments);

      component.ngOnInit();

      component.protocolDocument.subscribe(document => {
        expect(document).toEqual(mockFetchDocumentResponse);
        done();
      });
    });

    it('when map is set does not contain ${protocolDocumentType}, then return empty', done => {
      const mockDocuments = new Map<DocumentType, PreziusDocument>();
      mockDocuments.set(DocumentType.INVOICE, mockFetchDocumentResponse);
      documentsSubject.next(mockDocuments);

      component.protocolDocument.subscribe((data: PreziusDocument) => {
        expect(data).toBeUndefined();
        done();
      });
    });
  });

  it('get positionNumber()', (): void => {
    inputService.positionNumber = '123';

    expect(component.positionNumber).toBe('123');
  });
});
