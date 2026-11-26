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
import { AnalysisSeriesInputResolverService } from './analysis-series-input-resolver.service';

describe('AnalysisSeriesInputResolverService', (): void => {
  let serviceUnderTest: AnalysisSeriesInputResolverService;
  let inputService: InputService;

  beforeEach((): void => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        AnalysisSeriesInputResolverService,
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: InputService, useValue: mockInputService }
      ]
    });
    inputService = TestBed.inject(InputService);
  });

  beforeEach(inject(
    [AnalysisSeriesInputResolverService],
    (analysisSeriesInputResolverService: AnalysisSeriesInputResolverService): void => {
      serviceUnderTest = analysisSeriesInputResolverService;
    }
  ));

  it('when called resolve() then call correct service and return response', done => {
    const correlationId = 'c5d741a5-3649-4a5e-a542-665b27ef9bc6';
    const positionNumber = '4';
    const expectedBackUrl = 'https://google.com';
    const urlEncodedBackUrl = btoa(encodeURIComponent(expectedBackUrl));
    const mockFetchDocumentResponse = readJsonFile('/response/get_document_by_type_response.json');
    inputService.fetchDocument = jest.fn().mockReturnValue(of(mockFetchDocumentResponse));
    (mockAuthorizationService.hasRole as jest.Mock).mockReturnValue(of(true));

    const mockActivatedRoutePartial: Partial<ActivatedRouteSnapshot> = {
      queryParams: {
        'correlation-id': correlationId,
        back: urlEncodedBackUrl,
        pos: positionNumber
      }
    };
    const mockActivatedRoute: ActivatedRouteSnapshot = mockActivatedRoutePartial as ActivatedRouteSnapshot;

    serviceUnderTest.resolve(mockActivatedRoute).subscribe((response: Map<DocumentType, PreziusDocument>) => {
      expect(inputService.correlationId).toBe(correlationId);
      expect(inputService.positionNumber).toBe(positionNumber);
      expect(inputService.backUrl).toBe('https://google.com');
      expect(inputService.fetchDocument).toHaveBeenCalledWith(DocumentType.ANALYSIS_PROTOCOL);
      expect(response.size).toBe(1);
      expect(response.get(DocumentType.ANALYSIS_PROTOCOL)).toBe(mockFetchDocumentResponse);
      done();
    });
  });
});
