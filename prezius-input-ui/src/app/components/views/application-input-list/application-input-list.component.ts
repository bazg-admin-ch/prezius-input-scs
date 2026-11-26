import { InputService } from '../../../services/input.service';
import {
  createMetadataStream,
  QdPageConfigCustom,
  QdPageModule,
  QdSectionModule
} from '@quadrel-enterprise-ui/framework';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { map, startWith } from 'rxjs/operators';
import { GetDocumentsByCorrelationIdService } from '../../../modules/openapi/api/get-documents-by-correlation-id.service';
import { QdAuthModule } from '@quadrel-enterprise-ui/auth';
import { FileUploaderComponent } from '../../files/file-uploader/file-uploader.component';
import { DocumentType } from '../../../models/enums/DocumentType';
import { resolveApplicationFormDownloadLink } from '../../../models/application-form-download-links';
import { AsyncPipe } from '@angular/common';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { BehaviorSubject, combineLatestWith, Observable } from 'rxjs';
import { Component, computed, inject, OnInit, Signal, signal, WritableSignal } from '@angular/core';
import { QdButtonModule } from '@quadrel-enterprise-ui/framework';
import { ServiceUrlsService } from '../../../services/service-urls.service';
import { WindowNavigationService } from '../../../services/window-navigation.service';
import { ServiceUrlsResponseDto } from '../../../modules/openapi';

export interface DocumentWithObservable {
  document: PreziusDocument;
  document$: Observable<PreziusDocument>;
}

export interface ApplicationInputHeaderFacets {
  businessId?: string;
  registrationDetailType?: string;
}

@Component({
  selector: 'app-application-input-list',
  templateUrl: './application-input-list.component.html',
  imports: [
    QdPageModule,
    QdSectionModule,
    QdAuthModule,
    QdButtonModule,
    FileUploaderComponent,
    AsyncPipe,
    TranslatePipe
  ]
})
export class ApplicationInputListComponent implements OnInit {
  private readonly inputService: InputService = inject(InputService);
  private readonly translateService: TranslateService = inject(TranslateService);
  private readonly getDocumentsService: GetDocumentsByCorrelationIdService = inject(GetDocumentsByCorrelationIdService);

  private readonly serviceUrlsService: ServiceUrlsService = inject(ServiceUrlsService);
  private readonly windowNavigationService: WindowNavigationService = inject(WindowNavigationService);

  private readonly fileCounts: WritableSignal<Record<string, number>> = signal({});

  readonly hasUploadedFiles: Signal<boolean> = computed(() =>
    Object.values(this.fileCounts()).some((count: number): boolean => count > 0)
  );

  private readonly metadataUpdates$ = createMetadataStream<ApplicationInputHeaderFacets>();

  documentsWithObservables$: Observable<DocumentWithObservable[]>;

  pageConfig$: Observable<QdPageConfigCustom<ApplicationInputHeaderFacets>> = this.translateService
    .stream('i18n.prezius.input.application-input-list.title')
    .pipe(
      map(title => ({
        title: {
          i18n: title
        },
        pageType: 'custom',
        headerFacets: [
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
        ],
        metadata$: this.metadataUpdates$
      }))
    );

  private readonly currentLanguage$: Observable<string> = this.translateService.onLangChange.pipe(
    map(event => event.lang),
    startWith(this.translateService.getCurrentLang())
  );

  formDownloadLink$: Observable<string | null>;

  get positionNumber(): string {
    return this.inputService.positionNumber;
  }

  ngOnInit(): void {
    this.metadataUpdates$.next({
      businessId: this.inputService.businessId,
      registrationDetailType: this.inputService.registrationDetailType
    });

    this.documentsWithObservables$ = this.getDocumentsService.getDocuments(this.inputService.correlationId).pipe(
      map(response => {
        const documents = (response.documents || []) as PreziusDocument[];
        return documents.map(doc => ({
          document: doc,
          document$: new BehaviorSubject<PreziusDocument>(doc).asObservable()
        }));
      })
    );

    this.formDownloadLink$ = this.documentsWithObservables$.pipe(
      combineLatestWith(this.currentLanguage$),
      map(([documentsWithObservables, language]) => {
        const hasApplicationForm = documentsWithObservables.some(
          item => item.document.documentType === DocumentType.APPLICATION_FORM
        );
        if (!hasApplicationForm) {
          return null;
        }
        return resolveApplicationFormDownloadLink(this.inputService.registrationDetailType, language);
      })
    );
  }

  onFileCountChange(documentType: string, fileCount: number): void {
    this.fileCounts.update((counts: Record<string, number>) => ({ ...counts, [documentType]: fileCount }));
  }

  navigateBackToApplication(): void {
    this.serviceUrlsService.getServiceUrls().subscribe((urls: ServiceUrlsResponseDto): void => {
      const baseUrl: string = urls.preziusApplicationServiceBaseUrl.replace(/\/+$/, '');
      this.windowNavigationService.navigateTo(`${baseUrl}/views/application/${this.inputService.correlationId}`);
    });
  }
}
