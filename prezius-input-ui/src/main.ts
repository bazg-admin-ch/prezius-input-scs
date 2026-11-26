import { enableProdMode, importProvidersFrom, inject } from '@angular/core';
import {
  appSetup,
  appEnvironment,
  backendServiceEndpointWithoutTrailingSlash,
  authConfig
} from './environments/environment';
import { QD_CURRENT_ENVIRONMENT, QdLanguageModule, QdWeblateTranslationResource } from '@quadrel-enterprise-ui/language';
import { APP_ENVIRONMENT, QdFrameworkModule } from '@quadrel-enterprise-ui/framework';
import { BASE_PATH } from './app/modules/openapi';
import { provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';
import { BrowserModule, bootstrapApplication } from '@angular/platform-browser';
import { AppRoutingModule } from './app/app-routing.module';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { ReactiveFormsModule } from '@angular/forms';
import { StoreModule } from '@ngrx/store';
import { featureFlagsReducer } from './app/shared/store/reducers/feature-flags.reducer';
import { EffectsModule } from '@ngrx/effects';
import { FeatureFlagEffect } from './app/shared/store/effects/feature-flag.effect';
import { StoreDevtoolsModule } from '@ngrx/store-devtools';
import { QdAuthModule, QdConfigService } from '@quadrel-enterprise-ui/auth';
import { AppComponent } from './app/app.component';

const appTranslationResource: QdWeblateTranslationResource = {
  project: 'quadrel',
  component: 'sandbox'
};

if (appSetup.production) {
  enableProdMode();
}

bootstrapApplication(AppComponent, {
  providers: [
    importProvidersFrom(
      BrowserModule,
      AppRoutingModule,
      ReactiveFormsModule,
      StoreModule.forRoot({ featureFlags: featureFlagsReducer }),
      EffectsModule.forRoot([FeatureFlagEffect]),
      StoreDevtoolsModule.instrument({
        name: 'QdAuthSandbox',
        logOnly: appSetup.production,
        connectInZone: true
      }),
      QdFrameworkModule.forRoot(appEnvironment),
      QdAuthModule.forRoot(appSetup, authConfig),
      QdLanguageModule.forRoot({ dynamic: [appTranslationResource] })
    ),
    {
      provide: QD_CURRENT_ENVIRONMENT,
      useFactory: () => inject(QdConfigService).configSnapshot?.pamsEnvironment
    },
    {
      provide: APP_ENVIRONMENT,
      useValue: appEnvironment
    },
    {
      provide: BASE_PATH,
      useValue: backendServiceEndpointWithoutTrailingSlash
    },
    provideHttpClient(withInterceptorsFromDi()),
    provideNoopAnimations()
  ]
}).catch(err => console.error(err));
