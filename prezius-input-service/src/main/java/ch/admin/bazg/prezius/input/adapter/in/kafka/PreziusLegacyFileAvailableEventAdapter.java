package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusLegacyFileAvailableEvent;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.UploadLegacyFileUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class PreziusLegacyFileAvailableEventAdapter {

    private final UploadLegacyFileUseCase uploadLegacyFileUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusLegacyFileAvailableEvent event) {
        final UploadLegacyFileUseCase.Input input = UploadLegacyFileUseCase.Input.builder()
                                                                                 .documentType(DocumentType.valueOf(event.getPayload().getDocumentType().name()))
                                                                                 .correlationId(event.getReferences().getCorrelationReference().getCorrelationId())
                                                                                 .legacyFileObjectKey(event.getPayload().getLegacyFileObjectKey())
                                                                                 .build();
        uploadLegacyFileUseCase.process(input);
    }
}
