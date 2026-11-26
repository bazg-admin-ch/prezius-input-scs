import { Injectable, inject } from '@angular/core';
import { InputService } from '../services/input.service';
import { PreziusDocument } from '../models/PreziusDocument';
import { DocumentType } from '../models/enums/DocumentType';
import { catchError, map, Observable, of, switchMap, zip } from 'rxjs';
import { QdAuthorizationService, QdRoleFilter } from '@quadrel-enterprise-ui/auth';

export interface DocumentTypeWithRole {
  documentType: DocumentType;
  roleFilter: QdRoleFilter;
}

@Injectable({
  providedIn: 'root'
})
export class GeneralResolverService {
  private readonly inputService = inject(InputService);
  private readonly authorizationService = inject(QdAuthorizationService);

  getDocuments(documentTypesWithRoles: DocumentTypeWithRole[]): Observable<Map<DocumentType, PreziusDocument>> {
    const documentsRequests: Observable<[DocumentType, PreziusDocument]>[] = documentTypesWithRoles.map(
      ({ documentType, roleFilter }) => {
        return this.authorizationService.hasRole(roleFilter).pipe(
          switchMap((hasRole: boolean) => {
            if (!hasRole) {
              return of(null);
            }
            return this.inputService.fetchDocument(documentType).pipe(catchError(() => of(null)));
          }),
          map((document): [DocumentType, PreziusDocument] => [documentType, document])
        );
      }
    );

    return zip(documentsRequests).pipe(
      map((entries: [DocumentType, PreziusDocument][]) => {
        const resultMap: Map<DocumentType, PreziusDocument> = new Map();
        entries.forEach(([documentType, document]) => {
          resultMap.set(documentType, document);
        });
        return resultMap;
      })
    );
  }
}
