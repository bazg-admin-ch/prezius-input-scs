package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
class PreziusContextTypeDtoFactory {

    private final MessageSource messageSource;

    RegisterContextTypeRequestDto createDto(final PreziusContextType contextType) {
        final List<RegisterContextTypeRequestDto.ContextTypeDescriptionDto> descriptions =
                PreziusDocumentTypeDtoFactory.SUPPORTED_LANGUAGES.entrySet().stream()
                        .map(entry -> createDescription(contextType, entry.getKey(), entry.getValue()))
                        .toList();

        return RegisterContextTypeRequestDto.builder()
                .archiveStrategy(contextType.getArchiveStrategy())
                .contextTypeNames(descriptions)
                .build();
    }

    private RegisterContextTypeRequestDto.ContextTypeDescriptionDto createDescription(
            final PreziusContextType contextType, final Language language, final Locale locale) {
        return RegisterContextTypeRequestDto.ContextTypeDescriptionDto.builder()
                .language(language)
                .name(messageSource.getMessage("context-type." + contextType.name() + ".name", null, locale))
                .description(messageSource.getMessage("context-type." + contextType.name() + ".description", null, locale))
                .build();
    }
}
