package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.PreziusApplicationReadyForApprovalEvent;
import ch.admin.bazg.prezius.input.application.ports.in.LockDocumentsUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
class PreziusApplicationReadyForApprovalEventAdapter {

    private final LockDocumentsUseCase lockDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusApplicationReadyForApprovalEvent event) {
        final String applicationId = event.getReferences().getApplicationReference().getApplicationId();
        log.info("Processing PreziusApplicationReadyForApprovalEvent for applicationId: {}", applicationId);

        lockDocumentsUseCase.process(applicationId);
    }
}
