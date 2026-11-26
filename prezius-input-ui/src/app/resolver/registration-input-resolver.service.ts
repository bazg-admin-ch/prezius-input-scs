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
export class RegistrationInputResolverService implements Resolve<Map<DocumentType, PreziusDocument>> {
  private readonly inputService = inject(InputService);
  private readonly generalResolverService = inject(GeneralResolverService);

  resolve(route: ActivatedRouteSnapshot): Observable<Map<DocumentType, PreziusDocument>> {
    this.inputService.correlationId = route.queryParams['correlationId'];
    this.inputService.registrationType = route.queryParams['registrationType'] ?? null;
    // The "back" query param is optional for this route (e.g. not provided by the "Dokumente verwalten" deep link).
    this.inputService.backUrl = route.queryParams['back']
      ? decodeURIComponent(atob(route.queryParams['back']))
      : null;

    // Call the endpoint for each needed document type only if the user has the required role
    const documentTypesWithRoles: DocumentTypeWithRole[] = [
      {
        documentType: DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS,
        roleFilter: { system: 'prezius', resource: 'registration-document', operation: 'read' }
      }
    ];

    return this.generalResolverService.getDocuments(documentTypesWithRoles);
  }
}
