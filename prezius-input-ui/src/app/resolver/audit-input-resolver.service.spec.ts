import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot } from '@angular/router';
import { AuditInputResolverService } from './audit-input-resolver.service';
import { InputService } from '../services/input.service';

describe('AuditInputResolverService', (): void => {
  const correlationId = 'b2d4b2e8-8f53-4b0f-9b39-3f5bd5f5c7a1';

  let serviceUnderTest: AuditInputResolverService;
  let inputService: Partial<InputService>;

  const route = (queryParams: Record<string, string>): ActivatedRouteSnapshot =>
    ({ queryParams }) as Partial<ActivatedRouteSnapshot> as ActivatedRouteSnapshot;

  beforeEach((): void => {
    inputService = {};
    TestBed.configureTestingModule({
      providers: [AuditInputResolverService, { provide: InputService, useValue: inputService }]
    });
    serviceUnderTest = TestBed.inject(AuditInputResolverService);
  });

  it('should set correlationId and legalBasis', done => {
    serviceUnderTest.resolve(route({ correlationId, legalBasis: 'GWG' })).subscribe(() => {
      expect(inputService.correlationId).toBe(correlationId);
      expect(inputService.legalBasis).toBe('GWG');
      done();
    });
  });

  it('should default legalBasis to null when not provided', done => {
    serviceUnderTest.resolve(route({ correlationId })).subscribe(() => {
      expect(inputService.legalBasis).toBeNull();
      done();
    });
  });
});
