package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.PreziusApplicationDeletedEvent;
import ch.admin.bazg.prezius.input.application.ports.in.DeleteContextAndDocumentsUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
@RequiredArgsConstructor
@Slf4j
class PreziusApplicationDeletedEventAdapter {

    private final DeleteContextAndDocumentsUseCase deleteContextAndDocumentsUseCase;

    @IdempotentMessageHandler
    public void process(final PreziusApplicationDeletedEvent event) {
        final String applicationId = event.getReferences().getApplicationReference().getApplicationId();
        log.info("Processing PreziusApplicationDeletedEvent for applicationId: {}", applicationId);

        deleteContextAndDocumentsUseCase.process(applicationId);
    }
}
