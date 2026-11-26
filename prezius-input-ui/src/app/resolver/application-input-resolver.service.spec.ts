import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot } from '@angular/router';
import { InputService } from '../services/input.service';
import { ApplicationInputResolverService } from './application-input-resolver.service';
import { RegistrationDetailType } from '../models/enums/RegistrationDetailType';

describe('ApplicationInputResolverService', () => {
  let service: ApplicationInputResolverService;
  let inputService: InputService;

  beforeEach(() => {
    const inputServiceMock = {
      correlationId: null,
      backUrl: null
    };

    TestBed.configureTestingModule({
      providers: [ApplicationInputResolverService, { provide: InputService, useValue: inputServiceMock }]
    });

    service = TestBed.inject(ApplicationInputResolverService);
    inputService = TestBed.inject(InputService);
  });

  it('should set correlationId and backUrl from route query params', () => {
    const mockRoutePartial: Partial<ActivatedRouteSnapshot> = {
      queryParams: {
        correlationId: 'test-correlation-id',
        back: btoa(encodeURIComponent('http://example.com/back'))
      }
    };
    const route = mockRoutePartial as ActivatedRouteSnapshot;

    service.resolve(route).subscribe();

    expect(inputService.correlationId).toBe('test-correlation-id');
    expect(inputService.backUrl).toBe('http://example.com/back');
  });

  it('should propagate the collective registration type and businessId from the Application document link', (): void => {
    const backUrl: string = 'http://localhost:4297/prezius-application/views/application/collective-correlation-id';
    const route: ActivatedRouteSnapshot = new ActivatedRouteSnapshot();
    route.queryParams = {
      correlationId: 'collective-correlation-id',
      registrationDetailType: RegistrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK,
      applicationBusinessId: 'collective-business-id',
      back: btoa(backUrl)
    };

    service.resolve(route).subscribe();

    expect(inputService.correlationId).toBe('collective-correlation-id');
    expect(inputService.registrationDetailType).toBe(RegistrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK);
    expect(inputService.businessId).toBe('collective-business-id');
    expect(inputService.backUrl).toBe(backUrl);
  });

  it('should decode base64 encoded backUrl', () => {
    const originalUrl = 'http://example.com/back?param=value&other=123';
    const mockRoutePartial: Partial<ActivatedRouteSnapshot> = {
      queryParams: {
        correlationId: 'test-id',
        back: btoa(encodeURIComponent(originalUrl))
      }
    };
    const route = mockRoutePartial as ActivatedRouteSnapshot;

    service.resolve(route).subscribe();

    expect(inputService.backUrl).toBe(originalUrl);
  });

  it('should set businessId when present in route query params', () => {
    const mockRoutePartial: Partial<ActivatedRouteSnapshot> = {
      queryParams: {
        correlationId: 'test-id',
        back: btoa(encodeURIComponent('http://example.com/back')),
        applicationBusinessId: 'business-id-123'
      }
    };
    const route = mockRoutePartial as ActivatedRouteSnapshot;

    service.resolve(route).subscribe();

    expect(inputService.businessId).toBe('business-id-123');
  });

  it('should default businessId to null when absent from route query params', () => {
    const mockRoutePartial: Partial<ActivatedRouteSnapshot> = {
      queryParams: {
        correlationId: 'test-id',
        back: btoa(encodeURIComponent('http://example.com/back'))
      }
    };
    const route = mockRoutePartial as ActivatedRouteSnapshot;

    service.resolve(route).subscribe();

    expect(inputService.businessId).toBeNull();
  });
});
