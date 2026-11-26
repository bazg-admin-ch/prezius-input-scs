package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import ch.admin.bazg.prezius.input.application.ports.in.query.GetDocumentsQuery;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.application.services.DocumentAccessibilityService;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Component
@TransactionalReadReplica
class GetDocumentsHandler implements GetDocumentsQuery {

    private final GetDocumentsPort getDocumentsPort;
    private final DocumentAccessibilityService documentAccessibilityService;

    @Override
    public List<Document> get(final String correlationId, final Map<String, AuthorizationInfo> authorizationMap) {
        return getDocumentsPort.getAllByCorrelationId(correlationId)
                               .stream()
                               .filter(document -> {
                                   final var authorizationInfo = authorizationMap.get(document.getDocType().getRole());
                                   return documentAccessibilityService.isAccessible(document, authorizationInfo);
                               })
                               .toList();
    }
}
