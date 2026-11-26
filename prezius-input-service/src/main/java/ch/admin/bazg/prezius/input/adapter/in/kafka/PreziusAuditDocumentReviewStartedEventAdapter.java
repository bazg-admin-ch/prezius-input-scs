package ch.admin.bazg.prezius.input.adapter.in.kafka;


import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.event.application.documentreview.PreziusAuditDocumentReviewStartedEvent;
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
class PreziusAuditDocumentReviewStartedEventAdapter {

    private final CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusAuditDocumentReviewStartedEvent event) {
        final String auditCaseId = event.getReferences().getAuditDocumentReviewStartedReference().getAuditCaseId();
        final String businessPartnerId = event.getReferences().getBusinessPartnerReference().getBusinessPartnerId();

        createContextAndDocumentsUseCase.process(new CreateContextAndDocumentsUseCase.Input(
                DocumentSource.AUDIT_CASE,
                auditCaseId,
                ControlOffice.ZEMK,
                businessPartnerId,
                null,
                Set.of(DocumentType.AUDIT_PROOF)
        ));
        log.info("Triggered CreateContextAndDocumentsUseCase for audit case {}", auditCaseId);
    }
}
