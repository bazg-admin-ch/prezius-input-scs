package ch.admin.bazg.prezius.input.application.ports.in.query;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;


import java.util.List;

public interface GetFilesCountQuery {

    int getByCorrelationId(String correlationId, List<DocumentType> documentTypes);
}
