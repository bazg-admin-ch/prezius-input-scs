package ch.admin.bazg.prezius.input.adapter.out.kafka;

import ch.admin.bazg.prezius.DocumentReference;
import ch.admin.bazg.prezius.FileUploadedReference;
import ch.admin.bazg.prezius.PreziusFileUploadedEvent;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static ch.admin.bazg.prezius.common.domain.documents.DocumentType.INVOICE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PreziusFileUploadedEventBuilderTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private static final UUID DOCUMENT_ID = UUID.randomUUID();
    private static final UUID FILE_ID = UUID.randomUUID();
    private static final String FILE_NAME = "fileName.pdf";
    private static final String CORRELATION_ID = "correlationId";
    private static final String IDEMPOTENCE_ID = UUID.randomUUID().toString();
    private static final DocumentSource DOCUMENT_SOURCE = DocumentSource.INVOICE;
    private static final String BUSINESS_PARTNER_ID = "1234567";

    @Test
    void build_whenDocumentIdAndFileIdExist_thenCreatePreziusFileUploadedEvent() {
        //act
        final PreziusFileUploadedEvent expectedEvent = PreziusFileUploadedEventBuilder.create()
                                                                                      .documentId(DOCUMENT_ID)
                                                                                      .documentType(INVOICE)
                                                                                      .documentSource(DOCUMENT_SOURCE)
                                                                                      .fileId(FILE_ID)
                                                                                      .fileName(FILE_NAME)
                                                                                      .idempotenceId(IDEMPOTENCE_ID)
                                                                                      .isInvoice(true)
                                                                                      .correlationId(CORRELATION_ID)
                                                                                      .build();
        //assert
        final DocumentReference documentReference = expectedEvent.getReferences().getDocumentReference();
        final FileUploadedReference fileReference = expectedEvent.getReferences().getFileUploadedReference();
        assertThat(documentReference.getDocumentId()).isEqualTo(DOCUMENT_ID.toString());
        assertThat(fileReference.getFileId()).isEqualTo(FILE_ID.toString());
        assertThat(fileReference.getFileName()).isEqualTo(FILE_NAME);
        assertThat(expectedEvent.getPayload().getIsInvoice()).isTrue();
        assertThat(expectedEvent.getPayload().getCorrelationId()).isEqualTo(CORRELATION_ID);
        assertThat(expectedEvent.getPayload().getDocumentType()).isEqualTo(INVOICE.name());
        assertThat(expectedEvent.getPayload().getPublishForBusinessPartner()).isFalse();
        assertThat(expectedEvent.getPayload().getDocumentSource()).isEqualTo(DOCUMENT_SOURCE.name());
    }

    @Test
    void build_whenPublishForBusinessPartnerIsTrue_thenSetFlag() {
        final PreziusFileUploadedEvent event = PreziusFileUploadedEventBuilder.create()
                                                                                .documentId(DOCUMENT_ID)
                                                                                .documentType(INVOICE)
                                                                                .documentSource(DOCUMENT_SOURCE)
                                                                                .fileId(FILE_ID)
                                                                                .fileName(FILE_NAME)
                                                                                .correlationId(CORRELATION_ID)
                                                                                .idempotenceId(IDEMPOTENCE_ID)
                                                                                .publishForBusinessPartner(true)
                                                                                .build();

        assertThat(event.getPayload().getPublishForBusinessPartner()).isTrue();
    }

    @Test
    void givenValidBusinessPartnerId_whenBuild_thenSetBusinessPartnerReference() {
        final PreziusFileUploadedEvent event = buildEventWithBusinessPartnerId(BUSINESS_PARTNER_ID);

        assertThat(event.getReferences().getBusinessPartnerReference().getBusinessPartnerId()).isEqualTo(BUSINESS_PARTNER_ID);
    }

    @Test
    void givenNullBusinessPartnerId_whenBuild_thenLeaveBusinessPartnerReferenceNull() {
        final PreziusFileUploadedEvent event = buildEventWithBusinessPartnerId(null);

        assertThat(event.getReferences().getBusinessPartnerReference()).isNull();
    }

    @Test
    void givenBlankBusinessPartnerId_whenBuild_thenLeaveBusinessPartnerReferenceNull() {
        final PreziusFileUploadedEvent event = buildEventWithBusinessPartnerId(" ");

        assertThat(event.getReferences().getBusinessPartnerReference()).isNull();
    }

    @Test
    void givenNoneBusinessPartnerId_whenBuild_thenLeaveBusinessPartnerReferenceNull() {
        final PreziusFileUploadedEvent event = buildEventWithBusinessPartnerId("none");

        assertThat(event.getReferences().getBusinessPartnerReference()).isNull();
    }

    private static PreziusFileUploadedEvent buildEventWithBusinessPartnerId(final String businessPartnerId) {
        return PreziusFileUploadedEventBuilder.create()
                                              .documentId(DOCUMENT_ID)
                                              .documentType(INVOICE)
                                              .documentSource(DOCUMENT_SOURCE)
                                              .fileId(FILE_ID)
                                              .fileName(FILE_NAME)
                                              .correlationId(CORRELATION_ID)
                                              .idempotenceId(IDEMPOTENCE_ID)
                                              .businessPartnerId(businessPartnerId)
                                              .build();
    }

    @Test
    void build_whenDocumentIdIsNull_thenThrowAvroMessageBuilderException() {
        //act
        final var builder = PreziusFileUploadedEventBuilder.create()
                                                           .documentId(null)
                                                           .documentType(INVOICE)
                                                           .documentSource(DOCUMENT_SOURCE)
                                                           .fileId(FILE_ID)
                                                           .fileName(FILE_NAME)
                                                           .correlationId(CORRELATION_ID);
        //assert
        assertThrows(AvroMessageBuilderException.class, builder::build);
    }

    @Test
    void build_whenFileIdIsNull_thenThrowAvroMessageBuilderException() {
        //act
        final var builder = PreziusFileUploadedEventBuilder.create()
                                                           .documentId(DOCUMENT_ID)
                                                           .documentType(INVOICE)
                                                           .documentSource(DOCUMENT_SOURCE)
                                                           .correlationId(CORRELATION_ID)
                                                           .fileId(null)
                                                           .fileName(FILE_NAME);
        //assert
        assertThrows(AvroMessageBuilderException.class, builder::build);
    }

    @Test
    void build_whenFileNameIsNull_thenThrowAvroMessageBuilderException() {
        //act
        final var builder = PreziusFileUploadedEventBuilder.create()
                                                           .documentId(DOCUMENT_ID)
                                                           .documentType(INVOICE)
                                                           .documentSource(DOCUMENT_SOURCE)
                                                           .fileId(FILE_ID)
                                                           .correlationId(CORRELATION_ID)
                                                           .fileName(null);
        //assert
        assertThrows(AvroMessageBuilderException.class, builder::build);
    }

    @Test
    void build_whenCorrelationIdIsNull_thenThrowAvroMessageBuilderException() {
        //act
        final var builder = PreziusFileUploadedEventBuilder.create()
                                                           .documentId(DOCUMENT_ID)
                                                           .fileId(FILE_ID)
                                                           .fileName(FILE_NAME)
                                                           .documentType(INVOICE)
                                                           .documentSource(DOCUMENT_SOURCE)
                                                           .correlationId(null);
        //assert
        assertThrows(AvroMessageBuilderException.class, builder::build);
    }

    @Test
    void build_whenDocumentTypeIsNull_thenThrowAvroMessageBuilderException() {
        //act
        final var builder = PreziusFileUploadedEventBuilder.create()
                                                           .documentId(DOCUMENT_ID)
                                                           .documentType(null)
                                                           .documentSource(DOCUMENT_SOURCE)
                                                           .correlationId(CORRELATION_ID)
                                                           .fileId(FILE_ID)
                                                           .fileName(FILE_NAME);
        //assert
        assertThrows(AvroMessageBuilderException.class, builder::build);
    }

    @Test
    void build_whenDocumentSourceIsNull_thenThrowAvroMessageBuilderException() {
        //act
        final var builder = PreziusFileUploadedEventBuilder.create()
                                                           .documentId(DOCUMENT_ID)
                                                           .documentType(INVOICE)
                                                           .documentSource(null)
                                                           .correlationId(CORRELATION_ID)
                                                           .fileId(FILE_ID)
                                                           .fileName(FILE_NAME);
        //assert
        assertThrows(AvroMessageBuilderException.class, builder::build);
    }

}
