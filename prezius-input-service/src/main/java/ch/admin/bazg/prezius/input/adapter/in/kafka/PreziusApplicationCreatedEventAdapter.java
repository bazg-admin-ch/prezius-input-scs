package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.event.application.ApplicationType;
import ch.admin.bazg.prezius.event.application.PreziusApplicationCreatedEvent;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
class PreziusApplicationCreatedEventAdapter {

    private final CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusApplicationCreatedEvent event) {
        final var applicationRef = event.getReferences().getApplicationReference();
        final String applicationId = applicationRef.getApplicationId();
        final String businessPartnerId = event.getReferences().getBusinessPartnerReference().getBusinessPartnerId();

        if (applicationRef.getApplicationType() == ApplicationType.DELETION) {
            log.info("Ignoring PreziusApplicationCreatedEvent for DELETION application {}", applicationId);
            return;
        }

        final Set<DocumentType> documentTypes = toDocumentTypes(event.getPayload().getRequiredDocumentTypes());
        if (documentTypes.isEmpty()) {
            log.info("Ignoring PreziusApplicationCreatedEvent without required documents for application {}", applicationId);
            return;
        }

        createContextAndDocumentsUseCase.process(new CreateContextAndDocumentsUseCase.Input(
                DocumentSource.REGISTRATION_APPLICATION,
                applicationId,
                ControlOffice.ZEMK,
                businessPartnerId,
                null,
                documentTypes
        ));
        log.info("Triggered CreateContextAndDocumentsUseCase for application {} with document types {}", applicationId, documentTypes);
    }

    static Set<DocumentType> toDocumentTypes(final List<String> documentTypeNames) {
        return documentTypeNames.stream()
                .map(DocumentType::valueOf)
                .collect(Collectors.toSet());
    }
}
