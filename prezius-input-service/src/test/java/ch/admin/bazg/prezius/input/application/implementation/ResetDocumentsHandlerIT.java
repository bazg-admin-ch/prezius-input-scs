package ch.admin.bazg.prezius.input.application.implementation;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.ResetDocumentsUseCase.DocumentReset;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bazg.prezius.input.domain.FileGenerator;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ResetDocumentsHandlerIT extends ITBase {

    private final ResetDocumentsHandler handlerUnderTest;

    @MockitoBean
    private final ProcessExternalDocumentsPort processExternalDocumentsPort;
    @MockitoBean
    private final PublishTransactionalEventsPort publishTransactionalEventsPort;
    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @Test
    void whenDocumentsExistWithFilesAndNoFileNamesGiven_thenUnlockAndDeleteAllFiles() {
        // Given
        final String correlationId = UUID.randomUUID().toString();
        final File fileOneOfDocument1 = FileGenerator.generate();
        final File fileTwoOfDocument1 = FileGenerator.generate();
        final File fileOneOfDocument2 = FileGenerator.generate();
        final var document1 = storageHelper.store(documentGenerator.generate(
            d -> d.correlationId(correlationId).locked(true).docType(DocumentType.INVOICE).files(List.of(fileOneOfDocument1, fileTwoOfDocument1))));
        final var document2 = storageHelper.store(documentGenerator.generate(
            d -> d.correlationId(correlationId).locked(true).docType(DocumentType.TEST_REPORT).files(List.of(fileOneOfDocument2))));
        final var document3NoFiles = storageHelper.store(documentGenerator.generate(
                d -> d.correlationId(correlationId).locked(true).docType(DocumentType.ADDITIONAL_DOCUMENT).files(List.of())));

        // When
        handlerUnderTest.process(correlationId, List.of(
                new DocumentReset(DocumentType.INVOICE, null),
                new DocumentReset(DocumentType.TEST_REPORT, null),
                new DocumentReset(DocumentType.ADDITIONAL_DOCUMENT, null)));

        // Then
        final var resetDoc1 = documentRepository.findById(document1.getId()).orElseThrow();
        final var resetDoc2 = documentRepository.findById(document2.getId()).orElseThrow();
        final var resetDoc3 = documentRepository.findById(document3NoFiles.getId()).orElseThrow();
        assertThat(resetDoc1.isLocked()).isFalse();
        assertThat(resetDoc1.getFiles()).isEmpty();
        assertThat(resetDoc2.isLocked()).isFalse();
        assertThat(resetDoc2.getFiles()).isEmpty();
        assertThat(resetDoc3.isLocked()).isFalse();
        assertThat(resetDoc3.getFiles()).isEmpty();
        // Verify external system calls
        verify(processExternalDocumentsPort, times(3)).deleteFile(any(), any(), any(), any());
        verify(processExternalDocumentsPort).deleteFile(document1.getCorrelationId(), document1.getId(), fileOneOfDocument1.getId(), document1.getBusinessPartnerId());
        verify(processExternalDocumentsPort).deleteFile(document1.getCorrelationId(), document1.getId(), fileTwoOfDocument1.getId(), document1.getBusinessPartnerId());
        verify(processExternalDocumentsPort).deleteFile(document2.getCorrelationId(), document2.getId(), fileOneOfDocument2.getId(), document2.getBusinessPartnerId());
    }

    @Test
    void whenDocumentsExistWithFilesAndEmptyFileNamesGiven_thenUnlockAndDeleteAllFiles() {
        // Given
        final String correlationId = UUID.randomUUID().toString();
        final File file1 = FileGenerator.generate();
        final File file2 = FileGenerator.generate();
        final var document = storageHelper.store(documentGenerator.generate(
            d -> d.correlationId(correlationId).locked(true).docType(DocumentType.INVOICE).files(List.of(file1, file2))));

        // When
        handlerUnderTest.process(correlationId, List.of(new DocumentReset(DocumentType.INVOICE, List.of())));

        // Then
        final var resetDoc = documentRepository.findById(document.getId()).orElseThrow();
        assertThat(resetDoc.isLocked()).isFalse();
        assertThat(resetDoc.getFiles()).isEmpty();
        verify(processExternalDocumentsPort, times(2)).deleteFile(any(), any(), any(), any());
    }

    @Test
    void whenFileNamesAreGiven_thenOnlyDeleteMatchingFilesAndKeepOtherFiles() {
        // Given
        final String correlationId = UUID.randomUUID().toString();
        final File rejectedFile = FileGenerator.generate(f -> f.fileName("rejected.pdf"));
        final File acceptedFile = FileGenerator.generate(f -> f.fileName("accepted.pdf"));
        final var document = storageHelper.store(documentGenerator.generate(
            d -> d.correlationId(correlationId).locked(true).docType(DocumentType.INVOICE).files(List.of(rejectedFile, acceptedFile))));

        // When
        handlerUnderTest.process(correlationId, List.of(new DocumentReset(DocumentType.INVOICE, List.of("rejected.pdf"))));

        // Then
        final var resetDoc = documentRepository.findById(document.getId()).orElseThrow();
        assertThat(resetDoc.isLocked()).isFalse();
        assertThat(resetDoc.getFiles()).extracting(File::getFileName).containsExactly("accepted.pdf");
        verify(processExternalDocumentsPort, times(1)).deleteFile(any(), any(), any(), any());
        verify(processExternalDocumentsPort).deleteFile(document.getCorrelationId(), document.getId(), rejectedFile.getId(), document.getBusinessPartnerId());
        verify(publishTransactionalEventsPort).sendFileDeletedEvent(argThat(file -> file.getId().equals(rejectedFile.getId())), eq(false));
    }

    @Test
    void givenMultipleResetsForSameDocumentType_whenProcess_thenMergeFileNamesAndDeleteAllMatchingFiles() {
        final String correlationId = UUID.randomUUID().toString();
        final File fileA = FileGenerator.generate(f -> f.fileName("a.pdf"));
        final File fileB = FileGenerator.generate(f -> f.fileName("b.pdf"));
        final File fileC = FileGenerator.generate(f -> f.fileName("c.pdf"));
        final var document = storageHelper.store(documentGenerator.generate(
                d -> d.correlationId(correlationId).locked(true).docType(DocumentType.INVOICE).files(List.of(fileA, fileB, fileC))));

        handlerUnderTest.process(correlationId, List.of(
                new DocumentReset(DocumentType.INVOICE, List.of("a.pdf")),
                new DocumentReset(DocumentType.INVOICE, List.of("a.pdf", "b.pdf"))));

        final var resetDoc = documentRepository.findById(document.getId()).orElseThrow();
        assertThat(resetDoc.getFiles()).extracting(File::getFileName).containsExactly("c.pdf");
        verify(processExternalDocumentsPort, times(2)).deleteFile(any(), any(), any(), any());
    }

    @Test
    void givenFullResetAndFileNameResetForSameDocumentType_whenProcess_thenDeleteAllFiles() {
        final String correlationId = UUID.randomUUID().toString();
        final File fileA = FileGenerator.generate(f -> f.fileName("a.pdf"));
        final File fileB = FileGenerator.generate(f -> f.fileName("b.pdf"));
        final var document = storageHelper.store(documentGenerator.generate(
                d -> d.correlationId(correlationId).locked(true).docType(DocumentType.INVOICE).files(List.of(fileA, fileB))));

        handlerUnderTest.process(correlationId, List.of(
                new DocumentReset(DocumentType.INVOICE, List.of("a.pdf")),
                new DocumentReset(DocumentType.INVOICE, null)));

        final var resetDoc = documentRepository.findById(document.getId()).orElseThrow();
        assertThat(resetDoc.getFiles()).isEmpty();
        verify(processExternalDocumentsPort, times(2)).deleteFile(any(), any(), any(), any());
    }

    @Test
    void givenAuditProofFilesAlreadyDeleted_whenResetRequestedAgain_thenNoOpAndNoFailure() {
        final String correlationId = UUID.randomUUID().toString();
        final File acceptedFile = FileGenerator.generate(f -> f.fileName("accepted.pdf"));
        final var document = storageHelper.store(documentGenerator.generate(
                d -> d.correlationId(correlationId).locked(true).docType(DocumentType.AUDIT_PROOF).files(List.of(acceptedFile))));
        final List<DocumentReset> resets = List.of(new DocumentReset(DocumentType.AUDIT_PROOF, List.of("rejected.pdf")));

        assertDoesNotThrow(() -> handlerUnderTest.process(correlationId, resets));

        final var resetDoc = documentRepository.findById(document.getId()).orElseThrow();
        assertThat(resetDoc.isLocked()).isFalse();
        assertThat(resetDoc.getFiles()).extracting(File::getFileName).containsExactly("accepted.pdf");
        verify(processExternalDocumentsPort, never()).deleteFile(any(), any(), any(), any());
        verify(publishTransactionalEventsPort, never()).sendFileDeletedEvent(any(), anyBoolean());
    }

    @Test
    void whenDocumentsOfOtherTypesAndCorrelationIdExist_thenResetOnlyRequestedDocument() {
        // Given
        final String correlationId = UUID.randomUUID().toString();
        final File file1 = FileGenerator.generate();
        final File file2 = FileGenerator.generate();
        final File file3 = FileGenerator.generate();
        final var document = storageHelper.store(documentGenerator.generate(
            d -> d.correlationId(correlationId).locked(true).docType(DocumentType.INVOICE).files(List.of(file1))));
        final var documentWrongType = storageHelper.store(documentGenerator.generate(
            d -> d.correlationId(correlationId).locked(true).docType(DocumentType.TEST_REPORT).files(List.of(file2))));
        final var documentWrongCorrelationId = storageHelper.store(documentGenerator.generate(
                d -> d.correlationId("other").locked(true).docType(DocumentType.INVOICE).files(List.of(file3))));

        handlerUnderTest.process(correlationId, List.of(new DocumentReset(DocumentType.INVOICE, null)));

        final var resetDoc1 = documentRepository.findById(document.getId()).orElseThrow();
        final var unaffectedDoc2 = documentRepository.findById(documentWrongType.getId()).orElseThrow();
        final var unaffectedDoc3 = documentRepository.findById(documentWrongCorrelationId.getId()).orElseThrow();
        assertThat(resetDoc1.isLocked()).isFalse();
        assertThat(resetDoc1.getFiles()).isEmpty();
        assertThat(unaffectedDoc2.isLocked()).isTrue();
        assertThat(unaffectedDoc2.getFiles()).hasSize(1);
        assertThat(unaffectedDoc3.isLocked()).isTrue();
        assertThat(unaffectedDoc3.getFiles()).hasSize(1);
        verify(processExternalDocumentsPort, times(1)).deleteFile(any(), any(), any(), any());
    }

    @Test
    void givenDocumentWithTwoFiles_whenFullReset_thenPublishFileDeletedEventPerFileAndFlagOnlyFinalDeletionAsLastFile() {
        final String correlationId = UUID.randomUUID().toString();
        final File fileA = FileGenerator.generate();
        final File fileB = FileGenerator.generate();
        storageHelper.store(documentGenerator.generate(
                d -> d.correlationId(correlationId).locked(true).docType(DocumentType.INVOICE).files(List.of(fileA, fileB))));

        handlerUnderTest.process(correlationId, List.of(new DocumentReset(DocumentType.INVOICE, null)));

        final var fileCaptor = ArgumentCaptor.forClass(File.class);
        final var wasLastFileOfDocumentCaptor = ArgumentCaptor.forClass(Boolean.class);
        verify(publishTransactionalEventsPort, times(2)).sendFileDeletedEvent(fileCaptor.capture(), wasLastFileOfDocumentCaptor.capture());
        assertThat(fileCaptor.getAllValues()).extracting(File::getId).containsExactlyInAnyOrder(fileA.getId(), fileB.getId());
        assertThat(wasLastFileOfDocumentCaptor.getAllValues()).containsExactly(false, true);
    }

    @Test
    void whenNoDocumentsExistForCorrelationId_thenDoNothing() {
        final String nonExistentCorrelationId = UUID.randomUUID().toString();

        handlerUnderTest.process(nonExistentCorrelationId, List.of(new DocumentReset(DocumentType.INVOICE, null)));

        final List<Document> documents = documentRepository.findAll();
        assertThat(documents).noneMatch(doc -> doc.getCorrelationId().equals(nonExistentCorrelationId));
    }

    @Test
    void whenNoDocumentsMatchDocumentTypes_thenDoNothing() {

        final String correlationId = UUID.randomUUID().toString();
        final File file = FileGenerator.generate();
        final var document = storageHelper.store(documentGenerator.generate(
            d -> d.correlationId(correlationId).locked(true).docType(DocumentType.INVOICE).files(List.of(file))));

        handlerUnderTest.process(correlationId, List.of(new DocumentReset(DocumentType.TEST_REPORT, null)));

        final Optional<Document> unaffectedDoc = documentRepository.findById(document.getId());
        assertThat(unaffectedDoc).isPresent();
        assertThat(unaffectedDoc.get().isLocked()).isTrue();
        assertThat(unaffectedDoc.get().getFiles()).hasSize(1);
    }

    @Test
    void whenCorrelationIdIsNull_thenThrowConstraintViolationException() {
        final var documentResets = List.of(new DocumentReset(DocumentType.INVOICE, null));
        assertThrows(ConstraintViolationException.class,
                () -> handlerUnderTest.process(null, documentResets));
    }

    @Test
    void whenDocumentResetsIsNull_thenThrowConstraintViolationException() {
        assertThrows(ConstraintViolationException.class,
                () -> handlerUnderTest.process("correlationId", null));
    }

    @Test
    void whenDocumentResetsIsEmpty_thenThrowConstraintViolationException() {
        final List<DocumentReset> emptyList = List.of();
        assertThrows(ConstraintViolationException.class,
                () -> handlerUnderTest.process("correlationId", emptyList));
    }
}
