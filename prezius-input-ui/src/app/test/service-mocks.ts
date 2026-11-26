import {
  QdAppSetup,
  QdAuthConfigServerSide,
  QdAuthorizationService,
  QdConfigService,
  QdLogLevel
} from '@quadrel-enterprise-ui/auth';
import { of } from 'rxjs';
import { QdDialogService } from '@quadrel-enterprise-ui/framework';
import { DialogRef } from '@angular/cdk/dialog';
import { ActivatedRoute, Router } from '@angular/router';
import { InputService } from '../services/input.service';
import { ServiceURLService } from '../modules/openapi';

export const mockAuthorizationService: Partial<QdAuthorizationService> = {
  hasRole: jest.fn(),
  hasRoleForAllPartners: () => of(false)
};

export const mockConfigService: Partial<QdConfigService> = {
  get config$() {
    return of({ pamsEnvironment: 'REF' } as never);
  },
  init: jest.fn().mockReturnValue(of({ pamsEnvironment: 'REF' } as never))
};

export const fakeAppSetup: QdAppSetup = {
  production: false,
  serviceEndpoint: 'http://localhost/test/'
};

export const fakeAuthConfig: QdAuthConfigServerSide = {
  systemName: 'prezius',
  configPathSegment: 'api/configuration',
  clientId: 'prezius-input-ui-test',
  logLevel: QdLogLevel.None,
  useAutoLogin: false
};

export const mockDialogRef: Partial<DialogRef<string>> = {
  closed: of('some-result')
};

export const mockDialogService: Partial<QdDialogService> = {
  open: jest.fn().mockResolvedValue(mockDialogRef)
};

export const mockRouter: Partial<Router> = {
  navigate: jest.fn()
};

export const mockActivatedRoute: Partial<ActivatedRoute> = {
  queryParams: of({ key: 'any' })
};

export const mockInputService: Partial<InputService> = {};

export const mockServiceUrlsService: Partial<ServiceURLService> = {
  getServiceUrls: jest.fn().mockReturnValue(
    of({
      preziusRegisterServiceBaseUrl: 'http://localhost:4290/prezius-register/',
      preziusApplicationServiceBaseUrl: 'http://localhost:4297/prezius-application/',
      preziusMatchmakingServiceBaseUrl: 'http://localhost:4221/prezius-matchmaking/',
      preziusBillingServiceBaseUrl: 'http://localhost:4203/prezius-billing/',
      preziusOrderServiceBaseUrl: 'http://localhost:4200/prezius-order/',
      preziusAnalysisServiceBaseUrl: 'http://localhost:4269/prezius-analysis/',
      preziusReportingServiceBaseUrl: 'http://localhost:4206/prezius-reporting/'
    })
  )
};
