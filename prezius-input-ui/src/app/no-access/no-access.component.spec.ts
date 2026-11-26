import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA } from '@angular/core';
import { StoreModule } from '@ngrx/store';
import { TranslateNoOpLoader, TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { NoAccessComponent } from './no-access.component';

describe('NoAccessComponent', (): void => {
  let component: NoAccessComponent;
  let fixture: ComponentFixture<NoAccessComponent>;

  beforeEach(async (): Promise<void> => {
    await TestBed.configureTestingModule({
      imports: [
        NoAccessComponent,
        StoreModule.forRoot({}),
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: TranslateNoOpLoader }
        })
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    }).compileComponents();

    fixture = TestBed.createComponent(NoAccessComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create the component', (): void => {
    expect(component).toBeTruthy();
  });

  it('should have correct pageConfig title', (): void => {
    expect(component.pageConfig.title.i18n).toBe('i18n.forbidden.noAccess');
  });

  it('should have pageType set to custom', (): void => {
    expect(component.pageConfig.pageType).toBe('custom');
  });
});
