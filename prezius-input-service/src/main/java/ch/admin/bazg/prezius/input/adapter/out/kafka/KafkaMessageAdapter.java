package ch.admin.bazg.prezius.input.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusFileDeletedEvent;
import ch.admin.bazg.prezius.PreziusFileUploadedEvent;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!mock-messagesender")
@Slf4j
@RequiredArgsConstructor
class KafkaMessageAdapter implements PublishTransactionalEventsPort {
    private static final String LOG_MESSAGE = "Sent {}: {}.";

    private final TransactionalOutbox outbox;

    @Override
    public void sendFileUploadedEvent(final File file, final boolean publishForBusinessPartner) {
        final boolean isInvoice = DocumentType.INVOICE.equals(file.getDocument().getDocType());
        final PreziusFileUploadedEvent event = PreziusFileUploadedEventBuilder.create()
                                                                              .idempotenceId(file.getId().toString()) // a file is only created once, the ID can be used here
                                                                              .documentId(file.getDocument().getId())
                                                                              .documentType(file.getDocument().getDocType())
                                                                              .documentSource(file.getDocument().getDocumentSource())
                                                                              .fileId(file.getId())
                                                                              .fileName(file.getFileName())
                                                                              .isInvoice(isInvoice)
                                                                              .publishForBusinessPartner(publishForBusinessPartner)
                                                                              .correlationId(file.getDocument().getCorrelationId())
                                                                              .businessPartnerId(file.getDocument().getBusinessPartnerId())
                                                                              .build();

        outbox.sendMessage(event, PreziusFileUploadedEventBuilder.TOPIC_NAME);

        log.info(LOG_MESSAGE, PreziusFileUploadedEventBuilder.TOPIC_NAME, file.getId());
    }

    @Override
    public void sendFileDeletedEvent(final File file, final boolean wasLastFileOfDocument) {
        final PreziusFileDeletedEvent event = PreziusFileDeletedEventBuilder.create()
                                                                            .idempotenceId(file.getId().toString())
                                                                            .documentId(file.getDocument().getId())
                                                                            .fileId(file.getId())
                                                                            .fileName(file.getFileName())
                                                                            .correlationId(file.getDocument().getCorrelationId())
                                                                            .documentType(file.getDocument().getDocType().name())
                                                                            .wasLastFileOfDocument(wasLastFileOfDocument)
                                                                            .build();

        outbox.sendMessage(event, PreziusFileDeletedEventBuilder.TOPIC_NAME);

        log.info(LOG_MESSAGE, PreziusFileDeletedEventBuilder.TOPIC_NAME, file.getId());
    }
}
