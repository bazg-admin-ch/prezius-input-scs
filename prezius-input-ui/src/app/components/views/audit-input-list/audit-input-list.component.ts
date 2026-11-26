import { Component, computed, inject, Signal, signal, WritableSignal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { AsyncPipe } from '@angular/common';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { BehaviorSubject, map, Observable, startWith } from 'rxjs';
import { QdButtonModule, QdPageConfig, QdPageModule, QdSectionModule } from '@quadrel-enterprise-ui/framework';
import { QdApplicationRoleFilter, QdAuthModule, QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { InputService } from '../../../services/input.service';
import { ServiceUrlsService } from '../../../services/service-urls.service';
import { WindowNavigationService } from '../../../services/window-navigation.service';
import { ServiceUrlsResponseDto } from '../../../modules/openapi';
import { DocumentType } from '../../../models/enums/DocumentType';
import { LegalBasis } from '../../../models/enums/LegalBasis';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { resolveAuditFormDownloadLink } from '../../../models/audit-form-download-links';
import { GetDocumentsByCorrelationIdService } from '../../../modules/openapi/api/get-documents-by-correlation-id.service';
import { FileUploaderComponent } from '../../files/file-uploader/file-uploader.component';

export interface AuditDocumentWithObservable {
  document: PreziusDocument;
  document$: Observable<PreziusDocument>;
}

@Component({
  selector: 'app-audit-input-list',
  templateUrl: './audit-input-list.component.html',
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
export class AuditInputListComponent {
  private readonly inputService: InputService = inject(InputService);
  private readonly getDocumentsService: GetDocumentsByCorrelationIdService = inject(GetDocumentsByCorrelationIdService);
  private readonly authorizationService: QdAuthorizationService = inject(QdAuthorizationService);
  private readonly translateService: TranslateService = inject(TranslateService);
  private readonly serviceUrlsService: ServiceUrlsService = inject(ServiceUrlsService);
  private readonly windowNavigationService: WindowNavigationService = inject(WindowNavigationService);

  readonly pageConfig: QdPageConfig = {
    title: { i18n: 'i18n.prezius.input.audit-input-list.title' },
    pageType: 'custom'
  };

  readonly documentsWithObservables$: Observable<AuditDocumentWithObservable[]> = this.getDocumentsService
    .getDocuments(this.inputService.correlationId)
    .pipe(
      map(response =>
        ((response.documents || []) as PreziusDocument[])
          .map(document => ({ document, document$: new BehaviorSubject<PreziusDocument>(document).asObservable() }))
          .sort((a, b) => this.documentOrder(a.document) - this.documentOrder(b.document))
      )
    );

  resourceOf(document: PreziusDocument): string {
    return document.documentType === DocumentType.AUDIT_REPORT ? 'audit-report' : 'audit-document';
  }

  showClassificationToggle(document: PreziusDocument): boolean {
    return document.documentType === DocumentType.AUDIT_REPORT && this.isReportClassificationEnabled;
  }

  private documentOrder(document: PreziusDocument): number {
    return document.documentType === DocumentType.AUDIT_REPORT ? 0 : 1;
  }

  // A role granted for all partners corresponds to AuthorizationInfo.isControlOffice() in the backend.
  readonly isControlOffice: Signal<boolean> = toSignal(
    this.authorizationService.hasRoleForAllPartners(
      QdApplicationRoleFilter.hasRoleForAllPartners({
        system: 'prezius',
        resource: 'audit-document',
        operation: 'read'
      })
    ),
    { initialValue: false }
  );

  // External publication of reports is only allowed for GwG audits; EMKG reports remain internal.
  readonly isReportClassificationEnabled: boolean = this.inputService.legalBasis === LegalBasis.GWG;

  readonly formDownloadLabelKey: string | null = Object.values(LegalBasis).includes(
    this.inputService.legalBasis as LegalBasis
  )
    ? `i18n.prezius.input.audit-input-list.form-download.linkLabel.${this.inputService.legalBasis}`
    : null;

  private readonly currentLanguage: Signal<string> = toSignal(
    this.translateService.onLangChange.pipe(
      map(event => event.lang),
      startWith(this.translateService.getCurrentLang())
    ),
    { requireSync: true }
  );

  readonly formDownloadLink: Signal<string | null> = computed(() =>
    resolveAuditFormDownloadLink(this.inputService.legalBasis, this.currentLanguage())
  );

  private readonly fileCounts: WritableSignal<Partial<Record<string, number>>> = signal({});

  readonly hasUploadedFiles: Signal<boolean> = computed(() =>
    Object.values(this.fileCounts()).some((fileCount: number): boolean => fileCount > 0)
  );

  onFileCountChange(documentType: string, fileCount: number): void {
    this.fileCounts.update(fileCounts => ({ ...fileCounts, [documentType]: fileCount }));
  }

  navigateBackToAuditCase(): void {
    this.serviceUrlsService.getServiceUrls().subscribe((urls: ServiceUrlsResponseDto): void => {
      const baseUrl: string = urls.preziusAuditServiceBaseUrl.replace(/\/+$/, '');
      this.windowNavigationService.navigateTo(`${baseUrl}/views/audit-case/${this.inputService.correlationId}`);
    });
  }
}
