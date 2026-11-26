import { Injectable, inject } from '@angular/core';
import { HttpEventType } from '@angular/common/http';
import { BehaviorSubject, filter, map, Observable, tap } from 'rxjs';
import { PreziusDocument } from '../models/PreziusDocument';
import { PreziusFile } from '../models/PreziusFile';
import { FileManager } from '../components/files/file-uploader/file-manager';
import { QdNotificationsService, QdUploadProgress } from '@quadrel-enterprise-ui/framework';
import { DocumentType } from '../models/enums/DocumentType';
import { FilesService } from '../modules/openapi/api/files.service';
import { GetFileApiService } from '../modules/openapi/api/get-file-api.service';
import { DeleteFileByIdService } from '../modules/openapi/api/delete-file-by-id.service';
import { DocumentsService, GetDocumentResponseDto, GetDocumentsResponseDto } from '../modules/openapi';

@Injectable({
  providedIn: 'root'
})
export class InputService {
  private readonly filesService = inject(FilesService);
  private readonly documentsService = inject(DocumentsService);
  private readonly getFileApiService = inject(GetFileApiService);
  private readonly deleteFileByIdService = inject(DeleteFileByIdService);
  private readonly notificationService = inject(QdNotificationsService);

  backUrl: string = null;
  correlationId: string = null;
  positionNumber: string = null;
  registrationDetailType: string = null;
  businessId: string = null;
  registrationType: string = null;
  legalBasis: string = null;
  private readonly documents = new BehaviorSubject<Map<DocumentType, PreziusDocument>>(
    new Map<DocumentType, PreziusDocument>()
  );

  get documents$() {
    return this.documents.asObservable();
  }

  fetchDocument(documentType: DocumentType): Observable<PreziusDocument> {
    return this.documentsService.getDocument(this.correlationId, documentType as any).pipe(
      map((document: GetDocumentResponseDto) => document as PreziusDocument),
      tap((document: PreziusDocument) => {
        this.documents.next(this.documents.value.set(documentType, document));
      })
    );
  }

  fetchAllDocuments(): Observable<Map<DocumentType, PreziusDocument>> {
    return this.documentsService.getDocuments(this.correlationId).pipe(
      map((response: GetDocumentsResponseDto) => {
        const documentsMap = new Map<DocumentType, PreziusDocument>();
        (response.documents ?? []).forEach(doc => {
          documentsMap.set(doc.documentType as DocumentType, doc as PreziusDocument);
        });
        return documentsMap;
      }),
      tap((documentsMap: Map<DocumentType, PreziusDocument>) => {
        this.documents.next(documentsMap);
      })
    );
  }

  downloadFile(fileId: string) {
    return this.getFileApiService.downloadFile(fileId, 'response', false);
  }

  uploadFile(file: File, documentId: string, publishForBusinessPartner = false): Observable<QdUploadProgress> {
    return this.filesService.uploadFile(documentId, file, publishForBusinessPartner, 'events', true).pipe(
      map(httpEvent => {
        if (httpEvent.type === HttpEventType.UploadProgress) {
          return {
            progress: Math.min(Math.round(100 * (httpEvent.loaded / httpEvent.total)), 99)
          };
        }

        if (httpEvent.type === HttpEventType.Response) {
          return {
            progress: 100,
            collectedFile: FileManager.preziusFileToQdCollectedFile(httpEvent.body as PreziusFile)
          };
        }

        if (httpEvent.type === HttpEventType.ResponseHeader && httpEvent.status !== 200) {
          this.notificationService.add(documentId, {
            state: 'critical',
            lifeTime: 2,
            i18n: 'i18n.prezius.input.notifications.file-upload-failed'
          });
          return {
            progress: 0,
            collectedFile: null
          };
        }

        return undefined;
      }),
      filter((progress: QdUploadProgress | undefined): progress is QdUploadProgress => progress !== undefined)
    );
  }

  deleteFile(fileId: string) {
    return this.deleteFileByIdService.deleteFile(fileId).pipe(map(() => true));
  }
}
