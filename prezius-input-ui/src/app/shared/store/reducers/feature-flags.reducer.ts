import { createReducer, on } from '@ngrx/store';
import { FeatureFlagsResponse } from '../../../modules/openapi';
import { featureFlagsReceived, loadFeatureFlagsFailed } from '../actions/feature-flag.action';

export const initialFeatureFlagsState: FeatureFlagsResponse = {
  PREZIUS_3_0: false
} as FeatureFlagsResponse;

export const featureFlagsReducer = createReducer(
  initialFeatureFlagsState,
  on(featureFlagsReceived, (state: FeatureFlagsResponse, { featureFlags }: { featureFlags: FeatureFlagsResponse }) => ({
    ...state,
    ...featureFlags
  })),
  on(loadFeatureFlagsFailed, (state: FeatureFlagsResponse) => ({
    ...state
  }))
);
