import { Injectable, inject } from '@angular/core';
import { ActivatedRouteSnapshot, Resolve } from '@angular/router';
import { InputService } from '../services/input.service';
import { Observable, of } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ApplicationInputResolverService implements Resolve<void> {
  private readonly inputService = inject(InputService);

  resolve(route: ActivatedRouteSnapshot): Observable<void> {
    this.inputService.correlationId = route.queryParams['correlationId'];
    this.inputService.registrationDetailType = route.queryParams['registrationDetailType'];
    this.inputService.backUrl = decodeURIComponent(atob(route.queryParams['back']));
    // Optional facets for the "Gesuchsnummer" header facet; not sent by all callers yet.
    this.inputService.businessId = route.queryParams['applicationBusinessId'] ?? null;

    return of(void 0);
  }
}
