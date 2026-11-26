package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.ConfirmContextUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.StoreDocumentPort;
import ch.admin.bazg.prezius.input.domain.Document;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Component
@Transactional
@Slf4j
class ConfirmContextHandler implements ConfirmContextUseCase {

    private final ProcessExternalDocumentsPort processExternalDocumentsPort;
    private final GetDocumentsPort getDocumentsPort;
    private final StoreDocumentPort storeDocumentPort;

    @Override
    public void process(final String correlationId) {
        final List<Document> documents = getDocumentsPort.getAllByCorrelationId(correlationId);
        if (documents.isEmpty()) {
            log.info("Did not confirm context for correlationId {} because documents are empty", correlationId);
            return;
        }
        final String businessPartnerId = documents.getFirst().getBusinessPartnerId();

        processExternalDocumentsPort.confirmContext(correlationId, businessPartnerId);

        documents.forEach(Document::lock);
        storeDocumentPort.storeAll(documents);
        this.logSuccess(correlationId, documents);
    }

    private void logSuccess(final String correlationId, final List<Document> documents) {
        final List<DocumentType> documentTypes = documents.stream().map(Document::getDocType).toList();
        log.info("Confirmed context for correlationId {} and documents with types {}", correlationId, documentTypes);
    }
}
