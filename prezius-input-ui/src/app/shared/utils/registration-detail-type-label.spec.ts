import { RegistrationDetailType } from '../../models/enums/RegistrationDetailType';
import { resolveRegistrationDetailTypeMarkImageLabelKey } from './registration-detail-type-label';

describe('registration-detail-type-label', (): void => {
  describe('resolveRegistrationDetailTypeMarkImageLabelKey()', (): void => {
    it.each([
      [RegistrationDetailType.RESPONSIBILITY_MARK, 'i18n.prezius.input.registrationDetailType.RESPONSIBILITY_MARK'],
      [
        RegistrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK,
        'i18n.prezius.input.registrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK'
      ],
      [
        RegistrationDetailType.INDIVIDUAL_MELTERS_LICENCE,
        'i18n.prezius.input.registrationDetailType.INDIVIDUAL_MELTERS_MARK'
      ],
      [
        RegistrationDetailType.INDIVIDUAL_MELTERS_MARK,
        'i18n.prezius.input.registrationDetailType.INDIVIDUAL_MELTERS_MARK'
      ],
      [RegistrationDetailType.MELTERS_LICENCE, 'i18n.prezius.input.registrationDetailType.MELTERS_MARK'],
      [RegistrationDetailType.MELTERS_MARK, 'i18n.prezius.input.registrationDetailType.MELTERS_MARK'],
      [RegistrationDetailType.ASSAYER_LICENCE, 'i18n.prezius.input.registrationDetailType.ASSAYERS_MARK'],
      [RegistrationDetailType.ASSAYERS_MARK, 'i18n.prezius.input.registrationDetailType.ASSAYERS_MARK']
    ])(
      'when registrationDetailType is %s, then it resolves to %s',
      (registrationDetailType: string, expectedKey: string): void => {
        expect(resolveRegistrationDetailTypeMarkImageLabelKey(registrationDetailType)).toBe(expectedKey);
      }
    );

    it('when registrationDetailType is null, then it falls back to the RESPONSIBILITY_MARK key', (): void => {
      expect(resolveRegistrationDetailTypeMarkImageLabelKey(null)).toBe(
        'i18n.prezius.input.registrationDetailType.RESPONSIBILITY_MARK'
      );
    });
  });
});
