import { LegalBasis } from './enums/LegalBasis';

export const DEFAULT_AUDIT_FORM_DOWNLOAD_LANGUAGE = 'de';

export const AUDIT_FORM_DOWNLOAD_LINKS: Readonly<Record<LegalBasis, Readonly<Record<string, string>>>> = {
  [LegalBasis.EMKG]: {
    de: 'https://www.bazg.admin.ch/dam/de/sd-web/wg3e7rh3q0EW/inspektion_schmelzer_handelspruefer.docx',
    fr: 'https://www.bazg.admin.ch/dam/fr/sd-web/wg3e7rh3q0EW/inspection_fondeur_essayeur.docx',
    it: 'https://www.bazg.admin.ch/dam/it/sd-web/wg3e7rh3q0EW/audit_commercio_metalli_bancari.docx',
    en: 'https://www.bazg.admin.ch/dam/de/sd-web/nYf6c-E-JcFG/inspection_melter_assayer.docx'
  },
  [LegalBasis.GWG]: {
    de: 'https://www.bazg.admin.ch/dam/de/sd-web/BQjhmBTp6GyD/audit_handel_bankedelmetalle.docx',
    fr: 'https://www.bazg.admin.ch/dam/fr/sd-web/BQjhmBTp6GyD/audit_negoce_metaux_bancaires.docx',
    it: 'https://www.bazg.admin.ch/dam/it/sd-web/BQjhmBTp6GyD/audit_commercio_metalli_bancari.docx',
    en: 'https://www.bazg.admin.ch/dam/de/sd-web/E2R85mdadarV/audit_trade_banking_metals.docx'
  }
};

export function resolveAuditFormDownloadLink(legalBasis: string, language: string): string | null {
  const linksByLanguage = AUDIT_FORM_DOWNLOAD_LINKS[legalBasis as LegalBasis];
  if (!linksByLanguage) {
    return null;
  }
  return linksByLanguage[language] ?? linksByLanguage[DEFAULT_AUDIT_FORM_DOWNLOAD_LANGUAGE];
}
