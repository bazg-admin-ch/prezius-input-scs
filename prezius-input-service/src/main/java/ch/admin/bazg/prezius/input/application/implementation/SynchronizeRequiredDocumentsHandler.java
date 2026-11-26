package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.AddDocumentsForExistingContextUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.SynchronizeRequiredDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.application.services.DeleteDocumentsByTypeService;
import ch.admin.bazg.prezius.input.domain.Document;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Transactional
@RequiredArgsConstructor
@Component
class SynchronizeRequiredDocumentsHandler implements SynchronizeRequiredDocumentsUseCase {

    private final GetDocumentsPort getDocumentsPort;
    private final CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;
    private final AddDocumentsForExistingContextUseCase addDocumentsForExistingContextUseCase;
    private final DeleteDocumentsByTypeService deleteDocumentsByTypeService;

    @Override
    public void process(final Input input) {
        final String correlationId = input.correlationId();
        final Set<DocumentType> requiredDocumentTypes = input.requiredDocumentTypes();

        final List<Document> existingDocuments = getDocumentsPort.getAllByCorrelationId(correlationId);
        final Set<DocumentType> existingDocumentTypes = existingDocuments.stream()
                .map(Document::getDocType)
                .collect(Collectors.toSet());

        final Set<DocumentType> documentTypesToRemove = difference(existingDocumentTypes, requiredDocumentTypes);
        final Set<DocumentType> documentTypesToAdd = difference(requiredDocumentTypes, existingDocumentTypes);

        if (!documentTypesToRemove.isEmpty()) {
            deleteDocumentsByTypeService.deleteDocumentsWithoutFiles(correlationId, documentTypesToRemove);
        }

        if (!documentTypesToAdd.isEmpty()) {
            this.addDocuments(correlationId, input.businessPartnerId(), existingDocuments, documentTypesToAdd);
        }

        log.info("Added documents {} and removed documents {} for correlationId {}", documentTypesToAdd, documentTypesToRemove, correlationId);
    }

    private void addDocuments(
            final String correlationId,
            final String businessPartnerId,
            final List<Document> existingDocuments,
            final Set<DocumentType> documentTypesToAdd
            ) {
        if (existingDocuments.isEmpty()) {
            createContextAndDocumentsUseCase.process(new CreateContextAndDocumentsUseCase.Input(
                    DocumentSource.REGISTRATION_APPLICATION, correlationId, ControlOffice.ZEMK, businessPartnerId, null, documentTypesToAdd));
        } else {
            addDocumentsForExistingContextUseCase.process(new AddDocumentsForExistingContextUseCase.Input(
                    DocumentSource.REGISTRATION_APPLICATION, correlationId, ControlOffice.ZEMK, businessPartnerId, null, documentTypesToAdd));
        }
    }

    private static Set<DocumentType> difference(final Set<DocumentType> source, final Set<DocumentType> toExclude) {
        return source.stream()
                .filter(documentType -> !toExclude.contains(documentType))
                .collect(Collectors.toSet());
    }
}
