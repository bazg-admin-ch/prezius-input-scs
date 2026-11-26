import { createAction, props } from '@ngrx/store';
import { FeatureFlagsResponse } from '../../../modules/openapi';

export const loadFeatureFlags = createAction('[FeatureFlags] Load FeatureFlags');

export const featureFlagsReceived = createAction(
  '[FeatureFlags] FeatureFlags received',
  props<{ featureFlags: FeatureFlagsResponse }>()
);

export const loadFeatureFlagsFailed = createAction(
  '[FeatureFlags] Loading of feature flags failed',
  props<{ error: unknown }>()
);
