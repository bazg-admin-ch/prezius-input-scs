import { Component, OnInit, inject } from '@angular/core';
import { DocumentType } from '../../../models/enums/DocumentType';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { BehaviorSubject, map, Observable } from 'rxjs';
import { InputService } from '../../../services/input.service';
import { QdPageConfig, QdPageModule, QdSectionModule } from '@quadrel-enterprise-ui/framework';
import { TranslateService } from '@ngx-translate/core';
import { QdAuthModule } from '@quadrel-enterprise-ui/auth';
import { FileUploaderComponent } from '../../files/file-uploader/file-uploader.component';
import { AsyncPipe } from '@angular/common';

@Component({
  selector: 'app-complaint-input-list',
  templateUrl: './analysis-series-input-list.component.html',
  imports: [QdPageModule, QdSectionModule, QdAuthModule, FileUploaderComponent, AsyncPipe]
})
export class AnalysisSeriesInputListComponent implements OnInit {
  private readonly translateService: TranslateService = inject(TranslateService);
  private readonly inputService: InputService = inject(InputService);

  pageConfig$: Observable<QdPageConfig> = this.translateService
    .stream('i18n.prezius.input.analysis-series-input-list.title', {
      positionNumber: this.positionNumber ?? ''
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

  get protocolDocument(): Observable<PreziusDocument> {
    return new BehaviorSubject<PreziusDocument>(this.documents.get(DocumentType.ANALYSIS_PROTOCOL));
  }

  get positionNumber(): string {
    return this.inputService.positionNumber;
  }

  ngOnInit(): void {
    this.inputService.documents$.subscribe(documents => (this.documents = documents));
  }
}
