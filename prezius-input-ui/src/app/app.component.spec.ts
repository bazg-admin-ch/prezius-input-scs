import { HttpClientTestingModule } from '@angular/common/http/testing';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { QdAuthenticationService, QdClaims, QdConfigService } from '@quadrel-enterprise-ui/auth';
import { QdDialogAuthSessionEndService, QdShellConfig } from '@quadrel-enterprise-ui/framework';
import { StoreModule } from '@ngrx/store';
import { MockStore, provideMockStore } from '@ngrx/store/testing';
import { firstValueFrom, of, skip, Subject, take } from 'rxjs';
import { AppComponent } from './app.component';
import { FeatureFlagsResponse } from './modules/openapi';
import { AppState } from './shared/store/reducers/app.reducer';
import { featureFlagsSelector } from './shared/store/selectors/feature-flags.selector';
import { ServiceUrlsService } from './services/service-urls.service';
import { WindowNavigationService } from './services/window-navigation.service';
import { mockServiceUrlsService } from './test/service-mocks';

const fakeAuthSupportService: Partial<QdDialogAuthSessionEndService> = {
  getLogoutHandler: () => () => of(undefined)
};

const fakeConfigService: Partial<QdConfigService> = {
  get config$() {
    return of({ pamsEnvironment: 'REF' } as never);
  }
};

