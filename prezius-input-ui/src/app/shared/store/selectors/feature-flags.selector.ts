import { createSelector, DefaultProjectorFn, MemoizedSelector } from '@ngrx/store';
import { FeatureFlagsResponse } from '../../../modules/openapi';
import { AppState } from '../reducers/app.reducer';

export const featureFlags = (state: AppState): FeatureFlagsResponse => state.featureFlags;

export const featureFlagsSelector: MemoizedSelector<
  AppState,
  FeatureFlagsResponse,
  DefaultProjectorFn<FeatureFlagsResponse>
> = createSelector(featureFlags, (featureFlagsState: FeatureFlagsResponse) => featureFlagsState);

export const FF_PREZIUS_3_0 = createSelector(
  featureFlags,
  (featureFlagsState: FeatureFlagsResponse) => featureFlagsState['PREZIUS_3_0']
);
