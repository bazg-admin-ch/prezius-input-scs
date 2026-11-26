package ch.admin.bazg.prezius.input.adapter.out.jpa;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.DeleteDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.StoreDocumentPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
class DocumentJpaAdapter implements GetDocumentsPort, DeleteDocumentsPort, StoreDocumentPort {

    private final DocumentRepository documentRepository;

    @Override
    @TransactionalReadReplica
    public List<Document> getAllByCorrelationId(final String positionId) {
        return this.documentRepository.findAllByCorrelationIdOrderByDisplayOrderAsc(positionId);
    }

    @Override
    @TransactionalReadReplica
    public List<Document> getAllByCorrelationIdAndTypes(final String correlationId, final List<DocumentType> documentTypes) {
        return this.documentRepository.findAllByCorrelationIdAndDocTypeIn(correlationId, documentTypes);
    }

    @Override
    @TransactionalReadReplica
    public Optional<Document> getByCorrelationIdAndType(final String correlationId, final DocumentType documentType) {
        return documentRepository.getDocumentByCorrelationIdAndDocType(correlationId, documentType);
    }

    @Override
    @TransactionalReadReplica
    public Optional<Document> findById(final UUID documentId) {
        return documentRepository.findById(documentId);
    }

    @Override
    public void deleteAllByCorrelationId(final String positionId) {
        this.documentRepository.deleteAllByCorrelationId(positionId);
    }

    @Override
    public void deleteById(final UUID documentId) {
        this.documentRepository.deleteById(documentId);
    }

    @Override
    public void storeAll(final List<Document> documents) {
        documentRepository.saveAll(documents);
    }
}
