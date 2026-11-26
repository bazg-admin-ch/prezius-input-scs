package ch.admin.bazg.prezius.input.adapter.in.frontendconfig.configuration;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.adapter.out.rest.charterainput.PreziusDocumentType;
import ch.admin.bazg.prezius.input.api.ui.model.DocumentUploadConfigurationDto;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
class DocumentUploadConfigurationMapper {

    private static final Map<String, BrowserUploadFileType> BROWSER_UPLOAD_FILE_TYPES_BY_MIME_ID = Map.of(
            "PDF", new BrowserUploadFileType(List.of("application/pdf"), "pdf"),
            "XML", new BrowserUploadFileType(List.of("text/xml", "application/xml"), "xml"),
            "DXF", new BrowserUploadFileType(List.of("image/vnd.dxf", "application/dxf", "application/x-dxf"), "dxf"),
            "PNG", new BrowserUploadFileType(List.of("image/png"), "png"),
            "BMP", new BrowserUploadFileType(List.of("image/bmp"), "bmp"),
            "JPG", new BrowserUploadFileType(List.of("image/jpeg", "image/jpg"), "jpg"),
            "TIFF", new BrowserUploadFileType(List.of("image/tiff"), "tiff"),
            "LAS", new BrowserUploadFileType(List.of("application/xml", "application/vnd.las"), "las")
                                                                                                         );

    Map<String, DocumentUploadConfigurationDto> toDocumentUploadConfigurations() {
        return Stream.of(DocumentType.values())
                     .filter(DocumentType::isCharteraInput)
                     .collect(Collectors.toMap(
                             DocumentType::name,
                             this::toDocumentUploadConfiguration,
                             (left, _) -> left,
                             LinkedHashMap::new
                                              ));
    }

    private DocumentUploadConfigurationDto toDocumentUploadConfiguration(final DocumentType documentType) {
        final List<BrowserUploadFileType> browserUploadFileTypes = Stream.of(documentType.getBazgCode(), documentType.getNeCode())
                                                                         .filter(Objects::nonNull)
                                                                         .distinct()
                                                                         .map(PreziusDocumentType::fromCode)
                                                                         .flatMap(preziusDocumentType -> preziusDocumentType.getDocMimeIds().stream())
                                                                         .distinct()
                                                                         .map(this::toBrowserUploadFileType)
                                                                         .toList();

        return new DocumentUploadConfigurationDto()
                .allowedMimeTypes(browserUploadFileTypes.stream()
                                                        .flatMap(browserUploadFileType -> browserUploadFileType.mimeTypes().stream())
                                                        .distinct()
                                                        .toList())
                .allowedFileExtensions(browserUploadFileTypes.stream()
                                                             .map(BrowserUploadFileType::fileExtension)
                                                             .distinct()
                                                             .toList());
    }

    private BrowserUploadFileType toBrowserUploadFileType(final String mimeId) {
        final BrowserUploadFileType browserUploadFileType = BROWSER_UPLOAD_FILE_TYPES_BY_MIME_ID.get(mimeId);
        if (browserUploadFileType == null) {
            throw new IllegalStateException("Unsupported upload MIME id configured in PreziusDocumentType: " + mimeId);
        }
        return browserUploadFileType;
    }

    private record BrowserUploadFileType(List<String> mimeTypes, String fileExtension) {
    }
}
