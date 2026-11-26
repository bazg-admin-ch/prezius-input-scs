package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.event.application.auditstarted.PreziusAuditStartedEvent;
import ch.admin.bazg.prezius.input.application.ports.in.AddDocumentsForExistingContextUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
class PreziusAuditStartedEventAdapter {

    private final AddDocumentsForExistingContextUseCase addDocumentsForExistingContextUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusAuditStartedEvent event) {
        final String auditCaseId = event.getReferences().getAuditStartedReference().getAuditCaseId();
        final String businessPartnerId = event.getReferences().getBusinessPartnerReference().getBusinessPartnerId();

        addDocumentsForExistingContextUseCase.process(new AddDocumentsForExistingContextUseCase.Input(
                DocumentSource.AUDIT_CASE,
                auditCaseId,
                ControlOffice.ZEMK,
                businessPartnerId,
                null,
                Set.of(DocumentType.AUDIT_REPORT)
        ));
        log.info("Triggered AddDocumentsForExistingContextUseCase for audit case {}", auditCaseId);
    }
}
