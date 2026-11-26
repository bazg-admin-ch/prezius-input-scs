import { Injectable, inject } from '@angular/core';
import {
  QdCollectedFile,
  QdFileDetails,
  QdFileManager,
  QdNotificationsService,
  QdUploadProgress
} from '@quadrel-enterprise-ui/framework';
import { BehaviorSubject, Observable, of, switchMap, take, tap } from 'rxjs';
import { PreziusFile } from '../../../models/PreziusFile';
import { PreziusDocument } from '../../../models/PreziusDocument';
import { InputService } from '../../../services/input.service';
import { QdAuthorizationService, QdRoleFilter } from '@quadrel-enterprise-ui/auth';

export const CLASSIFICATION_METADATA_FIELD_NAME = 'classification';
export const CLASSIFICATION_EXTERN_VALUE = 'EXTERN';
export const CLASSIFICATION_INTERN_VALUE = 'INTERN';

@Injectable()
export class FileManager implements QdFileManager {
  private readonly inputService = inject(InputService);
  private readonly authorizationService = inject(QdAuthorizationService);
  private readonly notificationsService = inject(QdNotificationsService);

  private preziusDocument: PreziusDocument = null;
  private deleteRoleFilter: QdRoleFilter = null;
  private readonly fileCount = new BehaviorSubject<number>(0);

  readonly fileCount$: Observable<number> = this.fileCount.asObservable();

  public setPreziusDocument(preziusDocument: PreziusDocument): void {
    this.preziusDocument = preziusDocument;
    this.fileCount.next(preziusDocument?.files?.length ?? 0);
  }

  public setDeleteRoleFilter(deleteRoleFilter: QdRoleFilter): void {
    this.deleteRoleFilter = deleteRoleFilter;
  }

  static preziusFileToQdCollectedFile(preziusFile: PreziusFile) {
    return {
      id: preziusFile.fileId,
      type: undefined,
      name: preziusFile.fileName,
      size: preziusFile.fileSize,
      downloadUrl: window.document.baseURI + `files/${preziusFile.fileId}`
    };
  }

  upload(file: File, details?: QdFileDetails): Observable<QdUploadProgress> {
    const publishForBusinessPartner = details?.metadata?.[CLASSIFICATION_METADATA_FIELD_NAME] === CLASSIFICATION_EXTERN_VALUE;
    return this.inputService.uploadFile(file, this.preziusDocument.documentId, publishForBusinessPartner).pipe(
      tap((progress: QdUploadProgress): void => {
        if (progress.progress === 100 && progress.collectedFile) {
          this.fileCount.next(this.fileCount.value + 1);
        }
      })
    );
  }

  delete(collectedFile: QdCollectedFile): Observable<boolean> {
    if (!this.deleteRoleFilter) {
      return this.inputService.deleteFile(collectedFile['id']).pipe(tap((deleted: boolean): void => this.decrementFileCountIfDeleted(deleted)));
    }

    return this.authorizationService.hasRole(this.deleteRoleFilter).pipe(
      take(1),
      switchMap((hasRole: boolean) => {
        if (hasRole) {
          return this.inputService.deleteFile(collectedFile['id']);
        }
        this.notificationsService.add(this.preziusDocument.documentId, {
          state: 'warning',
          i18n: 'i18n.prezius.input.notifications.delete-not-allowed'
        });
        return of(false);
      }),
      tap((deleted: boolean): void => this.decrementFileCountIfDeleted(deleted))
    );
  }

  private decrementFileCountIfDeleted(deleted: boolean): void {
    if (deleted) {
      this.fileCount.next(Math.max(0, this.fileCount.value - 1));
    }
  }
}
