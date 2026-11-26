package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.testenvironment.ITBase;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ConfirmContextHandlerIT extends ITBase {

    private final ConfirmContextHandler handlerUnderTest;
    private final DocumentGenerator documentGenerator = new DocumentGenerator();

    @MockitoBean
    private ProcessExternalDocumentsPort processExternalDocumentsPort;

    @Test
    void whenDocumentsExist_thenConfirmContextInCharteraAndLockAllDocuments() {
        final String correlationId = UUID.randomUUID().toString();
        final var document1 = storageHelper.store(documentGenerator.generate(
                d -> d.correlationId(correlationId).locked(false).docType(DocumentType.INVOICE)));
        final var document2 = storageHelper.store(documentGenerator.generate(
                d -> d.correlationId(correlationId).locked(false).docType(DocumentType.TEST_REPORT)));

        handlerUnderTest.process(correlationId);

        verify(processExternalDocumentsPort).confirmContext(correlationId, document1.getBusinessPartnerId());
        final Optional<Document> lockedDoc1 = documentRepository.findById(document1.getId());
        final Optional<Document> lockedDoc2 = documentRepository.findById(document2.getId());
        assertThat(lockedDoc1).isPresent();
        assertThat(lockedDoc1.get().isLocked()).isTrue();
        assertThat(lockedDoc2).isPresent();
        assertThat(lockedDoc2.get().isLocked()).isTrue();
    }

    @Test
    void whenNoDocumentsExist_thenDoNotConfirmContext() {
        final String correlationId = UUID.randomUUID().toString();

        handlerUnderTest.process(correlationId);

        verify(processExternalDocumentsPort, never()).confirmContext(any(), any());
        assertThat(documentRepository.findAll()).noneMatch(doc -> doc.getCorrelationId().equals(correlationId));
    }

    @Test
    void whenDocumentsAlreadyLocked_thenConfirmContextAndKeepThemLocked() {
        final String correlationId = UUID.randomUUID().toString();
        final Document alreadyLockedDoc = storageHelper.store(documentGenerator.generate(d ->
                d.correlationId(correlationId).locked(true).docType(DocumentType.INVOICE)));

        handlerUnderTest.process(correlationId);

        verify(processExternalDocumentsPort).confirmContext(correlationId, alreadyLockedDoc.getBusinessPartnerId());
        final Optional<Document> doc = documentRepository.findById(alreadyLockedDoc.getId());
        assertThat(doc).isPresent();
        assertThat(doc.get().isLocked()).isTrue();
    }

    @Test
    void whenDocumentsExistForMultipleCorrelationIds_thenOnlyLockDocumentsForGivenCorrelationId() {
        final String correlationId1 = UUID.randomUUID().toString();
        final String correlationId2 = UUID.randomUUID().toString();
        final Document doc1 = storageHelper.store(documentGenerator.generate(d ->
                d.correlationId(correlationId1).locked(false).docType(DocumentType.INVOICE)));
        final Document doc2 = storageHelper.store(documentGenerator.generate(d ->
                d.correlationId(correlationId2).locked(false).docType(DocumentType.TEST_REPORT)));

        handlerUnderTest.process(correlationId1);

        final Optional<Document> lockedDoc = documentRepository.findById(doc1.getId());
        final Optional<Document> unaffectedDoc = documentRepository.findById(doc2.getId());
        assertThat(lockedDoc).isPresent();
        assertThat(lockedDoc.get().isLocked()).isTrue();
        assertThat(unaffectedDoc).isPresent();
        assertThat(unaffectedDoc.get().isLocked()).isFalse();
    }
}
