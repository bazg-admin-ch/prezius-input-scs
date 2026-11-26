package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.UploadLegacyFileUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.files.GetObjectPort;
import ch.admin.bazg.prezius.input.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.exception.DocumentNotFoundException;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class UploadLegacyFileHandlerIT extends ITBase {

    private final UploadLegacyFileHandler handlerUnderTest;

    @MockitoBean
    private final GetObjectPort getObjectPort;
    @MockitoBean
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;
    @MockitoBean
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;

    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @Test
    void whenInputCorrectAndDocumentLegacyObjectExists_thenCreateFileAndUploadFileToCharteraAndPublishFileUploadedEvent() {
        final Document storedDocument = storageHelper.store(documentGenerator.generate(d -> d.docType(DocumentType.TEST_REPORT)));
        final String objectKey = "test-report/uuid";
        final byte[] pdfContentByteArray = "pdfContent".getBytes();
        final long expectedFileSize = pdfContentByteArray.length;
        final String expectedFileName = "%s_%s.pdf".formatted(storedDocument.getDocType().name().toLowerCase(), storedDocument.getCorrelationId());
        final UploadLegacyFileUseCase.Input input = UploadLegacyFileUseCase.Input.builder()
                                                                                 .documentType(storedDocument.getDocType())
                                                                                 .correlationId(storedDocument.getCorrelationId())
                                                                                 .legacyFileObjectKey(objectKey)
                                                                                 .build();
        when(getObjectPort.getObject(objectKey)).thenReturn(pdfContentByteArray);

        handlerUnderTest.process(input);

        final Optional<Document> document = documentRepository.getDocumentByCorrelationIdAndDocType(storedDocument.getCorrelationId(), storedDocument.getDocType());
        assertThat(document).isPresent();
        assertThat(document.get().getFiles()).hasSize(1);
        assertThat(document.get().getFiles().getFirst().getFileName()).isEqualTo(expectedFileName);
        assertThat(document.get().getFiles().getFirst().getFileSize()).isEqualTo(expectedFileSize);
        verify(getObjectPort).getObject(objectKey);
        verify(processExternalDocumentsPort).uploadFile(storedDocument.getCorrelationId(),
                                                        storedDocument.getId(),
                                                        document.get().getFiles().getFirst().getId(),
                                                        storedDocument.getBusinessPartnerId(),
                                                        Base64.getEncoder().encodeToString(pdfContentByteArray),
                                                        expectedFileName);
        verify(publishTransactionalEventsPort).sendFileUploadedEvent(any(File.class));
    }

    @Test
    void whenInputCorrectButDocumentDontExists_thenThrowException() {
        final UploadLegacyFileUseCase.Input input = UploadLegacyFileUseCase.Input.builder()
                                                                                 .documentType(DocumentType.TEST_REPORT)
                                                                                 .correlationId(UUID.randomUUID().toString())
                                                                                 .legacyFileObjectKey("test-report/uuid")
                                                                                 .build();

        assertThrows(DocumentNotFoundException.class, () -> handlerUnderTest.process(input));
    }

    @Test
    void whenInputIsNull_thenThrowException() {
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(null));
    }

    @ParameterizedTest(name = "When documentType {0}, correlationId {1} and objectKey {2} then throw exception")
    @CsvSource({
            ",correlationId, objectKey",
            "TEST_REPORT,, objectKey",
            "TEST_REPORT,' ', objectKey",
            "TEST_REPORT,correlationId,",
            "TEST_REPORT,correlationId,' '",
    })
    void whenIncorrectInput_thenThrowException(final DocumentType documentType, final String correlationId, final String objectKey) {
        final var input = UploadLegacyFileUseCase.Input.builder()
                .documentType(documentType)
                .correlationId(correlationId)
                .legacyFileObjectKey(objectKey)
                .build();
        assertThrows(ConstraintViolationException.class, () -> handlerUnderTest.process(input));
    }
}
