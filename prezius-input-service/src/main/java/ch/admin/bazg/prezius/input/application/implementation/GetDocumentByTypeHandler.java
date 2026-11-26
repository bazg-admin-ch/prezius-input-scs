package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.query.GetDocumentByTypeQuery;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.exception.DocumentNotFoundException;
import ch.admin.bazg.prezius.input.application.services.DocumentAccessibilityService;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
@TransactionalReadReplica
class GetDocumentByTypeHandler implements GetDocumentByTypeQuery {

    private final GetDocumentsPort getDocumentsPort;
    private final DocumentAccessibilityService documentAccessibilityService;

    @Override
    public Document get(final String correlationId, final DocumentType documentType, final AuthorizationInfo authorizationInfo) {
        final Document retrievedDocument = getDocumentsPort.getByCorrelationIdAndType(correlationId, documentType)
                .orElseThrow(() -> new DocumentNotFoundException(correlationId, documentType));
        this.documentAccessibilityService.validatedAccessibility(retrievedDocument, authorizationInfo);

        return retrievedDocument;
    }
}
