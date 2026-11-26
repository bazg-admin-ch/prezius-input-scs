package ch.admin.bazg.prezius.input.application.services;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class DeleteDocumentsByTypeServiceIT extends ITBase {

    private static final String BUSINESS_PARTNER_ID = "12345";

    private final DeleteDocumentsByTypeService serviceUnderTest;

    @MockitoBean
    private ProcessExternalDocumentsPort processExternalDocumentsPort;

    @Test
    void givenDocumentWithoutFiles_whenDeleteDocumentsWithoutFiles_thenDeleteDocumentInCharteraAndDatabase() {
        final String correlationId = UUID.randomUUID().toString();
        final Document markImage = saveDocument(correlationId, DocumentType.MARK_IMAGE);
        final Document otherDocument = saveDocument(correlationId, DocumentType.EXTRACT_OF_COMMERCIAL_REGISTER);

        serviceUnderTest.deleteDocumentsWithoutFiles(correlationId, Set.of(DocumentType.MARK_IMAGE));

        verify(processExternalDocumentsPort).deleteDocument(correlationId, markImage.getId(), BUSINESS_PARTNER_ID);
        assertThat(documentRepository.findAll())
                .extracting(Document::getId)
                .containsExactly(otherDocument.getId());
    }

    @Test
    void givenDocumentWithUploadedFiles_whenDeleteDocumentsWithoutFiles_thenKeepDocument() {
        final String correlationId = UUID.randomUUID().toString();
        final Document markImage = saveDocument(correlationId, DocumentType.MARK_IMAGE);
        fileRepository.save(File.createNew("mark-image.pdf", 1L, markImage));

        serviceUnderTest.deleteDocumentsWithoutFiles(correlationId, Set.of(DocumentType.MARK_IMAGE));

        verifyNoInteractions(processExternalDocumentsPort);
        assertThat(documentRepository.findAll())
                .extracting(Document::getId)
                .containsExactly(markImage.getId());
    }

    @Test
    void givenEmptyDocumentTypes_whenDeleteDocumentsWithoutFiles_thenNothingIsDeleted() {
        final String correlationId = UUID.randomUUID().toString();
        saveDocument(correlationId, DocumentType.MARK_IMAGE);

        serviceUnderTest.deleteDocumentsWithoutFiles(correlationId, Set.of());

        verifyNoInteractions(processExternalDocumentsPort);
        assertThat(documentRepository.findAll()).hasSize(1);
    }

    private Document saveDocument(final String correlationId, final DocumentType documentType) {
        return documentRepository.save(Document.createNew(
                correlationId, BUSINESS_PARTNER_ID, null, ControlOffice.ZEMK, documentType, DocumentSource.REGISTRATION_APPLICATION));
    }
}
