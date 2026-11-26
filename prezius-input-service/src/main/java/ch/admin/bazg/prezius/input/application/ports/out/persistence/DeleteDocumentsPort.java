package ch.admin.bazg.prezius.input.application.ports.out.persistence;

import java.util.UUID;

public interface DeleteDocumentsPort {

    void deleteAllByCorrelationId(String positionId);

    void deleteById(UUID documentId);
}
