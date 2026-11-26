package ch.admin.bazg.prezius.input.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusFileDeletedEvent;
import ch.admin.bazg.prezius.PreziusFileUploadedEvent;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.domain.DocumentGenerator;
import ch.admin.bazg.prezius.input.domain.File;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class KafkaMessageAdapterTest {
    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Mock
    private TransactionalOutbox outbox;

    @InjectMocks
    private KafkaMessageAdapter adapterUnderTest;

    @Test
    void sendFileUploadedEvent_whenDocTypeIsNotInvoice_thenCreateEventWithIsInvoiceIsFalse() {
        final File file = createFile(DocumentType.CERTIFICATE_REPORT, DocumentSource.HALLMARKING_POSITION);
        adapterUnderTest.sendFileUploadedEvent(file);

        final var argumentCaptor = ArgumentCaptor.forClass(PreziusFileUploadedEvent.class);
        verify(outbox).sendMessage(argumentCaptor.capture(), eq(PreziusFileUploadedEventBuilder.TOPIC_NAME));
        assertThat(argumentCaptor.getValue().getReferences().getFileUploadedReference().getFileId()).isEqualTo(file.getId().toString());
        assertThat(argumentCaptor.getValue().getReferences().getDocumentReference().getDocumentId())
                .isEqualTo(file.getDocument().getId().toString());
        assertThat(argumentCaptor.getValue().getPayload().getIsInvoice()).isFalse();
        assertThat(argumentCaptor.getValue().getPayload().getCorrelationId()).isEqualTo(file.getDocument().getCorrelationId());
        assertThat(argumentCaptor.getValue().getReferences().getFileUploadedReference().getFileName()).isEqualTo(file.getFileName());
        assertThat(argumentCaptor.getValue().getPayload().getPublishForBusinessPartner()).isFalse();
        assertThat(argumentCaptor.getValue().getPayload().getDocumentSource()).isEqualTo(DocumentSource.HALLMARKING_POSITION.name());
    }

    @Test
    void sendFileUploadedEvent_whenDocTypeIsInvoice_thenCreateEventWithIsInvoiceIsTrue() {
        final File file = createFile(DocumentType.INVOICE, DocumentSource.INVOICE);
        adapterUnderTest.sendFileUploadedEvent(file);

        final var argumentCaptor = ArgumentCaptor.forClass(PreziusFileUploadedEvent.class);
        verify(outbox).sendMessage(argumentCaptor.capture(), eq(PreziusFileUploadedEventBuilder.TOPIC_NAME));
        assertThat(argumentCaptor.getValue().getReferences().getFileUploadedReference().getFileId()).isEqualTo(file.getId().toString());
        assertThat(argumentCaptor.getValue().getReferences().getDocumentReference().getDocumentId())
                .isEqualTo(file.getDocument().getId().toString());
        assertThat(argumentCaptor.getValue().getPayload().getIsInvoice()).isTrue();
        assertThat(argumentCaptor.getValue().getPayload().getCorrelationId()).isEqualTo(file.getDocument().getCorrelationId());
        assertThat(argumentCaptor.getValue().getReferences().getFileUploadedReference().getFileName()).isEqualTo(file.getFileName());
    }

    @Test
    void sendFileUploadedEvent_whenPreziusDocTypeIsSet_thenCreateEventWithDocumentTypeFromCommon() {
        final File file = createFile(DocumentType.CERTIFICATE_REPORT, DocumentSource.HALLMARKING_POSITION);
        adapterUnderTest.sendFileUploadedEvent(file);

        final var argumentCaptor = ArgumentCaptor.forClass(PreziusFileUploadedEvent.class);
        verify(outbox).sendMessage(argumentCaptor.capture(), eq(PreziusFileUploadedEventBuilder.TOPIC_NAME));
        assertThat(argumentCaptor.getValue().getReferences().getDocumentReference().getDocumentId())
                .isEqualTo(file.getDocument().getId().toString());
        assertThat(argumentCaptor.getValue().getPayload().getCorrelationId()).isEqualTo(file.getDocument().getCorrelationId());
        assertThat(argumentCaptor.getValue().getReferences().getFileUploadedReference().getFileId()).isEqualTo(file.getId().toString());
        assertThat(argumentCaptor.getValue().getPayload().getDocumentType()).isEqualTo(file.getDocument().getDocType().name());
        assertThat(argumentCaptor.getValue().getPayload().getPublishForBusinessPartner()).isFalse();
        assertThat(argumentCaptor.getValue().getPayload().getDocumentSource()).isEqualTo(DocumentSource.HALLMARKING_POSITION.name());
    }

    @Test
    void sendFileUploadedEvent_whenPublishForBusinessPartnerIsTrue_thenCreateEventWithFlagSet() {
        final File file = createFile(DocumentType.CERTIFICATE_REPORT, DocumentSource.HALLMARKING_POSITION);
        adapterUnderTest.sendFileUploadedEvent(file, true);

        final var argumentCaptor = ArgumentCaptor.forClass(PreziusFileUploadedEvent.class);
        verify(outbox).sendMessage(argumentCaptor.capture(), eq(PreziusFileUploadedEventBuilder.TOPIC_NAME));
        assertThat(argumentCaptor.getValue().getPayload().getPublishForBusinessPartner()).isTrue();
    }

    @Test
    void givenDocumentWithBusinessPartnerId_whenSendFileUploadedEvent_thenSetBusinessPartnerReference() {
        final File file = createFile(DocumentType.CERTIFICATE_REPORT, DocumentSource.HALLMARKING_POSITION);
        adapterUnderTest.sendFileUploadedEvent(file, true);

        final var argumentCaptor = ArgumentCaptor.forClass(PreziusFileUploadedEvent.class);
        verify(outbox).sendMessage(argumentCaptor.capture(), eq(PreziusFileUploadedEventBuilder.TOPIC_NAME));
        assertThat(argumentCaptor.getValue().getReferences().getBusinessPartnerReference().getBusinessPartnerId()).isEqualTo("1234");
    }

    @Test
    void sendFileDeletedEvent_whenDocTypeIInvoice_thenCreateEventWithIsInvoiceIsFalse() {
        final File file = createFile(DocumentType.CERTIFICATE_REPORT, DocumentSource.HALLMARKING_POSITION);
        adapterUnderTest.sendFileDeletedEvent(file, false);

        final var argumentCaptor = ArgumentCaptor.forClass(PreziusFileDeletedEvent.class);
        verify(outbox).sendMessage(argumentCaptor.capture(), eq(PreziusFileDeletedEventBuilder.TOPIC_NAME));
        assertThat(argumentCaptor.getValue().getReferences().getFileDeletedReference().getFileId()).isEqualTo(file.getId().toString());
        assertThat(argumentCaptor.getValue().getReferences().getDocumentReference().getDocumentId())
                .isEqualTo(file.getDocument().getId().toString());
        assertThat(argumentCaptor.getValue().getReferences().getFileDeletedReference().getFileName()).isEqualTo(file.getFileName());
        assertThat(argumentCaptor.getValue().getPayload().getCorrelationId()).isEqualTo("correlationId");
    }

    @Test
    void sendFileDeletedEvent_whenPreziusDocTypeIsSet_thenCreateEventWithDocumentTypeFromCommon() {
        final File file = new File("testFile", 400L, null);
        final Document document = new DocumentGenerator().generate(builder -> builder.docType(DocumentType.INVOICE).files(List.of(file)));

        adapterUnderTest.sendFileDeletedEvent(file, false);

        final var argumentCaptor = ArgumentCaptor.forClass(PreziusFileDeletedEvent.class);
        verify(outbox).sendMessage(argumentCaptor.capture(), eq(PreziusFileDeletedEventBuilder.TOPIC_NAME));
        assertThat(argumentCaptor.getValue().getPayload().getDocumentType()).isEqualTo(document.getDocType().name());
    }

    @Test
    void givenFileIsLastOfDocument_whenSendFileDeletedEvent_thenWasLastFileOfDocumentIsTrue() {
        final File file = new File("testFile", 400L, null);
        new DocumentGenerator().generate(builder -> builder.files(List.of(file)));

        adapterUnderTest.sendFileDeletedEvent(file, true);

        final var argumentCaptor = ArgumentCaptor.forClass(PreziusFileDeletedEvent.class);
        verify(outbox).sendMessage(argumentCaptor.capture(), eq(PreziusFileDeletedEventBuilder.TOPIC_NAME));
        assertThat(argumentCaptor.getValue().getPayload().getWasLastFileOfDocument()).isTrue();
    }

    @Test
    void givenFileIsNotLastOfDocument_whenSendFileDeletedEvent_thenWasLastFileOfDocumentIsFalse() {
        final File file1 = new File("testFile1", 400L, null);
        final File file2 = new File("testFile2", 400L, null);
        new DocumentGenerator().generate(builder -> builder.files(List.of(file1, file2)));

        adapterUnderTest.sendFileDeletedEvent(file1, false);

        final var argumentCaptor = ArgumentCaptor.forClass(PreziusFileDeletedEvent.class);
        verify(outbox).sendMessage(argumentCaptor.capture(), eq(PreziusFileDeletedEventBuilder.TOPIC_NAME));
        assertThat(argumentCaptor.getValue().getPayload().getWasLastFileOfDocument()).isFalse();
    }

    private File createFile(final DocumentType documentType, final DocumentSource documentSource) {
        return new File("testFile",
                        400L,
                        Document.createNew("correlationId", "1234", null, ControlOffice.BASC, documentType, documentSource));
    }
}
