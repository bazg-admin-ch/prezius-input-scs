import { HttpClientTestingModule } from '@angular/common/http/testing';
import { inject, TestBed } from '@angular/core/testing';
import { mockInputService } from '../test/service-mocks';
import { ActivatedRouteSnapshot } from '@angular/router';
import { of } from 'rxjs';
import { InputService } from '../services/input.service';
import { DocumentType } from '../models/enums/DocumentType';
import { PreziusDocument } from '../models/PreziusDocument';
import { InvoiceInputResolverService } from './invoice-input-resolver.service';

describe('InvoiceInputResolverService', (): void => {
  let serviceUnderTest: InvoiceInputResolverService;
  let inputService: InputService;

  const correlationId = 'c5d741a5-3649-4a5e-a542-665b27ef9bc6';
  const expectedBackUrl = 'https://google.com';
  const urlEncodedBackUrl = btoa(encodeURIComponent(expectedBackUrl));
  const mockActivatedRoute: ActivatedRouteSnapshot = {
    queryParams: { 'correlation-id': correlationId, back: urlEncodedBackUrl }
  } as unknown as ActivatedRouteSnapshot;

  beforeEach((): void => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [InvoiceInputResolverService, { provide: InputService, useValue: mockInputService }]
    });
    inputService = TestBed.inject(InputService);
  });

  beforeEach(inject([InvoiceInputResolverService], (invoiceInputResolverService: InvoiceInputResolverService): void => {
    serviceUnderTest = invoiceInputResolverService;
  }));

  it('should call fetchAllDocuments and return document map', done => {
    const mockDocumentsMap = new Map<DocumentType, PreziusDocument>([
      [DocumentType.INVOICE, { documentId: 'invoice-doc-id', files: [], documentType: DocumentType.INVOICE }],
      [
        DocumentType.ADDITIONAL_INVOICE_DOCUMENTS,
        { documentId: 'additional-doc-id', files: [], documentType: DocumentType.ADDITIONAL_INVOICE_DOCUMENTS }
      ]
    ]);
    inputService.fetchAllDocuments = jest.fn().mockReturnValue(of(mockDocumentsMap));

    serviceUnderTest.resolve(mockActivatedRoute).subscribe((response: Map<DocumentType, PreziusDocument>) => {
      expect(inputService.correlationId).toBe(correlationId);
      expect(inputService.backUrl).toBe(expectedBackUrl);
      expect(inputService.fetchAllDocuments).toHaveBeenCalledTimes(1);
      expect(response).toBe(mockDocumentsMap);
      done();
    });
  });
});
