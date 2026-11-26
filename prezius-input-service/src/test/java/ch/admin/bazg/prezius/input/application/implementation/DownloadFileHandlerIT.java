package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.exception.FileNotFoundException;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bazg.prezius.input.testenvironment.generator.PdfFileSample;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class DownloadFileHandlerIT extends ITBase {

    private final DownloadFileHandler handlerUnderTest;

    @MockitoBean
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;

    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @Test
    void whenFileExistsAndCanAccessDocType_thenGetFileFromChartera() {
        final File file = FileGenerator.generate();
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.files(List.of(file))));
        mockCharteraFileDownload(storedDocument, file.getId());

        final var result = handlerUnderTest.process(file.getId(), Map.of(storedDocument.getDocType().getRole(), AuthorizationInfo.createCanAccessAll()), false);

        assertThat(result).isNotNull();
        assertThat(result.fileContent()).isNotNull();
        assertThat(result.fileName()).isNotNull();
        assertThat(result.contentType()).isNotNull();
    }

    @Test
    void whenFileExistsAndCanAccessAll_thenGetFileFromChartera() {
        final File file = FileGenerator.generate();
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.files(List.of(file))));
        mockCharteraFileDownload(storedDocument, file.getId());

        final var result = handlerUnderTest.process(file.getId(), Map.of(), true);

        assertThat(result).isNotNull();
        assertThat(result.fileContent()).isNotNull();
        assertThat(result.fileName()).isNotNull();
        assertThat(result.contentType()).isNotNull();
    }

    @Test
    void whenFileExistsAndCanAccessAllButFileNotInChartera_thenThrowCannotBeDownloadedException() {
        final File file = FileGenerator.generate();
        final UUID fileId = file.getId();
        final Map<String, AuthorizationInfo> authorizationInfoMap = Map.of();
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.files(List.of(file))));
        when(processExternalDocumentsPort.downloadFile(storedDocument.getCorrelationId(), storedDocument.getId(), file.getId(), storedDocument.getBusinessPartnerId())).thenReturn(Optional.empty());

        assertThrows(FileCannotBeDownloadedException.class, () -> handlerUnderTest.process(fileId, authorizationInfoMap, true));
    }

    @Test
    void whenCannotAccessDocType_thenThrowAccessDeniedException() {
        final File file = FileGenerator.generate();
        storageHelper.store(documentGenerator.generate(d -> d.docType(DocumentType.INVOICE).files(List.of(file))));
        final var fileId = file.getId();
        final var authorizationInfoMap = Map.of(DocumentType.TEST_REPORT.getRole(), AuthorizationInfo.createCanAccessAll());
        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.process(fileId, authorizationInfoMap, false));

        verify(processExternalDocumentsPort, never()).downloadFile(any(), any(), any(), any());
    }

    @Test
    void whenInputCorrectButFileDoesNotExists_thenThrowException() {
        final UUID fileId = UUID.randomUUID();
        final Map<String, AuthorizationInfo> authorizationInfoMap = Map.of(DocumentType.INVOICE.getRole(), AuthorizationInfo.createCanAccessAll());
        assertThrows(FileNotFoundException.class, () -> handlerUnderTest.process(fileId, authorizationInfoMap, false));
    }

    private void mockCharteraFileDownload(final Document storedDocument, final UUID fileId) {
        final var output = new ProcessExternalDocumentsPort.Output("application/pdf", "file.pdf", Base64.getEncoder().encodeToString(PdfFileSample.pdfContent));
        when(processExternalDocumentsPort.downloadFile(storedDocument.getCorrelationId(), storedDocument.getId(), fileId, storedDocument.getBusinessPartnerId())).thenReturn(
                Optional.of(output));
    }

}