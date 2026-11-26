package ch.admin.bazg.prezius.input.adapter.out.kafka;

import ch.admin.bazg.prezius.BusinessPartnerReference;
import ch.admin.bazg.prezius.DocumentReference;
import ch.admin.bazg.prezius.FileUploadedReference;
import ch.admin.bazg.prezius.PreziusFileUploadedEvent;
import ch.admin.bazg.prezius.PreziusFileUploadedEventPayload;
import ch.admin.bazg.prezius.PreziusFileUploadedEventReferences;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventBuilder;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import lombok.Getter;

import java.util.UUID;

@Getter
@SuppressWarnings("java:S1170")
class PreziusFileUploadedEventBuilder extends AvroDomainEventBuilder<PreziusFileUploadedEventBuilder, PreziusFileUploadedEvent> {
    public static final String TOPIC_NAME = "prezius-file-uploaded-event";
    private static final String NO_BUSINESS_PARTNER_ID = "none";
    private final String systemName = "PREZIUS";
    private final String serviceName = "prezius-input-scs";
    private final String eventName = "PreziusFileUploadedEvent";

    private UUID documentId;
    private DocumentType documentType;
    private DocumentSource documentSource;
    private UUID fileId;
    private String fileName;
    private String businessPartnerId;

    private boolean isInvoice;
    private boolean publishForBusinessPartner;
    private String correlationId;

    private PreziusFileUploadedEventBuilder() {
        super(PreziusFileUploadedEvent::new);
    }

    public static PreziusFileUploadedEventBuilder create() {
        return new PreziusFileUploadedEventBuilder();
    }

    public PreziusFileUploadedEventBuilder documentId(final UUID documentId) {
        this.documentId = documentId;
        return this;
    }

    public PreziusFileUploadedEventBuilder documentType(final DocumentType documentType) {
        this.documentType = documentType;
        return this;
    }

    public PreziusFileUploadedEventBuilder documentSource(final DocumentSource documentSource) {
        this.documentSource = documentSource;
        return this;
    }

    public PreziusFileUploadedEventBuilder fileId(final UUID fileId) {
        this.fileId = fileId;
        return this;
    }

    public PreziusFileUploadedEventBuilder fileName(final String fileName) {
        this.fileName = fileName;
        return this;
    }

    public PreziusFileUploadedEventBuilder businessPartnerId(final String businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
        return this;
    }

    public PreziusFileUploadedEventBuilder correlationId(final String correlationId) {
        this.correlationId = correlationId;
        return this;
    }

    public PreziusFileUploadedEventBuilder isInvoice(final boolean isInvoice) {
        this.isInvoice = isInvoice;
        return this;
    }

    public PreziusFileUploadedEventBuilder publishForBusinessPartner(final boolean publishForBusinessPartner) {
        this.publishForBusinessPartner = publishForBusinessPartner;
        return this;
    }

    @Override
    protected PreziusFileUploadedEventBuilder self() {
        return this;
    }

    @Override
    public PreziusFileUploadedEvent build() {
        if (this.documentId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFileUploadedEvent.documentId");
        }
        if (this.documentType == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFileUploadedEvent.documentType");
        }
        if (this.documentSource == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFileUploadedEvent.documentSource");
        }
        if (this.fileId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFileUploadedEvent.fileId");
        }
        if (this.fileName == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFileUploadedEvent.fileName");
        }
        if (this.correlationId == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusFileUploadedEvent.correlationId");
        }

        final DocumentReference documentReference = DocumentReference.newBuilder()
                                                                     .setDocumentId(documentId.toString())
                                                                     .build();
        final FileUploadedReference fileUploadedReference = FileUploadedReference.newBuilder()
                                                                                 .setFileId(fileId.toString())
                                                                                 .setFileName(fileName)
                                                                                 .build();

        final PreziusFileUploadedEventPayload payload = PreziusFileUploadedEventPayload
                .newBuilder()
                .setIsInvoice(this.isInvoice)
                .setCorrelationId(this.correlationId)
                .setDocumentType(this.documentType.name())
                .setPublishForBusinessPartner(this.publishForBusinessPartner)
                .setDocumentSource(this.documentSource.name())
                .build();

        final BusinessPartnerReference businessPartnerReference = hasBusinessPartnerId()
                ? BusinessPartnerReference.newBuilder().setBusinessPartnerId(this.businessPartnerId).build()
                : null;

        final PreziusFileUploadedEventReferences references = PreziusFileUploadedEventReferences.newBuilder()
                                                                                                .setDocumentReference(documentReference)
                                                                                                .setFileUploadedReference(fileUploadedReference)
                                                                                                .setBusinessPartnerReference(businessPartnerReference)
                                                                                                .build();

        setReferences(references);
        setPayload(payload);
        return super.build();
    }

    private boolean hasBusinessPartnerId() {
        return this.businessPartnerId != null
               && !this.businessPartnerId.isBlank()
               && !NO_BUSINESS_PARTNER_ID.equals(this.businessPartnerId);
    }
}