describe('AppComponent', (): void => {
  let component: AppComponent;
  let fixture: ComponentFixture<AppComponent>;
  let authenticationService: jest.Mocked<QdAuthenticationService>;
  let store: MockStore<AppState>;
  let windowNavigationService: Partial<WindowNavigationService>;

  const setFeatureFlags = (featureFlags: FeatureFlagsResponse): void => {
    store.overrideSelector(featureFlagsSelector, featureFlags);
    store.refreshState();
  };

  const buildShellConfig = async (
    claims: QdClaims,
    featureFlags: FeatureFlagsResponse = { PREZIUS_3_0: true }
  ): Promise<QdShellConfig> => {
    const claims$ = new Subject<QdClaims | null>();
    setFeatureFlags(featureFlags);
    authenticationService.getClaims.mockReturnValue(claims$.asObservable());
    component.ngOnInit();
    store.refreshState();

    const shellConfigPromise = firstValueFrom(component.shellConfig$.pipe(skip(1), take(1)));
    claims$.next(claims);
    claims$.complete();

    return shellConfigPromise;
  };

  beforeEach(async (): Promise<void> => {
    const authenticationServiceMock: Partial<QdAuthenticationService> = {
      registerBeforeSessionLogoutHandler: jest.fn(),
      getClaims: jest.fn().mockReturnValue(of({ userroles: [], bproles: {} } as unknown as QdClaims))
    };
    windowNavigationService = { navigateTo: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [AppComponent, HttpClientTestingModule, StoreModule.forRoot({})],
      providers: [
        { provide: QdAuthenticationService, useValue: authenticationServiceMock },
        { provide: QdDialogAuthSessionEndService, useValue: fakeAuthSupportService },
        { provide: QdConfigService, useValue: fakeConfigService },
        { provide: ServiceUrlsService, useValue: mockServiceUrlsService },
        { provide: WindowNavigationService, useValue: windowNavigationService },
        provideMockStore({ initialState: { featureFlags: {} as FeatureFlagsResponse } })
      ],
      schemas: [NO_ERRORS_SCHEMA]
    }).compileComponents();

    authenticationService = TestBed.inject(QdAuthenticationService) as jest.Mocked<QdAuthenticationService>;
    store = TestBed.inject(MockStore);
    fixture = TestBed.createComponent(AppComponent);
    component = fixture.componentInstance;
  });

  afterEach((): void => {
    store.resetSelectors();
  });

  it('givenNoRoles_whenShellConfigIsBuilt_thenShowsOnlyPreziusInfo', async (): Promise<void> => {
    const config = await buildShellConfig({ userroles: [], bproles: {} } as unknown as QdClaims);

    expect(config.navigation).toHaveLength(1);
    expect(config.navigation[0].i18n).toBe('i18n.navigation.preziusInfo');
    expect(config.navigation[0].icon).toBe('circleInfo');
  });

  it('givenReportingRoleForEmk_whenShellConfigIsBuilt_thenShowsReportingNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: ['prezius_@reporting_#read'],
      bproles: {}
    } as unknown as QdClaims);

    const reportingItem = config.navigation.find(navigationItem => navigationItem.i18n === 'i18n.navigation.reporting');
    expect(reportingItem).toBeTruthy();
    expect(reportingItem?.icon).toBe('analytics');
  });

  it('givenOrderRoleForGp_whenShellConfigIsBuilt_thenShowsOrderNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: [],
      bproles: { bp1: ['prezius_@order_#read'] }
    } as unknown as QdClaims);

    const orderItem = config.navigation.find(navigationItem => navigationItem.i18n === 'i18n.navigation.orders');
    expect(orderItem).toBeTruthy();
    expect(orderItem?.icon).toBe('cube');
  });

  it('givenOrderRoleForEmk_whenShellConfigIsBuilt_thenShowsOrderNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({ userroles: ['prezius_@order_#read'], bproles: {} } as unknown as QdClaims);

    const orderItem = config.navigation.find(navigationItem => navigationItem.i18n === 'i18n.navigation.orders');
    expect(orderItem).toBeTruthy();
    expect(orderItem?.icon).toBe('cube');
  });

  it('givenMarkLicenceReadRoleForEmk_whenShellConfigIsBuilt_thenShowsApplicationNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: ['prezius_@marklicence-application_#read'],
      bproles: {}
    } as unknown as QdClaims);

    const applicationItem = config.navigation.find(
      navigationItem => navigationItem.i18n === 'i18n.navigation.application'
    );
    expect(applicationItem).toBeTruthy();
    expect(applicationItem?.icon).toBe('licenseDraft');
  });

  it('givenAgreementApplicationReadRoleForEmk_whenShellConfigIsBuilt_thenShowsApplicationNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: ['prezius_@agreement-application_#read'],
      bproles: {}
    } as unknown as QdClaims);

    expect(
      config.navigation.some(navigationItem => navigationItem.i18n === 'i18n.navigation.application')
    ).toBeTruthy();
  });

  it('givenApplicationReadRoleForGp_whenShellConfigIsBuilt_thenShowsApplicationNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: [],
      bproles: { bp1: ['prezius_@application_#read'] }
    } as unknown as QdClaims);

    const applicationItem = config.navigation.find(
      navigationItem => navigationItem.i18n === 'i18n.navigation.application'
    );
    expect(applicationItem).toBeTruthy();
    expect(applicationItem?.icon).toBe('licenseDraft');
  });

  it('givenBillingReadRoleForGp_whenShellConfigIsBuilt_thenShowsBillingNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: [],
      bproles: { bp1: ['prezius_@billing_#read'] }
    } as unknown as QdClaims);

    const invoicesItem = config.navigation.find(navigationItem => navigationItem.i18n === 'i18n.navigation.invoices');
    expect(invoicesItem).toBeTruthy();
    expect(invoicesItem?.icon).toBe('fileText');
  });

  it('givenBillingReadRoleForEmk_whenShellConfigIsBuilt_thenShowsBillingNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: ['prezius_@billing_#read'],
      bproles: {}
    } as unknown as QdClaims);

    const invoicesItem = config.navigation.find(navigationItem => navigationItem.i18n === 'i18n.navigation.invoices');
    expect(invoicesItem).toBeTruthy();
    expect(invoicesItem?.icon).toBe('fileText');
  });

  it('givenBpMatchingReadRoleForEmk_whenShellConfigIsBuilt_thenShowsMatchmakingNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: ['prezius_@bpmatching_#read'],
      bproles: {}
    } as unknown as QdClaims);

    const matchmakingItem = config.navigation.find(
      navigationItem => navigationItem.i18n === 'i18n.navigation.matchmaking'
    );
    expect(matchmakingItem).toBeTruthy();
    expect(matchmakingItem?.icon).toBe('circleArrow');
  });

  it('givenBpMatchingReadRoleOnlyForGp_whenShellConfigIsBuilt_thenDoesNotShowMatchmakingNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: [],
      bproles: { bp1: ['prezius_@bpmatching_#read'] }
    } as unknown as QdClaims);

    expect(config.navigation.some(navigationItem => navigationItem.i18n === 'i18n.navigation.matchmaking')).toBeFalsy();
  });

  it('givenAnalysisReadRoleForEmk_whenShellConfigIsBuilt_thenShowsAnalysisNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: ['prezius_@analysis_#read'],
      bproles: {}
    } as unknown as QdClaims);

    const protocolsItem = config.navigation.find(navigationItem => navigationItem.i18n === 'i18n.navigation.protocols');
    expect(protocolsItem).toBeTruthy();
    expect(protocolsItem?.icon).toBe('task');
  });

  it('givenAuditCaseRole_whenShellConfigIsBuilt_thenShowsAuditNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: ['prezius_@auditcase_#read'],
      bproles: {}
    } as unknown as QdClaims);

    const auditItem = config.navigation.find(navigationItem => navigationItem.i18n === 'i18n.navigation.audit');
    expect(auditItem).toBeTruthy();
    expect(auditItem?.icon).toBe('eye');
  });

  it('givenReportingAndAnalysisRolesOnlyForGp_whenShellConfigIsBuilt_thenDoesNotShowReportingOrAnalysisNavigation', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: [],
      bproles: { bp1: ['prezius_@reporting_#read', 'prezius_@analysis_#read'] }
    } as unknown as QdClaims);

    expect(config.navigation.some(navigationItem => navigationItem.i18n === 'i18n.navigation.reporting')).toBeFalsy();
    expect(config.navigation.some(navigationItem => navigationItem.i18n === 'i18n.navigation.protocols')).toBeFalsy();
  });

  it('givenAuditCaseRole_whenPrezius30FeatureFlagIsDisabled_thenDoesNotShowAuditNavigation', async (): Promise<void> => {
    const config = await buildShellConfig(
      { userroles: ['prezius_@auditcase_#read'], bproles: {} } as unknown as QdClaims,
      { PREZIUS_3_0: false }
    );

    expect(config.navigation.some(navigationItem => navigationItem.i18n === 'i18n.navigation.audit')).toBeFalsy();
  });

  it('givenAllEmkRoles_whenShellConfigIsBuilt_thenShowsAllNavigationEntriesAndHandlersUseServiceUrls', async (): Promise<void> => {
    const config = await buildShellConfig({
      userroles: [
        'prezius_@marklicence-application_#read',
        'prezius_@bpmatching_#read',
        'prezius_@billing_#read',
        'prezius_@reporting_#read',
        'prezius_@order_#read',
        'prezius_@analysis_#read'
      ],
      bproles: {}
    } as unknown as QdClaims);

    expect(config.navigation).toHaveLength(7);

    const capturedHrefs: string[] = [];
    (windowNavigationService.navigateTo as jest.Mock).mockImplementation((url: string): void => {
      capturedHrefs.push(url);
    });

    const expectedNavigation = [
      { i18n: 'i18n.navigation.preziusInfo', icon: 'circleInfo', url: 'http://localhost:4290/prezius-register/' },
      { i18n: 'i18n.navigation.application', icon: 'licenseDraft', url: 'http://localhost:4297/prezius-application/' },
      { i18n: 'i18n.navigation.matchmaking', icon: 'circleArrow', url: 'http://localhost:4221/prezius-matchmaking/' },
      { i18n: 'i18n.navigation.invoices', icon: 'fileText', url: 'http://localhost:4203/prezius-billing/' },
      { i18n: 'i18n.navigation.reporting', icon: 'analytics', url: 'http://localhost:4206/prezius-reporting/' },
      { i18n: 'i18n.navigation.orders', icon: 'cube', url: 'http://localhost:4200/prezius-order/' },
      { i18n: 'i18n.navigation.protocols', icon: 'task', url: 'http://localhost:4269/prezius-analysis/' }
    ];

    expectedNavigation.forEach((expectedEntry, index): void => {
      const actualEntry = config.navigation[index];
      expect(actualEntry.i18n).toBe(expectedEntry.i18n);
      expect(actualEntry.icon).toBe(expectedEntry.icon);
      actualEntry.handler();
      expect(capturedHrefs[index]).toBe(expectedEntry.url);
    });
  });

  it('givenNavigationHandlerRuns_whenServiceUrlHandlerExecutes_thenLoadsServiceUrls', async (): Promise<void> => {
    const getServiceUrlsSpy = jest.spyOn(mockServiceUrlsService, 'getServiceUrls');
    const config = await buildShellConfig({ userroles: [], bproles: {} } as unknown as QdClaims);

    config.navigation[0].handler();

    expect(getServiceUrlsSpy).toHaveBeenCalled();
  });

  it('givenOrderRole_whenDfea3875FeatureFlagIsDisabled_thenShowsNoNavigationEntries', async (): Promise<void> => {
    const config = await buildShellConfig({ userroles: ['prezius_@order_#read'], bproles: {} } as unknown as QdClaims, {
      PREZIUS_3_0: false
    });

    expect(config.navigation).toHaveLength(0);
  });
});
