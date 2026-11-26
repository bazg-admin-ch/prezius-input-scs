import { QdAppSetup, QdLogLevel, QdAuthConfigServerSide } from '@quadrel-enterprise-ui/auth';
import { QdAppEnvironment } from '@quadrel-enterprise-ui/framework';

export enum LogLevel {
  None = 0,
  Debug = 1,
  Warn = 2,
  Error = 3
}

export const backendServiceEndpointWithoutTrailingSlash: string = '/prezius-input';

export const appSetup: QdAppSetup = {
  production: true,
  serviceEndpoint: backendServiceEndpointWithoutTrailingSlash + '/'
};

export const authConfig: QdAuthConfigServerSide = {
  systemName: 'prezius',
  configPathSegment: 'api/configuration',
  clientId: 'prezius-input-ui',
  logLevel: QdLogLevel.None,
  renewUserInfoAfterTokenRenew: true,
  silentRenew: true,
  silentRenewUrl: `${window.location.origin}/prezius-input/assets/auth/silent-renew.html`,
  useAutoLogin: true
};

export const appEnvironment: QdAppEnvironment = {
  production: appSetup.production,
  BACKEND_SERVICE_API: appSetup.serviceEndpoint,
  CONFIGURATION_PATH: authConfig.configPathSegment
};

export const serviceBaseURLs = {
  hallmarking: `${window.location.origin}/prezius-hallmarking/`,
  billing: `${window.location.origin}/prezius-billing/`,
  validation: `${window.location.origin}/prezius-validation/`,
  order: `${window.location.origin}/prezius-order/`
};
