import { Component, inject } from '@angular/core';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { map, Observable, of } from 'rxjs';
import { InputService } from '../../../services/input.service';
import { QdPageConfig, QdPageModule, QdSectionModule } from '@quadrel-enterprise-ui/framework';
import { QdAuthorizationService, QdAuthModule } from '@quadrel-enterprise-ui/auth';
import { DocumentType } from '../../../models/enums/DocumentType';
import { FileUploaderComponent } from '../../files/file-uploader/file-uploader.component';
import { AsyncPipe } from '@angular/common';

@Component({
  selector: 'app-invoice-input-list',
  templateUrl: './invoice-input-list.component.html',
  imports: [QdPageModule, QdAuthModule, QdSectionModule, FileUploaderComponent, AsyncPipe]
})
export class InvoiceInputListComponent {
  private readonly inputService = inject(InputService);
  private readonly authorizationService = inject(QdAuthorizationService);

  readonly documents$: Observable<PreziusDocument[]> = this.inputService.documents$.pipe(
    map((documentsMap: Map<DocumentType, PreziusDocument>) => Array.from(documentsMap.values()))
  );

  readonly readonly$: Observable<boolean> = this.authorizationService
    .hasRole({ system: 'prezius', resource: 'invoice', operation: 'delete' })
    .pipe(map((hasRole: boolean) => !hasRole));

  pageConfig: QdPageConfig = {
    title: { i18n: 'i18n.prezius.input.invoice-input-list.title' },
    pageType: 'custom'
  };

  documentAsObservable(document: PreziusDocument): Observable<PreziusDocument> {
    return of(document);
  }
}
