import { Injectable, inject } from '@angular/core';
import { ActivatedRouteSnapshot, Resolve } from '@angular/router';
import { Observable, of } from 'rxjs';
import { InputService } from '../services/input.service';

@Injectable({
  providedIn: 'root'
})
export class AuditInputResolverService implements Resolve<void> {
  private readonly inputService = inject(InputService);

  resolve(route: ActivatedRouteSnapshot): Observable<void> {
    this.inputService.correlationId = route.queryParams['correlationId'];
    this.inputService.legalBasis = route.queryParams['legalBasis'] ?? null;

    return of(void 0);
  }
}
