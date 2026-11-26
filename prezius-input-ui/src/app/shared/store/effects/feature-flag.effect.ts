import { inject, Injectable } from '@angular/core';
import { Actions, createEffect, ofType } from '@ngrx/effects';
import { of } from 'rxjs';
import { catchError, map, switchMap } from 'rxjs/operators';
import { FeatureFlagsResponse, FeatureFlagsService } from '../../../modules/openapi';
import { featureFlagsReceived, loadFeatureFlags, loadFeatureFlagsFailed } from '../actions/feature-flag.action';

@Injectable()
export class FeatureFlagEffect {
  private readonly actions$ = inject(Actions);
  private readonly featureFlagsService = inject(FeatureFlagsService);

  readonly loadFeatureFlags$ = createEffect(() =>
    this.actions$.pipe(
      ofType(loadFeatureFlags),
      switchMap(() =>
        this.featureFlagsService.getFeatures().pipe(
          map((featureFlags: FeatureFlagsResponse) => featureFlagsReceived({ featureFlags })),
          catchError((error: unknown) => {
            console.error('Could not fetch featureFlags', error);
            return of(loadFeatureFlagsFailed({ error }));
          })
        )
      )
    )
  );
}
