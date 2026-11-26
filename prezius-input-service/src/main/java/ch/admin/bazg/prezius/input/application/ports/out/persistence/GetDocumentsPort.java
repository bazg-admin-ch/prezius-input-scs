package ch.admin.bazg.prezius.input.application.ports.out.persistence;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.domain.Document;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetDocumentsPort {

    List<Document> getAllByCorrelationId(String positionId);

    List<Document> getAllByCorrelationIdAndTypes(String correlationId, List<DocumentType> documentTypes);

    Optional<Document> getByCorrelationIdAndType(String correlationId, DocumentType documentType);

    Optional<Document> findById(UUID documentId);
}
