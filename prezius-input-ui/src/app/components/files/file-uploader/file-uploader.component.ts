import { Component, EventEmitter, inject, Input, OnInit, Output } from '@angular/core';
import {
  QD_FILE_MANAGER_TOKEN,
  QdFileCollectorConfig,
  QdFileMetadataField,
  QdSectionConfig,
  QdSectionModule,
  QdFileCollectorModule,
  QdNotificationsModule
} from '@quadrel-enterprise-ui/framework';
import { QdRoleFilter } from '@quadrel-enterprise-ui/auth';
import {
  CLASSIFICATION_EXTERN_VALUE,
  CLASSIFICATION_INTERN_VALUE,
  CLASSIFICATION_METADATA_FIELD_NAME,
  FileManager
} from './file-manager';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { PreziusFile } from '../../../models/PreziusFile';
import { combineLatest, Observable } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import {
  DocumentUploadConfigurations,
  DocumentUploadConfigurationService
} from '../../../services/document-upload-configuration.service';
import { Store } from '@ngrx/store';
import { AppState } from '../../../shared/store/reducers/app.reducer';
import { FF_PREZIUS_3_0 } from '../../../shared/store/selectors/feature-flags.selector';
import { InputService } from '../../../services/input.service';
import { resolveRegistrationDetailTypeMarkImageLabelKey } from '../../../shared/utils/registration-detail-type-label';
import { DocumentType } from '../../../models/enums/DocumentType';

@Component({
  selector: 'app-file-uploader',
  templateUrl: './file-uploader.component.html',
  providers: [
    {
      provide: QD_FILE_MANAGER_TOKEN,
      useClass: FileManager
    }
  ],
  imports: [QdSectionModule, QdFileCollectorModule, QdNotificationsModule]
})
export class FileUploaderComponent implements OnInit {
  private readonly fileManager = inject<FileManager>(QD_FILE_MANAGER_TOKEN);
  private readonly translateService = inject(TranslateService);
  private readonly documentUploadConfigurationService = inject(DocumentUploadConfigurationService);
  private readonly store = inject<Store<AppState>>(Store);
  private readonly inputService = inject(InputService);

  @Input() document: Observable<PreziusDocument> = null;
  @Input() readonly: boolean = false;
  @Input() deleteRoleFilter: QdRoleFilter = null;
  @Input() showClassificationToggle: boolean = false;

  @Output() readonly fileCountChange = new EventEmitter<number>();

  private preziusFiles: PreziusFile[] = [];
  private allowedFileExtensions: string[] = [];

  private title: string = null;
  private isLocked: boolean = false;
  protected resolvedDocument: PreziusDocument = null;
  allowedFileTypes: string = '';

  get documentTitle(): string {
    return this.title;
  }

  get documentId(): string {
    return this.resolvedDocument.documentId;
  }
  get sectionConfig(): QdSectionConfig {
    return {
      title: { i18n: this.title },
      actions: this.isLocked ? [] : [{ type: 'addNew', icon: '' }]
    };
  }

  qdFileCollectorConfig: QdFileCollectorConfig = {
    allowedMimeTypes: [],
    invalidMimeTypeErrorMessageI18n: '',
    allowedFileNamePattern: '^[A-Za-z0-9 _-]+\\.[A-Za-z0-9]+$',
    invalidFileNameErrorMessageI18n: 'i18n.prezius.input.invalid.fileName',
    maxFileSizeInBytes: 1024 * 1024,
    allowedFilesDescriptionI18n: '',
    files: []
  };

  ngOnInit(): void {
    this.fileManager.setDeleteRoleFilter(this.deleteRoleFilter);

    if (this.showClassificationToggle) {
      this.qdFileCollectorConfig.metadata = this.buildClassificationMetadataFields();
    }

    this.fileManager.fileCount$.subscribe((fileCount: number): void => this.fileCountChange.emit(fileCount));

    combineLatest([
      this.document,
      this.store.select(FF_PREZIUS_3_0),
      this.documentUploadConfigurationService.getDocumentUploadConfigurations()
    ]).subscribe(
      ([document, isFeatureEnabled, documentUploadConfigurations]: [
        PreziusDocument,
        boolean,
        DocumentUploadConfigurations
      ]): void => {
        // document can be null/undefined if the user lacks the required role or the backend request failed
        if (!document) {
          this.resolvedDocument = null;
          return;
        }

        this.resolvedDocument = document;
        this.setTitle();
        this.applyDocumentUploadConfiguration(documentUploadConfigurations);
        this.fileManager.setPreziusDocument(document);
        this.preziusFiles = document.files;
        this.qdFileCollectorConfig.files = this.preziusFiles.map(file =>
          FileManager.preziusFileToQdCollectedFile(file)
        );

        // Set readonly if explicitly set, or if document is locked and feature flag is enabled
        const isLockedAndFeatureEnabled = isFeatureEnabled && document.locked;
        this.isLocked = isLockedAndFeatureEnabled;
        this.qdFileCollectorConfig.readonly = this.readonly || isLockedAndFeatureEnabled;
      }
    );

    this.translateService.onLangChange.subscribe((): void => {
      if (this.resolvedDocument === null) {
        return;
      }
      this.setTitle();
      this.updateInvalidMimeTypeErrorMessage();
    });
  }

  private setTitle(): void {
    const documentType = this.resolvedDocument.documentType;
    if (documentType === DocumentType.MARK_IMAGE) {
      this.title = this.translateService.instant(
        resolveRegistrationDetailTypeMarkImageLabelKey(this.inputService.registrationDetailType)
      );
      return;
    }
    this.title = this.translateService.instant('i18n.prezius.input.document-type.' + documentType + '.title');
  }

  private applyDocumentUploadConfiguration(documentUploadConfigurations: DocumentUploadConfigurations): void {
    const documentUploadConfiguration = documentUploadConfigurations[this.resolvedDocument.documentType];

    if (documentUploadConfiguration === undefined) {
      throw new Error(`Missing document upload configuration for document type ${this.resolvedDocument.documentType}`);
    }

    this.qdFileCollectorConfig.allowedMimeTypes = documentUploadConfiguration.allowedMimeTypes ?? [];
    this.allowedFileExtensions = documentUploadConfiguration.allowedFileExtensions ?? [];
    this.allowedFileTypes = this.allowedFileExtensions
      .map(fileExtension => `.${fileExtension.toLowerCase()}`)
      .join(', ');
    this.updateInvalidMimeTypeErrorMessage();
  }

  private updateInvalidMimeTypeErrorMessage(): void {
    this.qdFileCollectorConfig.invalidMimeTypeErrorMessageI18n = this.translateService.instant(
      'i18n.prezius.input.invalid.fileType',
      { allowedFileTypes: this.allowedFileTypes }
    );
  }

  private buildClassificationMetadataFields(): QdFileMetadataField[] {
    return [
      {
        type: 'dropdown',
        name: CLASSIFICATION_METADATA_FIELD_NAME,
        label: { i18n: 'i18n.prezius.input.classification.label' },
        defaultValue: CLASSIFICATION_INTERN_VALUE,
        options: [
          { i18n: 'i18n.prezius.input.classification.intern', value: CLASSIFICATION_INTERN_VALUE },
          { i18n: 'i18n.prezius.input.classification.extern', value: CLASSIFICATION_EXTERN_VALUE }
        ]
      }
    ];
  }
}
