package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.input.config.FeatureFlags;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.exception.DocumentLockedException;
import ch.admin.bazg.prezius.input.domain.exception.FileNotFoundException;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.togglz.junit5.AllDisabled;
import org.togglz.junit5.AllEnabled;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class DeleteFileHandlerIT extends ITBase {

    private final DeleteFileHandler handlerUnderTest;

    @MockitoBean
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;
    @MockitoBean
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @Test
    void whenFileExists_thenDeleteFileAndCallCharteraAndPublishFileDeletedEvent() {
        final File file = FileGenerator.generate();
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.files(List.of(file))));

        handlerUnderTest.process(file.getId(), Map.of(storedDocument.getDocType().getRole(), AuthorizationInfo.createCanAccessAll()));

        final Optional<Document> document = documentRepository.findById(storedDocument.getId());
        assertThat(document).isPresent();
        assertThat(document.get().getFiles()).isEmpty();
        verify(processExternalDocumentsPort).deleteFile(storedDocument.getCorrelationId(),
                                                        storedDocument.getId(),
                                                        file.getId(),
                                                        storedDocument.getBusinessPartnerId());
        final Optional<File> result = fileRepository.findById(file.getId());
        assertThat(result).isEmpty();
        verify(publishTransactionalEventsPort).sendFileDeletedEvent(any(File.class), eq(true));
    }

    @Test
    void givenDocumentHasOtherFiles_whenFileDeleted_thenPublishFileDeletedEventWithWasLastFileOfDocumentFalse() {
        final File file = FileGenerator.generate();
        final File otherFile = FileGenerator.generate();
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.files(List.of(file, otherFile))));

        handlerUnderTest.process(file.getId(), Map.of(storedDocument.getDocType().getRole(), AuthorizationInfo.createCanAccessAll()));

        verify(publishTransactionalEventsPort).sendFileDeletedEvent(any(File.class), eq(false));
    }

    @Test
    void whenFileExistsButNotAuthorizedForDocTypeInvoice_thenAbortAndThrowAccessDeniedException() {
        final File file = FileGenerator.generate();
        storageHelper.store(documentGenerator.generate(d -> d.docType(DocumentType.INVOICE).files(List.of(file))));

        final UUID fileId = file.getId();
        final var authorization = Map.of(DocumentType.TEST_REPORT.getRole(), AuthorizationInfo.createCanAccessAll());
        assertThrows(AccessDeniedException.class, () -> handlerUnderTest.process(fileId, authorization));

        final Optional<File> result = fileRepository.findById(fileId);
        assertThat(result).isPresent();
        verify(processExternalDocumentsPort, never()).deleteFile(any(), any(), any(), any());
        verify(publishTransactionalEventsPort, never()).sendFileDeletedEvent(any(File.class), anyBoolean());
    }

    @Test
    void whenInputCorrectButFileDoesNotExists_thenThrowException() {
        final UUID fileId = UUID.randomUUID();
        final Map<String, AuthorizationInfo> authorizationInfoMap = Map.of(DocumentType.INVOICE.getRole(), AuthorizationInfo.createCanAccessAll());
        assertThrows(FileNotFoundException.class, () -> handlerUnderTest.process(fileId, authorizationInfoMap));
    }

    @Test
    @AllEnabled(FeatureFlags.class)
    void whenDocumentIsLocked_thenThrowDocumentLockedException() {
        final File file = FileGenerator.generate();
        final Document lockedDocument = storageHelper.store(documentGenerator.generate(d -> d.locked(true).files(List.of(file))));

        final UUID fileId = file.getId();
        final var authorization = Map.of(lockedDocument.getDocType().getRole(), AuthorizationInfo.createCanAccessAll());

        assertThrows(DocumentLockedException.class, () -> handlerUnderTest.process(fileId, authorization));

        final Optional<File> result = fileRepository.findById(fileId);
        assertThat(result).isPresent();
        verify(processExternalDocumentsPort, never()).deleteFile(any(), any(), any(), any());
        verify(publishTransactionalEventsPort, never()).sendFileDeletedEvent(any(File.class), anyBoolean());
    }

    @Test
    @AllDisabled(FeatureFlags.class)
    void whenDocumentIsLockedAndFeatureFlagDisabled_thenDeleteSuccessfully() {
        final File file = FileGenerator.generate();
        final Document lockedDocument = storageHelper.store(documentGenerator.generate(d -> d.locked(true).files(List.of(file))));

        handlerUnderTest.process(file.getId(), Map.of(lockedDocument.getDocType().getRole(), AuthorizationInfo.createCanAccessAll()));

        final Optional<Document> document = documentRepository.findById(lockedDocument.getId());
        assertThat(document).isPresent();
        assertThat(document.get().getFiles()).isEmpty();
        verify(processExternalDocumentsPort).deleteFile(lockedDocument.getCorrelationId(),
                                                        lockedDocument.getId(),
                                                        file.getId(),
                                                        lockedDocument.getBusinessPartnerId());
        final Optional<File> result = fileRepository.findById(file.getId());
        assertThat(result).isEmpty();
        verify(publishTransactionalEventsPort).sendFileDeletedEvent(any(File.class), eq(true));
    }

}