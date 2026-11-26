import { inject, Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivate, RouterStateSnapshot } from '@angular/router';
import { InputService } from './services/input.service';
import { WindowNavigationService } from './services/window-navigation.service';
import { serviceBaseURLs } from '../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class BackRedirectGuard implements CanActivate {
  private readonly inputService = inject(InputService);
  private readonly windowNavigationService = inject(WindowNavigationService);

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean {
    if (this.inputService.backUrl) {
      this.windowNavigationService.navigateTo(this.inputService.backUrl);
    } else {
      this.windowNavigationService.navigateTo(`${serviceBaseURLs.order}orders`);
    }
    return true;
  }
}
