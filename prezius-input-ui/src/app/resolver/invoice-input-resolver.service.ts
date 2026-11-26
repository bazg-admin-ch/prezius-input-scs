import { Injectable, inject } from '@angular/core';
import { ActivatedRouteSnapshot, Resolve } from '@angular/router';
import { InputService } from '../services/input.service';
import { PreziusDocument } from '../models/PreziusDocument';
import { DocumentType } from '../models/enums/DocumentType';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class InvoiceInputResolverService implements Resolve<Map<DocumentType, PreziusDocument>> {
  private readonly inputService = inject(InputService);

  resolve(route: ActivatedRouteSnapshot): Observable<Map<DocumentType, PreziusDocument>> {
    this.inputService.correlationId = route.queryParams['correlation-id'];
    this.inputService.backUrl = decodeURIComponent(atob(route.queryParams['back']));

    return this.inputService.fetchAllDocuments();
  }
}
