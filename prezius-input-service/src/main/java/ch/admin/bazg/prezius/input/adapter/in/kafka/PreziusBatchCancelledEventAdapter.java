package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.input.application.ports.in.DeleteContextAndDocumentsUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
class PreziusBatchCancelledEventAdapter {

    private final DeleteContextAndDocumentsUseCase deleteContextAndDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(PreziusBatchCancelledEvent event) {
        log.info("Processing PreziusBatchCancelledEvent: {}.", event.getIdentity().getId());
        final String positionId = event.getReferences().getBatchReference().getBatchId();
        deleteContextAndDocumentsUseCase.process(positionId);
    }

}
