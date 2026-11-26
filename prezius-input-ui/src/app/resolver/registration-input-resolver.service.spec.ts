import { HttpClientTestingModule } from '@angular/common/http/testing';
import { inject, TestBed } from '@angular/core/testing';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { readJsonFile } from '../test/test-utils';
import { mockAuthorizationService, mockInputService } from '../test/service-mocks';
import { RegistrationInputResolverService } from './registration-input-resolver.service';
import { ActivatedRouteSnapshot } from '@angular/router';
import { of } from 'rxjs';
import { InputService } from '../services/input.service';
import { DocumentType } from '../models/enums/DocumentType';
import { PreziusDocument } from '../models/PreziusDocument';

describe('RegistrationInputResolverService', (): void => {
  let serviceUnderTest: RegistrationInputResolverService;
  let inputService: InputService;

  beforeEach((): void => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        RegistrationInputResolverService,
        { provide: QdAuthorizationService, useValue: mockAuthorizationService },
        { provide: InputService, useValue: mockInputService }
      ]
    });
    inputService = TestBed.inject(InputService);
  });

  beforeEach(inject(
    [RegistrationInputResolverService],
    (registrationInputResolverService: RegistrationInputResolverService): void => {
      serviceUnderTest = registrationInputResolverService;
    }
  ));

  it('when called resolve() with a back param, then call correct service and return response', done => {
    const correlationId = 'c5d741a5-3649-4a5e-a542-665b27ef9bc6';
    const expectedBackUrl = 'https://google.com';
    const urlEncodedBackUrl = btoa(encodeURIComponent(expectedBackUrl));
    const mockFetchDocumentResponse = readJsonFile('/response/get_document_by_type_response.json');
    inputService.fetchDocument = jest.fn().mockReturnValue(of(mockFetchDocumentResponse));
    (mockAuthorizationService.hasRole as jest.Mock).mockReturnValue(of(true));

    const mockActivatedRoutePartial: Partial<ActivatedRouteSnapshot> = {
      queryParams: {
        correlationId,
        back: urlEncodedBackUrl
      }
    };
    const mockActivatedRoute: ActivatedRouteSnapshot = mockActivatedRoutePartial as ActivatedRouteSnapshot;

    serviceUnderTest.resolve(mockActivatedRoute).subscribe((response: Map<DocumentType, PreziusDocument>) => {
      expect(inputService.correlationId).toBe(correlationId);
      expect(inputService.backUrl).toBe('https://google.com');
      expect(inputService.fetchDocument).toHaveBeenCalledWith(DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS);
      expect(response.size).toBe(1);
      expect(response.get(DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS)).toBe(mockFetchDocumentResponse);
      done();
    });
  });

  it('when called resolve() without a back param, then backUrl is set to null', done => {
    const correlationId = 'c5d741a5-3649-4a5e-a542-665b27ef9bc6';
    const mockFetchDocumentResponse = readJsonFile('/response/get_document_by_type_response.json');
    inputService.fetchDocument = jest.fn().mockReturnValue(of(mockFetchDocumentResponse));
    (mockAuthorizationService.hasRole as jest.Mock).mockReturnValue(of(true));

    const mockActivatedRoutePartial: Partial<ActivatedRouteSnapshot> = {
      queryParams: {
        correlationId
      }
    };
    const mockActivatedRoute: ActivatedRouteSnapshot = mockActivatedRoutePartial as ActivatedRouteSnapshot;

    serviceUnderTest.resolve(mockActivatedRoute).subscribe(() => {
      expect(inputService.correlationId).toBe(correlationId);
      expect(inputService.backUrl).toBeNull();
      done();
    });
  });
});
