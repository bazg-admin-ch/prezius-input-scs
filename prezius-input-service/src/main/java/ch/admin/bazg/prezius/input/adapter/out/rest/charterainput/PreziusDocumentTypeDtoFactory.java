package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
class PreziusDocumentTypeDtoFactory {

    static final Map<Language, Locale> SUPPORTED_LANGUAGES;

    static {
        SUPPORTED_LANGUAGES = new LinkedHashMap<>();
        SUPPORTED_LANGUAGES.put(Language.DE, Locale.GERMAN);
        SUPPORTED_LANGUAGES.put(Language.FR, Locale.FRENCH);
        SUPPORTED_LANGUAGES.put(Language.IT, Locale.ITALIAN);
        SUPPORTED_LANGUAGES.put(Language.EN, Locale.ENGLISH);
    }

    private final MessageSource messageSource;

    RegisterDocTypeRequestDto createDto(final PreziusDocumentType docType) {
        final List<RegisterDocTypeRequestDto.DocTypeDescriptionDto> descriptions = SUPPORTED_LANGUAGES.entrySet().stream()
                .map(entry -> RegisterDocTypeRequestDto.DocTypeDescriptionDto.builder()
                        .language(entry.getKey())
                        .name(messageSource.getMessage("document-type." + docType.name() + ".name", null, entry.getValue()))
                        .description(messageSource.getMessage("document-type." + docType.name() + ".description", null, entry.getValue()))
                        .build())
                .toList();

        return RegisterDocTypeRequestDto.builder()
                .document(RegisterDocTypeRequestDto.DocumentDto.builder()
                        .docType(docType.getDocType())
                        .descriptions(descriptions)
                        .docMimeIds(docType.getDocMimeIds())
                        .maxDocFileSize(docType.getMaxDocFileSize())
                        .retentionTimeDoc(docType.getRetentionTimeDoc())
                        .retentionTimeMeta(docType.getRetentionTimeMeta())
                        .build())
                .archive(RegisterDocTypeRequestDto.ArchiveDto.builder()
                        .docClass(docType.getArchiveDocClass())
                        .build())
                .build();
    }
}
