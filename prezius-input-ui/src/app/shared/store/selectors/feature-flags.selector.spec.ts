import { FeatureFlagsResponse } from '../../../modules/openapi';
import { FF_PREZIUS_3_0, featureFlagsSelector } from './feature-flags.selector';

describe('featureFlagsSelector', (): void => {
  it('givenFeatureFlagsState_whenSelectingAllFeatureFlags_thenReturnsTheState', (): void => {
    const featureFlags: FeatureFlagsResponse = {
      PREZIUS_3_0: true
    };

    expect(featureFlagsSelector.projector(featureFlags)).toStrictEqual(featureFlags);
  });

  it('givenFeatureFlagsState_whenSelectingMarkManagementFlag_thenReturnsTheFlagValue', (): void => {
    const featureFlags: FeatureFlagsResponse = {
      PREZIUS_3_0: true
    };

    expect(FF_PREZIUS_3_0.projector(featureFlags)).toBe(true);
  });
});
