package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.event.registration.auditdocumentsrequested.PreziusAuditDocumentsRequestedEvent;
import ch.admin.bazg.prezius.event.registration.auditdocumentsrequested.RejectedDocument;
import ch.admin.bazg.prezius.input.application.ports.in.ResetDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.ResetDocumentsUseCase.DocumentReset;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
class PreziusAuditDocumentsRequestedEventAdapter {

    private final ResetDocumentsUseCase resetDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusAuditDocumentsRequestedEvent event) {
        final String auditCaseId = event.getReferences().getAuditCaseReference().getAuditCaseId();

        resetDocumentsUseCase.process(auditCaseId, toDocumentResets(event.getPayload().getRejectedDocuments()));
        log.info("Triggered ResetDocumentsUseCase for audit case {}", auditCaseId);
    }

    private static List<DocumentReset> toDocumentResets(final List<RejectedDocument> rejectedDocuments) {
        return rejectedDocuments.stream()
                .map(rejected -> new DocumentReset(DocumentType.valueOf(rejected.getDocumentType()), rejected.getFileNames()))
                .toList();
    }
}
