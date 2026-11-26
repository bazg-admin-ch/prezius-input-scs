package ch.admin.bazg.prezius.input.adapter.out.jpa;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.domain.File;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FileRepository extends JpaRepository<File, UUID> {

    int countByDocument_CorrelationIdAndDocument_DocTypeIn(String correlationId, List<DocumentType> documentTypes);

    Optional<File> findTopByDocument_CorrelationIdAndDocument_DocTypeOrderByCreatedAtDesc(String correlationId, DocumentType documentType);
}
