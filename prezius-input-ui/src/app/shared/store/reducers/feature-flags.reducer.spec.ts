import { FeatureFlagsResponse } from '../../../modules/openapi';
import { featureFlagsReceived } from '../actions/feature-flag.action';
import { featureFlagsReducer, initialFeatureFlagsState } from './feature-flags.reducer';

describe('featureFlagsReducer', (): void => {
  it('givenUnknownAction_whenReducing_thenReturnsTheInitialState', (): void => {
    const action = { PREZIUS_3_0: false } as any;

    const state = featureFlagsReducer(initialFeatureFlagsState, action);

    expect(state).toBe(initialFeatureFlagsState);
  });

  it('givenReceivedFeatureFlags_whenReducing_thenMergesTheFlagsIntoState', (): void => {
    const featureFlags: FeatureFlagsResponse = {
      PREZIUS_3_0: true
    };

    const state = featureFlagsReducer(initialFeatureFlagsState, featureFlagsReceived({ featureFlags }));

    expect(state).toStrictEqual(featureFlags);
  });
});
