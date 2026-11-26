import { inject, Injectable } from '@angular/core';
import { map, Observable, shareReplay } from 'rxjs';
import { ConfigurationService, DocumentUploadConfigurationDto } from '../modules/openapi';
import { DocumentType } from '../models/enums/DocumentType';

export type DocumentUploadConfigurations = Partial<Record<DocumentType, DocumentUploadConfigurationDto>>;

@Injectable({
  providedIn: 'root'
})
export class DocumentUploadConfigurationService {
  private readonly configurationService = inject(ConfigurationService);

  private readonly documentUploadConfigurations$ = this.configurationService.getConfiguration().pipe(
    map(configuration => configuration.documentUploadConfigurations ?? {}),
    shareReplay(1)
  );

  getDocumentUploadConfigurations(): Observable<DocumentUploadConfigurations> {
    return this.documentUploadConfigurations$ as Observable<DocumentUploadConfigurations>;
  }
}
