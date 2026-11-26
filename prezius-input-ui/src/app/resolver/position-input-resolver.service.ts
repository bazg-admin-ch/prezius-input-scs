import { Injectable, inject } from '@angular/core';
import { ActivatedRouteSnapshot, Resolve } from '@angular/router';
import { InputService } from '../services/input.service';
import { PreziusDocument } from '../models/PreziusDocument';
import { DocumentType } from '../models/enums/DocumentType';
import { Observable } from 'rxjs';
import { DocumentTypeWithRole, GeneralResolverService } from './general-resolver.service';

@Injectable({
  providedIn: 'root'
})
export class PositionInputResolverService implements Resolve<Map<DocumentType, PreziusDocument>> {
  private readonly inputService = inject(InputService);
  private readonly generalResolverService = inject(GeneralResolverService);

  resolve(route: ActivatedRouteSnapshot): Observable<Map<DocumentType, PreziusDocument>> {
    this.inputService.correlationId = route.queryParams['correlation-id'];
    this.inputService.backUrl = decodeURIComponent(atob(route.queryParams['back']));
    this.inputService.positionNumber = route.queryParams['pos'];

    // Call the endpoint for each needed document type only if the user has the required role
    const documentTypesWithRoles: DocumentTypeWithRole[] = [
      {
        documentType: DocumentType.MATERIAL_CERTIFICATE,
        roleFilter: { system: 'prezius', resource: 'certificate', operation: 'read' }
      },
      { documentType: DocumentType.DRAWING, roleFilter: { system: 'prezius', resource: 'drawing', operation: 'read' } },
      {
        documentType: DocumentType.ADDITIONAL_DOCUMENT,
        roleFilter: { system: 'prezius', resource: 'document', operation: 'read' }
      }
    ];

    return this.generalResolverService.getDocuments(documentTypesWithRoles);
  }
}
