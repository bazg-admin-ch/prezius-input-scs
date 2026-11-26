package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.AddDocumentsForExistingContextUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.StoreDocumentPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.exception.DocumentContextNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Transactional
@RequiredArgsConstructor
@Component
class AddDocumentsForExistingContextHandler implements AddDocumentsForExistingContextUseCase {

    private final ProcessExternalDocumentsPort processExternalDocumentsPort;
    private final StoreDocumentPort storeDocumentPort;
    private final GetDocumentsPort getDocumentsPort;

    private static final String EMPTY_BUSINESS_PARTNER_ID = "none";

    @Override
    public void process(final Input input) {
        verifyContextExists(input);
        final List<Document> documents = createDocuments(input);
        if (documents.isEmpty()) {
            log.info("No additional external documents created for correlationId {}", input.correlationId());
            return;
        }

        documents.forEach(processExternalDocumentsPort::createDocument);
        storeDocumentPort.storeAll(documents);
        log.info("Added external documents for correlationId {}", input.correlationId());
    }

    private void verifyContextExists(final Input input) {
        if (input.documentSource() == DocumentSource.AUDIT_CASE
                && getDocumentsPort.getAllByCorrelationId(input.correlationId()).isEmpty()) {
            throw new DocumentContextNotFoundException(input.correlationId());
        }
    }

    private List<Document> createDocuments(final Input input) {
        return input.documentTypes().stream()
                .filter(documentType -> documentType.getCodeByTenant(input.controlOffice().getTenant()) != null)
                .map(documentType -> createDocumentByType(input, documentType))
                .toList();
    }

    private Document createDocumentByType(final Input input, final DocumentType documentType) {
        final String businessPartnerId = Optional.ofNullable(input.businessPartnerId())
                .orElse(EMPTY_BUSINESS_PARTNER_ID);
        return Document.createNew(
                input.correlationId(),
                businessPartnerId,
                input.intermediaryBusinessPartnerId(),
                input.controlOffice(),
                documentType,
                input.documentSource());
    }
}