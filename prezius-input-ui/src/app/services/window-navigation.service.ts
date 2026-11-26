import { Injectable } from '@angular/core';

/**
 * Thin wrapper around `window.location.href` navigation so that callers can be unit tested
 * without mutating the non-configurable `window.location` object directly.
 */
@Injectable({
  providedIn: 'root'
})
export class WindowNavigationService {
  navigateTo(url: string): void {
    window.location.href = url;
  }
}
