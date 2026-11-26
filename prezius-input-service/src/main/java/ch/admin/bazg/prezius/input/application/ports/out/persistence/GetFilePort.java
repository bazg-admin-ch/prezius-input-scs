package ch.admin.bazg.prezius.input.application.ports.out.persistence;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.domain.File;

import java.util.Optional;
import java.util.UUID;

public interface GetFilePort {
    Optional<File> findById(UUID fileId);

    Optional<File> getLastByDocument(String correlationId, DocumentType documentType);
}
