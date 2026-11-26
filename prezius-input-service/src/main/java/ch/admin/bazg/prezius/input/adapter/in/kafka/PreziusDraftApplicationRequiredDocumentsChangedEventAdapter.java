package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.draftrequireddocumentschanged.v1.PreziusDraftApplicationRequiredDocumentsChangedEvent;
import ch.admin.bazg.prezius.input.application.ports.in.SynchronizeRequiredDocumentsUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class PreziusDraftApplicationRequiredDocumentsChangedEventAdapter {

    private final SynchronizeRequiredDocumentsUseCase synchronizeRequiredDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusDraftApplicationRequiredDocumentsChangedEvent event) {
        synchronizeRequiredDocumentsUseCase.process(new SynchronizeRequiredDocumentsUseCase.Input(
                event.getReferences().getApplicationReference().getApplicationId(),
                event.getReferences().getBusinessPartnerReference().getBusinessPartnerId(),
                PreziusApplicationCreatedEventAdapter.toDocumentTypes(event.getPayload().getRequiredSubmissionDocumentTypes())
        ));
    }
}
