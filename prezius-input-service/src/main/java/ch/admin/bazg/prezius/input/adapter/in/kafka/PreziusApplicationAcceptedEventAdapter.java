package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.event.application.accepted.v1.PreziusApplicationAcceptedEvent;
import ch.admin.bazg.prezius.input.application.ports.in.AddDocumentsForExistingContextUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
class PreziusApplicationAcceptedEventAdapter {

    private final AddDocumentsForExistingContextUseCase addDocumentsForExistingContextUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusApplicationAcceptedEvent event) {
        final var applicationRef = event.getReferences().getApplicationReference();
        final String applicationId = applicationRef.getApplicationId();
        final String businessPartnerId = event.getReferences().getBusinessPartnerReference().getBusinessPartnerId();

        final var documentTypes = PreziusApplicationCreatedEventAdapter.toDocumentTypes(event.getPayload().getRequiredApprovalDocumentTypes());
        if (documentTypes.isEmpty()) {
            log.info("Ignoring PreziusApplicationAcceptedEvent without approval documents for application {}", applicationId);
            return;
        }

        addDocumentsForExistingContextUseCase.process(new AddDocumentsForExistingContextUseCase.Input(
                DocumentSource.REGISTRATION_APPLICATION,
                applicationId,
                ControlOffice.ZEMK,
                businessPartnerId,
                null,
                documentTypes
        ));
        log.info("Triggered AddDocumentsForExistingContextUseCase for application {} with document types {}", applicationId, documentTypes);
    }
}
