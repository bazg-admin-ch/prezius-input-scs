import { TestBed } from '@angular/core/testing';
import { firstValueFrom, defer, of } from 'rxjs';
import { ConfigurationDTO, ConfigurationService } from '../modules/openapi';
import { DocumentType } from '../models/enums/DocumentType';
import { DocumentUploadConfigurationService } from './document-upload-configuration.service';
import configurationResponse from '../../../../prezius-input-service/src/test/resources/rest-bodies/response/upload_configuration.json';

describe('DocumentUploadConfigurationService', (): void => {
  let serviceUnderTest: DocumentUploadConfigurationService;
  let configurationService: jest.Mocked<ConfigurationService>;

  beforeEach((): void => {
    const configurationServiceMock = {
      getConfiguration: jest.fn()
    };

    TestBed.configureTestingModule({
      providers: [
        DocumentUploadConfigurationService,
        { provide: ConfigurationService, useValue: configurationServiceMock }
      ]
    });

    configurationService = TestBed.inject(ConfigurationService) as jest.Mocked<ConfigurationService>;
    jest.clearAllMocks();
  });

  it('should return the document upload configurations from the backend configuration', async (): Promise<void> => {
    const documentUploadConfigurations = {
      [DocumentType.MATERIAL_CERTIFICATE]: {
        allowedMimeTypes: ['application/pdf'],
        allowedFileExtensions: ['pdf']
      },
      [DocumentType.DRAWING]: {
        allowedMimeTypes: ['application/pdf', 'application/xml'],
        allowedFileExtensions: ['pdf', 'xml']
      }
    };

    configurationService.getConfiguration.mockReturnValue(
      of({ documentUploadConfigurations } as ConfigurationDTO) as any
    );

    serviceUnderTest = TestBed.inject(DocumentUploadConfigurationService);

    const result = await firstValueFrom(serviceUnderTest.getDocumentUploadConfigurations());

    expect(result).toEqual(documentUploadConfigurations);
    expect(configurationService.getConfiguration).toHaveBeenCalledTimes(1);
  });

  it('should fall back to an empty configuration when the backend response does not provide any upload configuration', async (): Promise<void> => {
    configurationService.getConfiguration.mockReturnValue(of({} as ConfigurationDTO) as any);

    serviceUnderTest = TestBed.inject(DocumentUploadConfigurationService);

    const result = await firstValueFrom(serviceUnderTest.getDocumentUploadConfigurations());

    expect(result).toEqual({});
  });

  it('should expose registration upload formats from the shared backend response fixture', async (): Promise<void> => {
    configurationService.getConfiguration.mockReturnValue(of(configurationResponse as ConfigurationDTO) as any);
    serviceUnderTest = TestBed.inject(DocumentUploadConfigurationService);

    const configurations = await firstValueFrom(serviceUnderTest.getDocumentUploadConfigurations());
    const registration = configurations[DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS];

    expect(registration.allowedFileExtensions).toEqual(['pdf', 'dxf', 'xml', 'las', 'jpg', 'png', 'tiff']);
    expect(registration.allowedMimeTypes).toContain('application/pdf');
    expect(registration.allowedMimeTypes).toContain('image/jpeg');
  });

  it('should share and replay the backend configuration across subscribers', async (): Promise<void> => {
    let sourceSubscriptionCount = 0;
    const documentUploadConfigurations = {
      [DocumentType.MATERIAL_CERTIFICATE]: {
        allowedMimeTypes: ['application/pdf'],
        allowedFileExtensions: ['pdf']
      }
    };

    configurationService.getConfiguration.mockReturnValue(
      defer(() => {
        sourceSubscriptionCount++;
        return of({ documentUploadConfigurations } as ConfigurationDTO);
      }) as any
    );

    serviceUnderTest = TestBed.inject(DocumentUploadConfigurationService);

    const firstResult = await firstValueFrom(serviceUnderTest.getDocumentUploadConfigurations());
    const secondResult = await firstValueFrom(serviceUnderTest.getDocumentUploadConfigurations());

    expect(firstResult).toEqual(documentUploadConfigurations);
    expect(secondResult).toEqual(documentUploadConfigurations);
    expect(sourceSubscriptionCount).toBe(1);
    expect(configurationService.getConfiguration).toHaveBeenCalledTimes(1);
  });
});
