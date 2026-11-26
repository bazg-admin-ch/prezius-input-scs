import { TestBed } from '@angular/core/testing';
import { TranslateNoOpLoader, TranslateLoader, TranslateModule, TranslateService } from '@ngx-translate/core';
import { LanguageService } from './language.service';
import { firstValueFrom } from 'rxjs';

describe('LanguageService', (): void => {
  let service: LanguageService;
  let translateService: TranslateService;

  beforeEach((): void => {
    localStorage.clear();
    TestBed.configureTestingModule({
      imports: [
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: TranslateNoOpLoader }
        })
      ],
      providers: [LanguageService]
    });

    service = TestBed.inject(LanguageService);
    translateService = TestBed.inject(TranslateService);
  });

  afterEach((): void => {
    localStorage.clear();
  });

  it('should create the service', (): void => {
    expect(service).toBeTruthy();
  });

  it('should use default language "de" when no language is stored', async (): Promise<void> => {
    localStorage.removeItem('language');
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      imports: [
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: TranslateNoOpLoader }
        })
      ],
      providers: [LanguageService]
    });
    const freshService = TestBed.inject(LanguageService);

    const language = await firstValueFrom(freshService.language$);
    expect(language).toBe('de');
  });

  it('should use stored language from localStorage', async (): Promise<void> => {
    localStorage.setItem('language', 'fr');
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      imports: [
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: TranslateNoOpLoader }
        })
      ],
      providers: [LanguageService]
    });
    const freshService = TestBed.inject(LanguageService);

    const language = await firstValueFrom(freshService.language$);
    expect(language).toBe('fr');
  });

  it('should expose language$ observable', async (): Promise<void> => {
    const language = await firstValueFrom(service.language$);
    expect(language).toBeDefined();
  });

  it('should call translateService.use when language changes', (): void => {
    jest.spyOn(translateService, 'use');
    service.onLanguageChange({ detail: 'en' });
    expect(translateService.use).toHaveBeenCalledWith('en');
  });

  it('should store language in localStorage when language changes', (): void => {
    service.onLanguageChange({ detail: 'it' });
    expect(localStorage.getItem('language')).toBe('it');
  });

  it('should cleanup on ngOnDestroy', (): void => {
    expect(() => service.ngOnDestroy()).not.toThrow();
  });
});
