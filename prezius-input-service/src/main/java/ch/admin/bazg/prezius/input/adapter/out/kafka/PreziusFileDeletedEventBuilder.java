package ch.admin.bazg.prezius.input.adapter.out.kafka;

import ch.admin.bazg.prezius.DocumentReference;
import ch.admin.bazg.prezius.FileDeletedReference;
import ch.admin.bazg.prezius.PreziusFileDeletedEvent;
import ch.admin.bazg.prezius.PreziusFileDeletedEventPayload;
import ch.admin.bazg.prezius.PreziusFileDeletedEventReferences;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventBuilder;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import lombok.Getter;

import java.util.UUID;

@Getter
@SuppressWarnings("java:S1170")
class PreziusFileDeletedEventBuilder extends AvroDomainEventBuilder<PreziusFileDeletedEventBuilder, PreziusFileDeletedEvent> {
    public static final String TOPIC_NAME = "prezius-file-deleted-event";
    private final String systemName = "PREZIUS";
    private final String serviceName = "prezius-input-scs";
    private final String eventName = "PreziusFileDeletedEvent";

    private UUID documentId;
    private UUID fileId;
    private String fileName;
    private String correlationId;
    private String documentType;
    private boolean wasLastFileOfDocument;

    private PreziusFileDeletedEventBuilder() {
        super(PreziusFileDeletedEvent::new);
    }

    public static PreziusFileDeletedEventBuilder create() {
        return new PreziusFileDeletedEventBuilder();
    }

    public PreziusFileDeletedEventBuilder documentId(final UUID documentId) {
        this.documentId = documentId;
        return this;
    }

    public PreziusFileDeletedEventBuilder fileName(final String fileName) {
        this.fileName = fileName;
        return this;
    }

    public PreziusFileDeletedEventBuilder fileId(final UUID fileId) {
        this.fileId = fileId;
        return this;
    }

    public PreziusFileDeletedEventBuilder correlationId(final String correlationId) {
        this.correlationId = correlationId;
        return this;
    }

    public PreziusFileDeletedEventBuilder documentType(final String documentType) {
        this.documentType = documentType;
        return this;
    }

    public PreziusFileDeletedEventBuilder wasLastFileOfDocument(final boolean wasLastFileOfDocument) {
        this.wasLastFileOfDocument = wasLastFileOfDocument;
        return this;
    }

    @Override
    protected PreziusFileDeletedEventBuilder self() {
        return this;
    }

    @Override
    public PreziusFileDeletedEvent build() {
        if (this.documentId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFileDeletedEvent.documentId");
        }
        if (this.fileId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFileDeletedEvent.fileId");
        }
        if (this.fileName == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFileUploadedEvent.fileName");
        }
        if (this.correlationId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFileDeletedEvent.correlationId");
        }

        final DocumentReference documentReference = DocumentReference.newBuilder()
                                                                     .setDocumentId(documentId.toString())
                                                                     .build();

        final FileDeletedReference fileDeletedReference = FileDeletedReference.newBuilder()
                                                                              .setFileId(fileId.toString())
                                                                              .setFileName(fileName)
                                                                              .build();

        final PreziusFileDeletedEventPayload payload = PreziusFileDeletedEventPayload
                .newBuilder()
                .setCorrelationId(correlationId)
                .setDocumentType(documentType)
                .setWasLastFileOfDocument(wasLastFileOfDocument)
                .build();

        final PreziusFileDeletedEventReferences references = PreziusFileDeletedEventReferences.newBuilder()
                                                                                              .setDocumentReference(documentReference)
                                                                                              .setFileDeletedReference(fileDeletedReference)
                                                                                              .build();

        setReferences(references);
        setPayload(payload);
        return super.build();
    }
}
