package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import ch.admin.bazg.prezius.input.domain.exception.FileNotFoundException;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class DownloadLastFileByDocumentHandlerIT extends ITBase {

    private final DownloadLastFileByDocumentHandler handlerUnderTest;

    @MockitoBean
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;

    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @Test
    void whenMultipleFilesExist_thenReturnTheLatestByCreatedAt() {
        final String correlationId = UUID.randomUUID().toString();
        final DocumentType documentType = DocumentType.TEST_REPORT;
        final var mockExternalDocumentOutput = new ProcessExternalDocumentsPort.Output("application/pdf", "test.pdf", "test");
        final File olderFile = FileGenerator.generate(f -> f.createdAt(LocalDateTime.now().minusDays(1)));
        final File latestFile = FileGenerator.generate(f -> f.createdAt(LocalDateTime.now()));
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.docType(documentType).correlationId(correlationId).files(List.of(olderFile, latestFile))));
        when(processExternalDocumentsPort.downloadFile(any(), any(), any(), any())).thenReturn(Optional.of(mockExternalDocumentOutput));

        final var result = handlerUnderTest.download(correlationId, documentType);

        assertThat(result.contentType()).isEqualTo(mockExternalDocumentOutput.contentType());
        assertThat(result.fileContent()).isEqualTo(mockExternalDocumentOutput.fileContent());
        assertThat(result.fileName()).isEqualTo(mockExternalDocumentOutput.fileName());
        assertThat(storedDocument.getFiles()).extracting(File::getId).contains(olderFile.getId(), latestFile.getId());
        verify(processExternalDocumentsPort).downloadFile(storedDocument.getCorrelationId(), storedDocument.getId(), latestFile.getId(), storedDocument.getBusinessPartnerId());
    }

    @Test
    void whenSingleFileExistsForGivenDocumentType_thenReturnThatFile() {
        final String correlationId = UUID.randomUUID().toString();
        final DocumentType documentType = DocumentType.TEST_REPORT;
        final File onlyFile = FileGenerator.generate(f -> f.createdAt(LocalDateTime.now().minusDays(1)));
        final var mockExternalDocumentOutput = new ProcessExternalDocumentsPort.Output("application/pdf", "test.pdf", "test");
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.docType(documentType).correlationId(correlationId).files(List.of(onlyFile))));
        when(processExternalDocumentsPort.downloadFile(any(), any(), any(), any())).thenReturn(Optional.of(mockExternalDocumentOutput));

        final var result = handlerUnderTest.download(correlationId, documentType);

        assertThat(result.contentType()).isEqualTo(mockExternalDocumentOutput.contentType());
        assertThat(result.fileContent()).isEqualTo(mockExternalDocumentOutput.fileContent());
        assertThat(result.fileName()).isEqualTo(mockExternalDocumentOutput.fileName());
        assertThat(storedDocument.getFiles()).extracting(File::getId).contains(onlyFile.getId());
        verify(processExternalDocumentsPort).downloadFile(storedDocument.getCorrelationId(), storedDocument.getId(), onlyFile.getId(), storedDocument.getBusinessPartnerId());
    }

    @Test
    void whenStoredFileExistsButNotDownloadable_thenThrowException() {
        final String correlationId = UUID.randomUUID().toString();
        final DocumentType documentType = DocumentType.TEST_REPORT;
        final File onlyFile = FileGenerator.generate(f -> f.createdAt(LocalDateTime.now().minusDays(1)));
        storageHelper.store(documentGenerator.generate(d -> d.docType(documentType).correlationId(correlationId).files(List.of(onlyFile))));
        when(processExternalDocumentsPort.downloadFile(any(), any(), any(), any())).thenReturn(Optional.empty());

        assertThrows(FileCannotBeDownloadedException.class, () -> handlerUnderTest.download(correlationId, documentType));
    }
    @Test
    void whenNoStoredFileExistsForCorrelationId_thenThrowException() {
        final String missingCorrelationId = UUID.randomUUID().toString();

        assertThrows(FileNotFoundException.class, () -> handlerUnderTest.download(missingCorrelationId, DocumentType.TEST_REPORT));
    }


    @Test
    void whenInputCorrelationIdIsNull_thenThrowConstraintViolationException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.download(null, DocumentType.TEST_REPORT));
    }

    @Test
    void whenInputCorrelationIdIsEmpty_thenThrowConstraintViolationException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.download("", DocumentType.TEST_REPORT));
    }

    @Test
    void whenInputDocumentTypeIsNull_thenThrowConstraintViolationException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.download("corrId", null));
    }
}
