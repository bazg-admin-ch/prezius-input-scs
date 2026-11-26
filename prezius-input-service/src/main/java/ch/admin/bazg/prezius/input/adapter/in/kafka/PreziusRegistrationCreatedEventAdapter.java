package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
class PreziusRegistrationCreatedEventAdapter {

    private final CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusRegistrationCreatedEvent event) {
        final var registrationRef = event.getReferences().getRegistrationReference();

        final String registrationId = registrationRef.getRegistrationId();
        final String businessPartnerId = registrationRef.getBusinessPartnerId();

        createContextAndDocumentsUseCase.process(new CreateContextAndDocumentsUseCase.Input(
                DocumentSource.REGISTRATION,
                registrationId,
                ControlOffice.ZEMK,
                businessPartnerId,
                null,
                Set.of(DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS)
        ));
        log.info("Triggered CreateContextAndDocumentsUseCase for registration {}", registrationId);
    }
}
