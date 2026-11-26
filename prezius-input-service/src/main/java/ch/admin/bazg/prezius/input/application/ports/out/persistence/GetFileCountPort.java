package ch.admin.bazg.prezius.input.application.ports.out.persistence;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;


import java.util.List;

public interface GetFileCountPort {
    int getFileCount(String correlationId, List<DocumentType> documentTypes);
}
