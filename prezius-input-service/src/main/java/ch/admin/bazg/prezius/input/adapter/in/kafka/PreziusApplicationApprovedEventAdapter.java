package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.PreziusApplicationApprovedEvent;
import ch.admin.bazg.prezius.input.application.ports.in.ConfirmContextUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
class PreziusApplicationApprovedEventAdapter {

    private final ConfirmContextUseCase confirmContextUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusApplicationApprovedEvent event) {
        final String applicationId = event.getReferences().getApplicationApprovedReference().getApplicationId();

        confirmContextUseCase.process(applicationId);
        log.info("Triggered ConfirmContextUseCase for application {}", applicationId);
    }
}
