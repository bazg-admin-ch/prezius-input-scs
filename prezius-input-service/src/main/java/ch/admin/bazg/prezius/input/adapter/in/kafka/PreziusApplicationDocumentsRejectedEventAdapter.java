package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDocumentsRejectedEvent;
import ch.admin.bazg.prezius.input.application.ports.in.ResetDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.ResetDocumentsUseCase.DocumentReset;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
class PreziusApplicationDocumentsRejectedEventAdapter {

    private final ResetDocumentsUseCase resetDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusApplicationDocumentsRejectedEvent event) {
        final String correlationId = event.getReferences().getApplicationReference().getApplicationId();
        final List<DocumentReset> documentResets = event.getPayload().getRejectedDocuments()
                                                        .stream()
                                                        .map(rejectedDocument -> new DocumentReset(
                                                                DocumentType.valueOf(rejectedDocument.getDocumentType()),
                                                                rejectedDocument.getFileNames()))
                                                        .toList();

        resetDocumentsUseCase.process(correlationId, documentResets);
    }
}

