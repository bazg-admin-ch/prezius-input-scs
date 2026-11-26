package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.context.support.ResourceBundleMessageSource;

import static org.assertj.core.api.Assertions.assertThat;

class PreziusDocumentTypeDtoFactoryTest {

    private PreziusDocumentTypeDtoFactory factoryUnderTest;

    @BeforeEach
    void setUp() {
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        factoryUnderTest = new PreziusDocumentTypeDtoFactory(messageSource);
    }

    @ParameterizedTest
    @EnumSource(PreziusDocumentType.class)
    void whenDocTypeProvided_thenIncludeFourLanguageDescriptions(final PreziusDocumentType docType) {
        final RegisterDocTypeRequestDto dto = factoryUnderTest.createDto(docType);

        assertThat(dto.document().descriptions()).hasSize(4);
        assertThat(dto.document().descriptions())
                .extracting(RegisterDocTypeRequestDto.DocTypeDescriptionDto::language)
                .containsExactly(Language.DE, Language.FR, Language.IT, Language.EN);
        assertThat(dto.document().descriptions())
                .allSatisfy(desc -> {
                    assertThat(desc.name()).isNotBlank();
                    assertThat(desc.description()).isNotBlank();
                });
    }

    @ParameterizedTest
    @EnumSource(PreziusDocumentType.class)
    void whenDocTypeProvided_thenPreserveConfiguration(final PreziusDocumentType docType) {
        final RegisterDocTypeRequestDto dto = factoryUnderTest.createDto(docType);

        assertThat(dto.document().docType()).isEqualTo(docType.getDocType());
        assertThat(dto.document().docMimeIds()).isEqualTo(docType.getDocMimeIds());
        assertThat(dto.document().maxDocFileSize()).isEqualTo(docType.getMaxDocFileSize());
        assertThat(dto.document().retentionTimeDoc()).isEqualTo(docType.getRetentionTimeDoc());
        assertThat(dto.document().retentionTimeMeta()).isEqualTo(docType.getRetentionTimeMeta());
        assertThat(dto.archive().docClass()).isEqualTo(docType.getArchiveDocClass());
    }

    @Test
    void whenRegistrationDocument_thenUseRegistrationDocTypeAndFiveYearArchiveMetadata() {
        final var dto = factoryUnderTest.createDto(PreziusDocumentType.MBAAB);

        assertThat(dto.document().docType()).isEqualTo("registrationdocument");
        assertThat(dto.document().docMimeIds()).containsExactly("PDF", "DXF", "XML", "LAS", "JPG", "PNG", "TIFF");
        assertThat(dto.document().retentionTimeMeta()).isEqualTo(5);
        assertThat(dto.archive().docClass()).isEqualTo("PREZIUS_MBAAB");
    }

    @Test
    void whenInvoiceTypeProvided_thenResolveGermanDescription() {
        final RegisterDocTypeRequestDto dto = factoryUnderTest.createDto(PreziusDocumentType.PLRGK);

        final RegisterDocTypeRequestDto.DocTypeDescriptionDto de = dto.document().descriptions().stream()
                .filter(d -> d.language() == Language.DE)
                .findFirst().orElseThrow();

        assertThat(de.name()).contains("Rechnung");
        assertThat(de.name()).contains("Edelmetallkontrollamt");
    }

    @Test
    void whenInvoiceTypeProvided_thenResolveFrenchDescription() {
        final RegisterDocTypeRequestDto dto = factoryUnderTest.createDto(PreziusDocumentType.PLRGK);

        final RegisterDocTypeRequestDto.DocTypeDescriptionDto fr = dto.document().descriptions().stream()
                .filter(d -> d.language() == Language.FR)
                .findFirst().orElseThrow();

        assertThat(fr.name()).contains("Facture");
        assertThat(fr.name()).contains("contr\u00f4le des m\u00e9taux pr\u00e9cieux");
    }
}
