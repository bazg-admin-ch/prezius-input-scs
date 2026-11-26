package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.input.application.ports.in.LockDocumentsUseCase;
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
class LockDocumentsHandler implements LockDocumentsUseCase {

    private final GetDocumentsPort getDocumentsPort;
    private final StoreDocumentPort storeDocumentPort;

    @Override
    public void process(final String correlationId) {
        log.info("Locking all documents for correlationId: {}", correlationId);

        final List<Document> documents = getDocumentsPort.getAllByCorrelationId(correlationId);

        if (documents.isEmpty()) {
            log.warn("No documents found for correlationId: {}", correlationId);
            return;
        }

        documents.forEach(Document::lock);

        storeDocumentPort.storeAll(documents);

        log.info("Locked {} document(s) for correlationId: {}", documents.size(), correlationId);
    }
}
