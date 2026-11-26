import { Component, OnInit, inject } from '@angular/core';
import { DocumentType } from '../../../models/enums/DocumentType';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { InputService } from '../../../services/input.service';
import { BehaviorSubject, map, Observable } from 'rxjs';
import { QdPageConfig, QdPageModule, QdSectionModule } from '@quadrel-enterprise-ui/framework';
import { TranslateService } from '@ngx-translate/core';
import { QdAuthModule } from '@quadrel-enterprise-ui/auth';
import { FileUploaderComponent } from '../../files/file-uploader/file-uploader.component';
import { AsyncPipe } from '@angular/common';

@Component({
  selector: 'app-position-input-list',
  templateUrl: './hallmarking-position-input-list.component.html',
  imports: [QdPageModule, QdSectionModule, QdAuthModule, FileUploaderComponent, AsyncPipe]
})
export class HallmarkingPositionInputListComponent implements OnInit {
  private readonly inputService: InputService = inject(InputService);
  private readonly translateService: TranslateService = inject(TranslateService);

  pageConfig$: Observable<QdPageConfig> = this.translateService
    .stream('i18n.prezius.input.position-input-list.title', {
      positionNumber: this.positionNumber
    })
    .pipe(
      map(title => ({
        title: {
          i18n: title
        },
        pageType: 'custom'
      }))
    );
  private documents: Map<DocumentType, PreziusDocument> = new Map<DocumentType, PreziusDocument>();

  get certificateDocument(): Observable<PreziusDocument> {
    return new BehaviorSubject<PreziusDocument>(this.documents.get(DocumentType.MATERIAL_CERTIFICATE));
  }
  get drawingDocument(): Observable<PreziusDocument> {
    return new BehaviorSubject<PreziusDocument>(this.documents.get(DocumentType.DRAWING));
  }
  get additionalDocumentsDocument(): Observable<PreziusDocument> {
    return new BehaviorSubject<PreziusDocument>(this.documents.get(DocumentType.ADDITIONAL_DOCUMENT));
  }
  get positionNumber(): string {
    return this.inputService.positionNumber;
  }

  ngOnInit(): void {
    this.inputService.documents$.subscribe(documents => (this.documents = documents));
  }
}
