package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.context.support.ResourceBundleMessageSource;

import static org.assertj.core.api.Assertions.assertThat;

class PreziusContextTypeDtoFactoryTest {

    private PreziusContextTypeDtoFactory factoryUnderTest;

    @BeforeEach
    void setUp() {
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        factoryUnderTest = new PreziusContextTypeDtoFactory(messageSource);
    }

    @ParameterizedTest
    @EnumSource(PreziusContextType.class)
    void whenContextTypeProvided_thenIncludeFourLanguageDescriptions(final PreziusContextType contextType) {
        final RegisterContextTypeRequestDto dto = factoryUnderTest.createDto(contextType);

        assertThat(dto.contextTypeNames()).hasSize(4);
        assertThat(dto.contextTypeNames())
                .extracting(RegisterContextTypeRequestDto.ContextTypeDescriptionDto::language)
                .containsExactly(Language.DE, Language.FR, Language.IT, Language.EN);
        assertThat(dto.contextTypeNames())
                .allSatisfy(desc -> {
                    assertThat(desc.name()).isNotBlank();
                    assertThat(desc.description()).isNotBlank();
                });
    }

    @ParameterizedTest
    @EnumSource(PreziusContextType.class)
    void whenContextTypeProvided_thenPreserveArchiveStrategy(final PreziusContextType contextType) {
        final RegisterContextTypeRequestDto dto = factoryUnderTest.createDto(contextType);

        assertThat(dto.archiveStrategy()).isEqualTo(contextType.getArchiveStrategy());
    }

    @Test
    void whenRegistrationContext_thenRequireConfirmationBeforeArchiving() {
        final var dto = factoryUnderTest.createDto(PreziusContextType.PRDMP);

        assertThat(dto.archiveStrategy()).isEqualTo(ArchiveStrategy.CONFIRM);
    }

    @Test
    void whenHallmarkingContext_thenResolveGermanDescription() {
        final RegisterContextTypeRequestDto dto = factoryUnderTest.createDto(PreziusContextType.PRAMP);

        final RegisterContextTypeRequestDto.ContextTypeDescriptionDto de = dto.contextTypeNames().stream()
                .filter(d -> d.language() == Language.DE)
                .findFirst().orElseThrow();

        assertThat(de.name()).isEqualTo("Prezius Amtliche Punzierung Prozess");
        assertThat(de.description()).isEqualTo("Prezius Amtliche Punzierung Prozess");
    }

    @Test
    void whenHallmarkingContext_thenResolveFrenchDescription() {
        final RegisterContextTypeRequestDto dto = factoryUnderTest.createDto(PreziusContextType.PRAMP);

        final RegisterContextTypeRequestDto.ContextTypeDescriptionDto fr = dto.contextTypeNames().stream()
                .filter(d -> d.language() == Language.FR)
                .findFirst().orElseThrow();

        assertThat(fr.name()).contains("poin\u00e7onnage officiel");
    }
}
