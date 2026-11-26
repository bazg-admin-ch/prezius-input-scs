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
import { AnalysisPositionInputResolverService } from './analysis-position-input-resolver.service';

describe('AnalysisPositionInputResolverService', (): void => {
  let serviceUnderTest: AnalysisPositionInputResolverService;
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
        AnalysisPositionInputResolverService,
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: InputService, useValue: mockInputService }
      ]
    });
    inputService = TestBed.inject(InputService);
  });

  beforeEach(inject(
    [AnalysisPositionInputResolverService],
    (analysisPositionInputResolverService: AnalysisPositionInputResolverService): void => {
      serviceUnderTest = analysisPositionInputResolverService;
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
      expect(inputService.fetchDocument).toHaveBeenCalledTimes(2);
      expect(inputService.fetchDocument).toHaveBeenCalledWith(DocumentType.TEST_REPORT);
      expect(inputService.fetchDocument).toHaveBeenCalledWith(DocumentType.ADDITIONAL_DOCUMENT);
      expect(response.size).toBe(2);
      expect(response.get(DocumentType.TEST_REPORT)).toBe(mockFetchDocumentResponse);
      expect(response.get(DocumentType.ADDITIONAL_DOCUMENT)).toBe(mockFetchDocumentResponse);
      done();
    });
  });

  it('when user has only the report role then only TEST_REPORT is fetched', done => {
    const mockFetchDocumentResponse = readJsonFile('/response/get_document_by_type_response.json');
    inputService.fetchDocument = jest.fn().mockReturnValue(of(mockFetchDocumentResponse));
    (mockAuthorizationService.hasRole as jest.Mock).mockImplementation(filter => of(filter.resource === 'report'));

    serviceUnderTest.resolve(mockActivatedRoute()).subscribe((response: Map<DocumentType, PreziusDocument>) => {
      expect(inputService.fetchDocument).toHaveBeenCalledTimes(1);
      expect(inputService.fetchDocument).toHaveBeenCalledWith(DocumentType.TEST_REPORT);
      expect(inputService.fetchDocument).not.toHaveBeenCalledWith(DocumentType.ADDITIONAL_DOCUMENT);
      expect(response.get(DocumentType.TEST_REPORT)).toBe(mockFetchDocumentResponse);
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
      expect(inputService.fetchDocument).not.toHaveBeenCalledWith(DocumentType.TEST_REPORT);
      expect(response.get(DocumentType.ADDITIONAL_DOCUMENT)).toBe(mockFetchDocumentResponse);
      expect(response.get(DocumentType.TEST_REPORT)).toBeNull();
      done();
    });
  });
});
