import { getTestBed } from '@angular/core/testing';
import { setupZoneTestEnv } from 'jest-preset-angular/setup-env/zone';

try {
  getTestBed().resetTestEnvironment();
} catch {}
setupZoneTestEnv();

import './jest-global-mocks'; // browser mocks globally available for every test
