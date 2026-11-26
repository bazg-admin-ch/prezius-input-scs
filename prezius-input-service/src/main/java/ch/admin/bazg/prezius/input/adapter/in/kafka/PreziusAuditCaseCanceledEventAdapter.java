package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.PreziusAuditCaseCanceledEvent;
import ch.admin.bazg.prezius.input.application.ports.in.ConfirmContextUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
class PreziusAuditCaseCanceledEventAdapter {

    private final ConfirmContextUseCase confirmContextUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusAuditCaseCanceledEvent event) {
        final String auditCaseId = event.getReferences().getAuditCaseReference().getAuditCaseId();

        confirmContextUseCase.process(auditCaseId);
        log.info("Triggered ConfirmContextUseCase for audit case {}", auditCaseId);
    }
}
