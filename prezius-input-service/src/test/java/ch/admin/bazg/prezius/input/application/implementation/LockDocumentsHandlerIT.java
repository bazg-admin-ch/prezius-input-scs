package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class LockDocumentsHandlerIT extends ITBase {

    private final LockDocumentsHandler handlerUnderTest;
    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @Test
    void whenDocumentsExistForCorrelationId_thenLockAllDocuments() {
        // Given
        final String correlationId = UUID.randomUUID().toString();
        final var document1 = storageHelper.store(documentGenerator.generate(
            d -> d.correlationId(correlationId).locked(false).docType(DocumentType.INVOICE)));
        final var document2 = storageHelper.store(documentGenerator.generate(
            d -> d.correlationId(correlationId).locked(false).docType(DocumentType.TEST_REPORT)));

        // When
        handlerUnderTest.process(correlationId);

        // Then
        final Optional<Document> lockedDoc1 = documentRepository.findById(document1.getId());
        final Optional<Document> lockedDoc2 = documentRepository.findById(document2.getId());

        assertThat(lockedDoc1).isPresent();
        assertThat(lockedDoc1.get().isLocked()).isTrue();

        assertThat(lockedDoc2).isPresent();
        assertThat(lockedDoc2.get().isLocked()).isTrue();
    }

    @Test
    void whenNoDocumentsExistForCorrelationId_thenDoNothing() {
        // Given
        final String nonExistentCorrelationId = UUID.randomUUID().toString();

        // When - should not throw exception
        handlerUnderTest.process(nonExistentCorrelationId);

        // Then
        final List<Document> documents = documentRepository.findAll();
        assertThat(documents).noneMatch(doc -> doc.getCorrelationId().equals(nonExistentCorrelationId));
    }

    @Test
    void whenDocumentsAlreadyLocked_thenKeepThemLocked() {
        // Given
        final String correlationId = UUID.randomUUID().toString();
        final Document alreadyLockedDoc = storageHelper.store(documentGenerator.generate(d ->
            d.correlationId(correlationId).locked(true).docType(DocumentType.INVOICE)));

        // When
        handlerUnderTest.process(correlationId);

        // Then
        final Optional<Document> doc = documentRepository.findById(alreadyLockedDoc.getId());
        assertThat(doc).isPresent();
        assertThat(doc.get().isLocked()).isTrue();
    }

    @Test
    void whenMixOfLockedAndUnlockedDocuments_thenLockAllDocuments() {
        // Given
        final String correlationId = UUID.randomUUID().toString();
        final Document lockedDoc = storageHelper.store(documentGenerator.generate(d ->
            d.correlationId(correlationId).locked(true).docType(DocumentType.INVOICE)));
        final Document unlockedDoc = storageHelper.store(documentGenerator.generate(d ->
            d.correlationId(correlationId).locked(false).docType(DocumentType.TEST_REPORT)));

        // When
        handlerUnderTest.process(correlationId);

        // Then
        final Optional<Document> doc1 = documentRepository.findById(lockedDoc.getId());
        final Optional<Document> doc2 = documentRepository.findById(unlockedDoc.getId());

        assertThat(doc1).isPresent();
        assertThat(doc1.get().isLocked()).isTrue();

        assertThat(doc2).isPresent();
        assertThat(doc2.get().isLocked()).isTrue();
    }

    @Test
    void whenLockingDocuments_thenDoNotAffectDocumentsWithDifferentCorrelationId() {
        // Given
        final String correlationId1 = UUID.randomUUID().toString();
        final String correlationId2 = UUID.randomUUID().toString();

        final Document doc1 = storageHelper.store(documentGenerator.generate(d ->
            d.correlationId(correlationId1).locked(false).docType(DocumentType.INVOICE)));
        final Document doc2 = storageHelper.store(documentGenerator.generate(d ->
            d.correlationId(correlationId2).locked(false).docType(DocumentType.TEST_REPORT)));

        // When - lock only documents for correlationId1
        handlerUnderTest.process(correlationId1);

        // Then
        final Optional<Document> lockedDoc = documentRepository.findById(doc1.getId());
        final Optional<Document> unaffectedDoc = documentRepository.findById(doc2.getId());

        assertThat(lockedDoc).isPresent();
        assertThat(lockedDoc.get().isLocked()).isTrue();

        assertThat(unaffectedDoc).isPresent();
        assertThat(unaffectedDoc.get().isLocked()).isFalse();
    }
}
