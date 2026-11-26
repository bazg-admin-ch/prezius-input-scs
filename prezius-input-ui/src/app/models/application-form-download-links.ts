import { RegistrationDetailType } from './enums/RegistrationDetailType';

export const DEFAULT_APPLICATION_FORM_DOWNLOAD_LANGUAGE = 'de';

export const APPLICATION_FORM_DOWNLOAD_LINKS: Readonly<
  Partial<Record<RegistrationDetailType, Readonly<Record<string, string>>>>
> = {
  [RegistrationDetailType.PURCHASE_LICENCE]: {
    de: 'https://www.bazg.admin.ch/dam/de/sd-web/wdt12sNoy5P8/01_Gesuch_Ankaufsbewilligung.docx',
    fr: 'https://www.bazg.admin.ch/dam/fr/sd-web/UNbrJJVJbOhD/01_Requ%C3%AAte_Patente_acheteur.docx',
    it: 'https://www.bazg.admin.ch/dam/it/sd-web/aDCJvq-EyAdD/01_Richiesta_Patente_acquirente.docx'
  },
  [RegistrationDetailType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING]: {
    de: 'https://www.bazg.admin.ch/dam/de/sd-web/o2WEqW7VzUq1/01_Gesuch_Handel_BEM.docx',
    fr: 'https://www.bazg.admin.ch/dam/fr/sd-web/LpqPoy2IfMVl/01_Requ%C3%AAte_n%C3%A9goce_MPB.docx',
    it: 'https://www.bazg.admin.ch/dam/it/sd-web/YaD583HcAJuz/01_Richiesta_Negoziazione_MPB.docx'
  },
  [RegistrationDetailType.MELTERS_LICENCE]: {
    de: 'https://www.bazg.admin.ch/dam/de/sd-web/gWhlcVHmXIqp/gesuch_schmelzbewilligung.docx',
    fr: 'https://www.bazg.admin.ch/dam/fr/sd-web/ALfp24QvycfR/demande_patente_de_fondeur.docx',
    it: 'https://www.bazg.admin.ch/dam/it/sd-web/aauBFY7VEynl/domanda_patente_di_fonditore.docx'
  },
  [RegistrationDetailType.ASSAYER_LICENCE]: {
    de: 'https://www.bazg.admin.ch/dam/de/sd-web/6Da2MtYL6Tqp/gesuch_handelsprueferbewilligung.docx',
    fr: 'https://www.bazg.admin.ch/dam/fr/sd-web/7sVTY0CYz37s/demande_essayeur_commerce.docx',
    it: 'https://www.bazg.admin.ch/dam/it/sd-web/OU92XjQNYQdT/domanda_saggiatore_commercio.docx'
  }
};

export function resolveApplicationFormDownloadLink(registrationDetailType: string, language: string): string | null {
  const linksByLanguage = APPLICATION_FORM_DOWNLOAD_LINKS[registrationDetailType as RegistrationDetailType];
  if (!linksByLanguage) {
    return null;
  }
  return linksByLanguage[language] ?? linksByLanguage[DEFAULT_APPLICATION_FORM_DOWNLOAD_LANGUAGE];
}
