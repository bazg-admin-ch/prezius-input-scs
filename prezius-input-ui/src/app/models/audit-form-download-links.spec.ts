import { AUDIT_FORM_DOWNLOAD_LINKS, resolveAuditFormDownloadLink } from './audit-form-download-links';
import { LegalBasis } from './enums/LegalBasis';

describe('resolveAuditFormDownloadLink', (): void => {
  it('should return the link for the given legal basis and language', (): void => {
    expect(resolveAuditFormDownloadLink(LegalBasis.EMKG, 'it')).toBe(AUDIT_FORM_DOWNLOAD_LINKS[LegalBasis.EMKG]['it']);
  });

  it('should fall back to the German link for an unsupported language', (): void => {
    expect(resolveAuditFormDownloadLink(LegalBasis.GWG, 'rm')).toBe(AUDIT_FORM_DOWNLOAD_LINKS[LegalBasis.GWG]['de']);
  });

  it('should return null for an unknown legal basis', (): void => {
    expect(resolveAuditFormDownloadLink('UNKNOWN', 'de')).toBeNull();
  });
});
