import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { BackRedirectGuard } from './back-redirect-guard';
import { InputService } from './services/input.service';
import { WindowNavigationService } from './services/window-navigation.service';

describe('BackRedirectGuard', (): void => {
  let guard: BackRedirectGuard;
  let inputService: Partial<InputService>;
  let windowNavigationService: Partial<WindowNavigationService>;

  const mockActivatedRouteSnapshot = {} as ActivatedRouteSnapshot;
  const mockRouterStateSnapshot = {} as RouterStateSnapshot;

  beforeEach((): void => {
    inputService = { backUrl: null };
    windowNavigationService = { navigateTo: jest.fn() };

    TestBed.configureTestingModule({
      providers: [
        BackRedirectGuard,
        { provide: InputService, useValue: inputService },
        { provide: WindowNavigationService, useValue: windowNavigationService }
      ]
    });

    guard = TestBed.inject(BackRedirectGuard);
  });

  it('should redirect to backUrl when backUrl is set', (): void => {
    const backUrl = 'https://example.com/back';
    inputService.backUrl = backUrl;

    const result = guard.canActivate(mockActivatedRouteSnapshot, mockRouterStateSnapshot);

    expect(windowNavigationService.navigateTo).toHaveBeenCalledWith(backUrl);
    expect(result).toBe(true);
  });

  it('should redirect to default orders URL when backUrl is not set', (): void => {
    inputService.backUrl = null;

    const result = guard.canActivate(mockActivatedRouteSnapshot, mockRouterStateSnapshot);

    expect(windowNavigationService.navigateTo).toHaveBeenCalledWith(expect.stringContaining('orders'));
    expect(result).toBe(true);
  });

  it('should always return true', (): void => {
    inputService.backUrl = 'https://example.com';

    const result = guard.canActivate(mockActivatedRouteSnapshot, mockRouterStateSnapshot);

    expect(result).toBe(true);
  });
});
