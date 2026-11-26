package ch.admin.bazg.prezius.input.adapter.in.frontendconfig.configuration;

import ch.admin.bazg.prezius.input.api.ui.model.DocumentUploadConfigurationDto;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentUploadConfigurationMapperTest {

    private final DocumentUploadConfigurationMapper mapperUnderTest = new DocumentUploadConfigurationMapper();

    @Test
    void toDocumentUploadConfigurations_whenRegistrationDocuments_thenResolveMbaabConstraints() {
        final var mapped = mapperUnderTest.toDocumentUploadConfigurations().get("ADDITIONAL_REGISTRATION_DOCUMENTS");

        assertThat(mapped.getAllowedFileExtensions()).containsExactly("pdf", "dxf", "xml", "las", "jpg", "png", "tiff");
        assertThat(mapped.getAllowedMimeTypes()).contains("application/pdf", "application/dxf", "application/xml",
                "image/jpeg", "image/png", "image/tiff");
    }

    @Test
    void toDocumentUploadConfigurations_whenCalled_thenReturnMaterialCertificateConstraints() {
        final Map<String, DocumentUploadConfigurationDto> mapped = mapperUnderTest.toDocumentUploadConfigurations();

        assertThat(mapped.get("MATERIAL_CERTIFICATE").getAllowedMimeTypes())
                .containsExactly("application/pdf");
        assertThat(mapped.get("MATERIAL_CERTIFICATE").getAllowedFileExtensions())
                .containsExactly("pdf");
    }

    @Test
    void toDocumentUploadConfigurations_whenCalled_thenReturnDrawingConstraints() {
        final Map<String, DocumentUploadConfigurationDto> mapped = mapperUnderTest.toDocumentUploadConfigurations();

        assertThat(mapped.get("DRAWING").getAllowedMimeTypes())
                .containsExactly(
                        "application/pdf",
                        "image/vnd.dxf",
                        "application/dxf",
                        "application/x-dxf",
                        "text/xml",
                        "application/xml"
                );
        assertThat(mapped.get("DRAWING").getAllowedFileExtensions())
                .containsExactly("pdf", "dxf", "xml");
    }
}
