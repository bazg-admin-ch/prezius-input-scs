package ch.admin.bazg.prezius.input.adapter.out.jpa;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.domain.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    Optional<Document> getDocumentByCorrelationIdAndDocType(String correlationId, DocumentType documentType);

    @Query(value = "SELECT * FROM document WHERE correlation_id = :correlationId ORDER BY display_order NULLS LAST", nativeQuery = true)
    List<Document> findAllByCorrelationIdOrderByDisplayOrderAsc(@Param("correlationId") String correlationId);

    List<Document> findAllByCorrelationIdAndDocTypeIn(String correlationId, List<DocumentType> documentTypes);

    void deleteAllByCorrelationId(String correlationId);

}
