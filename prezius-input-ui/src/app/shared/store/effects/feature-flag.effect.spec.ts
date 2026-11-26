import { TestBed } from '@angular/core/testing';
import { provideMockActions } from '@ngrx/effects/testing';
import { Action } from '@ngrx/store';
import { Observable, throwError } from 'rxjs';
import { TestScheduler } from 'rxjs/internal/testing/TestScheduler';
import { featureFlagsReceived, loadFeatureFlags, loadFeatureFlagsFailed } from '../actions/feature-flag.action';
import { FeatureFlagEffect } from './feature-flag.effect';
import { FeatureFlagsService } from '../../../modules/openapi';

describe('Feature Flag Effects', (): void => {
  let actions$: Observable<Action>;
  let effects: FeatureFlagEffect;
  let featureFlagsService: jest.Mocked<Pick<FeatureFlagsService, 'getFeatures'>>;
  let testScheduler: TestScheduler;

  beforeEach((): void => {
    featureFlagsService = {
      getFeatures: jest.fn()
    };

    TestBed.configureTestingModule({
      providers: [
        FeatureFlagEffect,
        provideMockActions(() => actions$),
        {
          provide: FeatureFlagsService,
          useValue: featureFlagsService
        }
      ]
    });

    effects = TestBed.inject(FeatureFlagEffect);
    testScheduler = new TestScheduler((actual: unknown, expected: unknown): void => {
      expect(actual).toEqual(expected);
    });
  });

  it('should dispatch the success action when request succeeds', (): void => {
    testScheduler.run(({ cold, hot, expectObservable }): void => {
      const expectedFeatureFlags: any = {
        PREZIUS_DFEA_3981_EMK_IMPROVEMENT: true,
        PREZIUS_3_0: true
      };

      actions$ = hot('-a', { a: loadFeatureFlags() });
      featureFlagsService.getFeatures.mockReturnValue(cold('--a|', { a: expectedFeatureFlags }));

      expectObservable(effects.loadFeatureFlags$).toBe('---c', {
        c: featureFlagsReceived({ featureFlags: expectedFeatureFlags })
      });
    });
  });

  it('should dispatch the failed action when request fails', (): void => {
    testScheduler.run(({ hot, expectObservable }): void => {
      const mockError = new Error('request failed');
      actions$ = hot('-a', { a: loadFeatureFlags() });
      featureFlagsService.getFeatures.mockReturnValue(throwError(() => mockError));

      expectObservable(effects.loadFeatureFlags$).toBe('-c', {
        c: loadFeatureFlagsFailed({ error: mockError })
      });
    });
  });
});
