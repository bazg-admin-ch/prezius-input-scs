import { RegistrationDetailType } from '../../models/enums/RegistrationDetailType';

const MARK_IMAGE_LABEL_KEY_SUFFIX: Readonly<Record<string, string>> = {
  [RegistrationDetailType.RESPONSIBILITY_MARK]: RegistrationDetailType.RESPONSIBILITY_MARK,
  [RegistrationDetailType.INDIVIDUAL_MELTERS_LICENCE]: RegistrationDetailType.INDIVIDUAL_MELTERS_MARK,
  [RegistrationDetailType.INDIVIDUAL_MELTERS_MARK]: RegistrationDetailType.INDIVIDUAL_MELTERS_MARK,
  [RegistrationDetailType.MELTERS_LICENCE]: RegistrationDetailType.MELTERS_MARK,
  [RegistrationDetailType.MELTERS_MARK]: RegistrationDetailType.MELTERS_MARK,
  [RegistrationDetailType.ASSAYER_LICENCE]: RegistrationDetailType.ASSAYERS_MARK,
  [RegistrationDetailType.ASSAYERS_MARK]: RegistrationDetailType.ASSAYERS_MARK,
  [RegistrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK]: RegistrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK
};

function resolveKeySuffix(
  registrationDetailType: string | null,
  keySuffixByRegistrationDetailType: Readonly<Record<string, string>>
): string {
  return keySuffixByRegistrationDetailType[registrationDetailType ?? ''] ?? RegistrationDetailType.RESPONSIBILITY_MARK;
}

export function resolveRegistrationDetailTypeMarkImageLabelKey(registrationDetailType: string | null): string {
  return `i18n.prezius.input.registrationDetailType.${resolveKeySuffix(
    registrationDetailType,
    MARK_IMAGE_LABEL_KEY_SUFFIX
  )}`;
}
