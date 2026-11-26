package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.UploadFileUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.input.config.FeatureFlags;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.exception.DocumentLockedException;
import ch.admin.bazg.prezius.input.domain.exception.DocumentNotFoundException;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.togglz.junit5.AllDisabled;
import org.togglz.junit5.AllEnabled;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class UploadFileHandlerIT extends ITBase {

    private final UploadFileHandler handlerUnderTest;

    @MockitoBean
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;
    @MockitoBean
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @Test
    void whenInputCorrectAndDocumentLegacyObjectExists_thenCreateFileAndUploadFileToCharteraAndPublishFileUploadedEvent() {
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.docType(DocumentType.TEST_REPORT)));
        final UploadFileUseCase.Input input = buildInput(storedDocument.getId(), storedDocument.getDocType());

        handlerUnderTest.process(input);

        final Optional<Document> document = documentRepository.findById(storedDocument.getId());
        assertThat(document).isPresent();
        assertThat(document.get().getFiles()).hasSize(1);
        assertThat(document.get().getFiles().getFirst().getFileName()).isEqualTo(input.fileName());
        assertThat(document.get().getFiles().getFirst().getFileSize()).isEqualTo(input.fileSize());
        verify(processExternalDocumentsPort).uploadFile(storedDocument.getCorrelationId(),
                                                        storedDocument.getId(),
                                                        document.get().getFiles().getFirst().getId(),
                                                        storedDocument.getBusinessPartnerId(),
                                                        input.fileContent(),
                                                        input.fileName());
        verify(publishTransactionalEventsPort).sendFileUploadedEvent(any(File.class), eq(input.publishForBusinessPartner()));
    }

    @Test
    void whenInputCorrectButDocumentDontExists_thenThrowException() {
        final UploadFileUseCase.Input input = buildInput(UUID.randomUUID(), DocumentType.TEST_REPORT);

        assertThrows(DocumentNotFoundException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    @AllEnabled(FeatureFlags.class)
    void whenDocumentIsLocked_thenThrowDocumentLockedException() {
        final Document lockedDocument = storageHelper.store(documentGenerator.generate(d -> d.locked(true).docType(DocumentType.TEST_REPORT)));
        final UploadFileUseCase.Input input = buildInput(lockedDocument.getId(), lockedDocument.getDocType());

        assertThrows(DocumentLockedException.class, () -> handlerUnderTest.process(input));

        final Optional<Document> document = documentRepository.findById(lockedDocument.getId());
        assertThat(document).isPresent();
        assertThat(document.get().getFiles()).isEmpty();
        verify(processExternalDocumentsPort, never()).uploadFile(any(), any(), any(), any(), any(), any());
        verify(publishTransactionalEventsPort, never()).sendFileUploadedEvent(any(File.class), any(Boolean.class));
    }

    @Test
    @AllDisabled(FeatureFlags.class)
    void whenDocumentIsLockedAndFeatureFlagDisabled_thenUploadSuccessfully() {
        final Document lockedDocument = storageHelper.store(documentGenerator.generate(d -> d.locked(true).docType(DocumentType.TEST_REPORT)));
        final UploadFileUseCase.Input input = buildInput(lockedDocument.getId(), lockedDocument.getDocType());

        handlerUnderTest.process(input);

        final Optional<Document> document = documentRepository.findById(lockedDocument.getId());
        assertThat(document).isPresent();
        assertThat(document.get().getFiles()).hasSize(1);
        assertThat(document.get().getFiles().getFirst().getFileName()).isEqualTo(input.fileName());
        verify(processExternalDocumentsPort).uploadFile(lockedDocument.getCorrelationId(),
                                                        lockedDocument.getId(),
                                                        document.get().getFiles().getFirst().getId(),
                                                        lockedDocument.getBusinessPartnerId(),
                                                        input.fileContent(),
                                                        input.fileName());
        verify(publishTransactionalEventsPort).sendFileUploadedEvent(any(File.class), eq(input.publishForBusinessPartner()));
    }


    @Test
    void whenFileNameContainsInvalidCharacters_thenSanitizeFileNameAndPersistSuccessfully() {
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.docType(DocumentType.TEST_REPORT)));
        final UploadFileUseCase.Input input = UploadFileUseCase.Input.builder()
                                                                      .documentId(storedDocument.getId())
                                                                      .fileContent("fileContent")
                                                                      .fileName("my(report) 2024.pdf")
                                                                      .fileSize(2048L)
                                                                      .resourceAuthorizationInfoMap(Map.of(storedDocument.getDocType().getRole(), AuthorizationInfo.createCanAccessAll()))
                                                                      .build();

        handlerUnderTest.process(input);

        final Optional<Document> document = documentRepository.findById(storedDocument.getId());
        assertThat(document).isPresent();
        assertThat(document.get().getFiles()).hasSize(1);
        assertThat(document.get().getFiles().getFirst().getFileName()).isEqualTo("myreport 2024.pdf");
        verify(processExternalDocumentsPort).uploadFile(storedDocument.getCorrelationId(),
                                                        storedDocument.getId(),
                                                        document.get().getFiles().getFirst().getId(),
                                                        storedDocument.getBusinessPartnerId(),
                                                        input.fileContent(),
                                                        "myreport 2024.pdf");
        verify(publishTransactionalEventsPort).sendFileUploadedEvent(any(File.class), eq(input.publishForBusinessPartner()));
    }

    @Test
    void whenPublishForBusinessPartnerIsRequested_thenPublishFileUploadedEventWithFlag() {
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.docType(DocumentType.TEST_REPORT)));
        final UploadFileUseCase.Input input = UploadFileUseCase.Input.builder()
                                                                      .documentId(storedDocument.getId())
                                                                      .fileContent("fileContent")
                                                                      .fileName("fileName.txt")
                                                                      .fileSize(2048L)
                                                                      .resourceAuthorizationInfoMap(Map.of(storedDocument.getDocType().getRole(), AuthorizationInfo.createCanAccessAll()))
                                                                      .publishForBusinessPartner(true)
                                                                      .build();

        handlerUnderTest.process(input);

        verify(publishTransactionalEventsPort).sendFileUploadedEvent(any(File.class), eq(true));
    }


    private UploadFileUseCase.Input buildInput(final UUID documentId, final DocumentType documentType){
        return UploadFileUseCase.Input.builder()
                                      .documentId(documentId)
                                      .fileContent("fileContent")
                                      .fileName("fileName.txt")
                                      .fileSize(2048L)
                                      .resourceAuthorizationInfoMap(Map.of(documentType.getRole(), AuthorizationInfo.createCanAccessAll()))
                                      .build();
    }
}
