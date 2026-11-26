package ch.admin.bazg.prezius.input.application.implementation;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.GetDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.RegistrationDocumentLockPort;
import ch.admin.bazg.prezius.input.application.ports.out.persistence.StoreDocumentPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.exception.RegistrationDocumentCreationInProgressException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Transactional
@RequiredArgsConstructor
@Component
class CreateContextAndDocumentsHandler implements CreateContextAndDocumentsUseCase {

    private final ProcessExternalDocumentsPort processExternalDocumentsPort;
    private final StoreDocumentPort storeDocumentPort;
    private final GetDocumentsPort getDocumentsPort;
    private final RegistrationDocumentLockPort registrationDocumentLockPort;

    /* we need to specify a dummy businessPartnerId because chartera input required one, even though they do not use it */
    private static final String EMPTY_BUSINESS_PARTNER_ID = "none";

    @Override
    public Output process(final Input input) {
        final List<Document> requestedDocuments = this.createDocuments(input);
        if (requestedDocuments.isEmpty()) {
            log.info("No external documents created for correlationId {} and documentSource {}", input.correlationId(), input.documentSource());
            return new Output(false);
        }
        final List<Document> documents = resolveMissingRegistrationDocuments(input, requestedDocuments);
        final String businessPartnerId = Optional.ofNullable(input.businessPartnerId()).orElse(EMPTY_BUSINESS_PARTNER_ID);
        if (documents.isEmpty()) {
            log.info("Registration documents already exist for correlationId {}", input.correlationId());
            return new Output(false);
        }

        processExternalDocumentsPort.createContext(input.documentSource().getContextTypeId(), input.correlationId(), businessPartnerId);
        documents.forEach(processExternalDocumentsPort::createDocument);
        storeDocumentPort.storeAll(documents);
        log.info("Created external documents for correlationId {} and documentSource {}", input.correlationId(), input.documentSource());
        return new Output(true);
    }

    private List<Document> resolveMissingRegistrationDocuments(final Input input, final List<Document> requestedDocuments) {
        if (input.documentSource() != DocumentSource.REGISTRATION) {
            return requestedDocuments;
        }
        if (!registrationDocumentLockPort.tryLock(input.correlationId())) {
            throw new RegistrationDocumentCreationInProgressException(input.correlationId());
        }
        final var requestedTypes = requestedDocuments.stream().map(Document::getDocType).toList();
        final var existingDocuments = getDocumentsPort.getAllByCorrelationIdAndTypes(input.correlationId(), requestedTypes);
        final var existingTypes = existingDocuments.stream().map(Document::getDocType).toList();
        return requestedDocuments.stream().filter(document -> !existingTypes.contains(document.getDocType())).toList();
    }

    private List<Document> createDocuments(final Input input) {
        final List<DocumentType> documentTypes = resolveDocumentTypes(input);
        return documentTypes.stream()
                .map(documentType -> this.createDocumentByType(input, documentType))
                .toList();
    }
    private List<DocumentType> resolveDocumentTypes(final Input input) {
        final Set<DocumentType> explicitDocumentTypes = input.documentTypes();
        if (explicitDocumentTypes != null) {
            return explicitDocumentTypes.stream()
                    .filter(documentType -> documentType.getCodeByTenant(input.controlOffice().getTenant()) != null)
                    .toList();
        }

        return DocumentType.getAllBySourceForCharteraInput(input.documentSource())
                .stream()
                .filter(documentType -> documentType.getCodeByTenant(input.controlOffice().getTenant()) != null)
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
