import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ServiceURLService, ServiceUrlsResponseDto } from '../modules/openapi';

@Injectable({
  providedIn: 'root'
})
export class ServiceUrlsService {
  private readonly serviceUrl = inject(ServiceURLService);

  getServiceUrls(): Observable<ServiceUrlsResponseDto> {
    return this.serviceUrl.getServiceUrls();
  }
}
