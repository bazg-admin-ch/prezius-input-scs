import { HttpClientTestingModule } from '@angular/common/http/testing';
import { inject, TestBed } from '@angular/core/testing';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { readJsonFile } from '../test/test-utils';
import { mockAuthorizationService, mockInputService } from '../test/service-mocks';
import { ActivatedRouteSnapshot } from '@angular/router';
import { of } from 'rxjs';
import { InputService } from '../services/input.service';
import { DocumentType } from '../models/enums/DocumentType';
import { PreziusDocument } from '../models/PreziusDocument';
import { PositionInputResolverService } from './position-input-resolver.service';

describe('PositionInputResolverService', (): void => {
  let serviceUnderTest: PositionInputResolverService;
  let inputService: InputService;

  const correlationId = 'c5d741a5-3649-4a5e-a542-665b27ef9bc6';
  const positionNumber = '4';
  const expectedBackUrl = 'https://google.com';
  const urlEncodedBackUrl = btoa(encodeURIComponent(expectedBackUrl));

  const mockActivatedRoute = (): ActivatedRouteSnapshot =>
    ({
      queryParams: { 'correlation-id': correlationId, back: urlEncodedBackUrl, pos: positionNumber }
    }) as unknown as ActivatedRouteSnapshot;

  beforeEach((): void => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        PositionInputResolverService,
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: InputService, useValue: mockInputService }
      ]
    });
    inputService = TestBed.inject(InputService);
  });

  beforeEach(inject(
    [PositionInputResolverService],
    (positionInputResolverService: PositionInputResolverService): void => {
      serviceUnderTest = positionInputResolverService;
    }
  ));

  it('when user has all roles then all documents are fetched', done => {
    const mockFetchDocumentResponse = readJsonFile('/response/get_document_by_type_response.json');
    inputService.fetchDocument = jest.fn().mockReturnValue(of(mockFetchDocumentResponse));
    (mockAuthorizationService.hasRole as jest.Mock).mockReturnValue(of(true));

    serviceUnderTest.resolve(mockActivatedRoute()).subscribe((response: Map<DocumentType, PreziusDocument>) => {
      expect(inputService.correlationId).toBe(correlationId);
      expect(inputService.positionNumber).toBe(positionNumber);
      expect(inputService.backUrl).toBe(expectedBackUrl);
      expect(inputService.fetchDocument).toHaveBeenCalledTimes(3);
      expect(inputService.fetchDocument).toHaveBeenCalledWith(DocumentType.MATERIAL_CERTIFICATE);
      expect(inputService.fetchDocument).toHaveBeenCalledWith(DocumentType.DRAWING);
      expect(inputService.fetchDocument).toHaveBeenCalledWith(DocumentType.ADDITIONAL_DOCUMENT);
      expect(response.size).toBe(3);
      expect(response.get(DocumentType.MATERIAL_CERTIFICATE)).toBe(mockFetchDocumentResponse);
      expect(response.get(DocumentType.DRAWING)).toBe(mockFetchDocumentResponse);
      expect(response.get(DocumentType.ADDITIONAL_DOCUMENT)).toBe(mockFetchDocumentResponse);
      done();
    });
  });

  it('when user has only the certificate role then only MATERIAL_CERTIFICATE is fetched', done => {
    const mockFetchDocumentResponse = readJsonFile('/response/get_document_by_type_response.json');
    inputService.fetchDocument = jest.fn().mockReturnValue(of(mockFetchDocumentResponse));
    (mockAuthorizationService.hasRole as jest.Mock).mockImplementation(filter => of(filter.resource === 'certificate'));

    serviceUnderTest.resolve(mockActivatedRoute()).subscribe((response: Map<DocumentType, PreziusDocument>) => {
      expect(inputService.fetchDocument).toHaveBeenCalledTimes(1);
      expect(inputService.fetchDocument).toHaveBeenCalledWith(DocumentType.MATERIAL_CERTIFICATE);
      expect(inputService.fetchDocument).not.toHaveBeenCalledWith(DocumentType.DRAWING);
      expect(inputService.fetchDocument).not.toHaveBeenCalledWith(DocumentType.ADDITIONAL_DOCUMENT);
      expect(response.get(DocumentType.MATERIAL_CERTIFICATE)).toBe(mockFetchDocumentResponse);
      expect(response.get(DocumentType.DRAWING)).toBeNull();
      expect(response.get(DocumentType.ADDITIONAL_DOCUMENT)).toBeNull();
      done();
    });
  });

  it('when user has only the drawing role then only DRAWING is fetched', done => {
    const mockFetchDocumentResponse = readJsonFile('/response/get_document_by_type_response.json');
    inputService.fetchDocument = jest.fn().mockReturnValue(of(mockFetchDocumentResponse));
    (mockAuthorizationService.hasRole as jest.Mock).mockImplementation(filter => of(filter.resource === 'drawing'));

    serviceUnderTest.resolve(mockActivatedRoute()).subscribe((response: Map<DocumentType, PreziusDocument>) => {
      expect(inputService.fetchDocument).toHaveBeenCalledTimes(1);
      expect(inputService.fetchDocument).toHaveBeenCalledWith(DocumentType.DRAWING);
      expect(inputService.fetchDocument).not.toHaveBeenCalledWith(DocumentType.MATERIAL_CERTIFICATE);
      expect(inputService.fetchDocument).not.toHaveBeenCalledWith(DocumentType.ADDITIONAL_DOCUMENT);
      expect(response.get(DocumentType.DRAWING)).toBe(mockFetchDocumentResponse);
      expect(response.get(DocumentType.MATERIAL_CERTIFICATE)).toBeNull();
      expect(response.get(DocumentType.ADDITIONAL_DOCUMENT)).toBeNull();
      done();
    });
  });

  it('when user has only the document role then only ADDITIONAL_DOCUMENT is fetched', done => {
    const mockFetchDocumentResponse = readJsonFile('/response/get_document_by_type_response.json');
    inputService.fetchDocument = jest.fn().mockReturnValue(of(mockFetchDocumentResponse));
    (mockAuthorizationService.hasRole as jest.Mock).mockImplementation(filter => of(filter.resource === 'document'));

    serviceUnderTest.resolve(mockActivatedRoute()).subscribe((response: Map<DocumentType, PreziusDocument>) => {
      expect(inputService.fetchDocument).toHaveBeenCalledTimes(1);
      expect(inputService.fetchDocument).toHaveBeenCalledWith(DocumentType.ADDITIONAL_DOCUMENT);
      expect(inputService.fetchDocument).not.toHaveBeenCalledWith(DocumentType.MATERIAL_CERTIFICATE);
      expect(inputService.fetchDocument).not.toHaveBeenCalledWith(DocumentType.DRAWING);
      expect(response.get(DocumentType.ADDITIONAL_DOCUMENT)).toBe(mockFetchDocumentResponse);
      expect(response.get(DocumentType.MATERIAL_CERTIFICATE)).toBeNull();
      expect(response.get(DocumentType.DRAWING)).toBeNull();
      done();
    });
  });
});
