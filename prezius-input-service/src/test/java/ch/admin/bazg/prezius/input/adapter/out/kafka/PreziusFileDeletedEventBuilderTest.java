package ch.admin.bazg.prezius.input.adapter.out.kafka;

import ch.admin.bazg.prezius.DocumentReference;
import ch.admin.bazg.prezius.FileDeletedReference;
import ch.admin.bazg.prezius.PreziusFileDeletedEvent;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PreziusFileDeletedEventBuilderTest {
    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private static final UUID DOCUMENT_ID = UUID.randomUUID();
    private static final UUID FILE_ID = UUID.randomUUID();
    private static final String CORRELATION_ID = UUID.randomUUID().toString();
    private static final String FILE_NAME = "testFile.pdf";
    private static final String IDEMPOTENCE_ID = UUID.randomUUID().toString();

    @Test
    void create_whenDocumentIdAndFileIdExist_thenCreatePreziusFileUploadedEvent() {
        //act
        final PreziusFileDeletedEvent expectedEvent = PreziusFileDeletedEventBuilder.create()
                                                                                    .documentId(DOCUMENT_ID)
                                                                                    .fileId(FILE_ID)
                                                                                    .fileName(FILE_NAME)
                                                                                    .idempotenceId(IDEMPOTENCE_ID)
                                                                                    .correlationId(CORRELATION_ID)
                                                                                    .documentType("INVOICE")
                                                                                    .wasLastFileOfDocument(true)
                                                                                    .build();
        //assert
        final DocumentReference documentReference = expectedEvent.getReferences().getDocumentReference();
        final FileDeletedReference fileReference = expectedEvent.getReferences().getFileDeletedReference();
        assertThat(documentReference.getDocumentId()).isEqualTo(DOCUMENT_ID.toString());
        assertThat(fileReference.getFileId()).isEqualTo(FILE_ID.toString());
        assertThat(expectedEvent.getReferences().getFileDeletedReference().getFileId()).isEqualTo(FILE_ID.toString());
        assertThat(expectedEvent.getReferences().getFileDeletedReference().getFileName()).isEqualTo(FILE_NAME);
        assertThat(expectedEvent.getPayload().getCorrelationId()).isEqualTo(CORRELATION_ID);
        assertThat(expectedEvent.getPayload().getDocumentType()).isEqualTo("INVOICE");
        assertThat(expectedEvent.getPayload().getWasLastFileOfDocument()).isTrue();
    }

    @Test
    void create_whenWasLastFileOfDocumentIsFalse_thenCreatePreziusFileDeletedEventWithWasLastFileOfDocumentFalse() {
        //act
        final PreziusFileDeletedEvent expectedEvent = PreziusFileDeletedEventBuilder.create()
                                                                                    .documentId(DOCUMENT_ID)
                                                                                    .fileId(FILE_ID)
                                                                                    .fileName(FILE_NAME)
                                                                                    .idempotenceId(IDEMPOTENCE_ID)
                                                                                    .correlationId(CORRELATION_ID)
                                                                                    .documentType("CERTIFICATE_REPORT")
                                                                                    .wasLastFileOfDocument(false)
                                                                                    .build();
        //assert
        assertThat(expectedEvent.getPayload().getDocumentType()).isEqualTo("CERTIFICATE_REPORT");
        assertThat(expectedEvent.getPayload().getWasLastFileOfDocument()).isFalse();
    }

    @Test
    void create_whenDocumentIdIsNull_thenThrowAvroMessageBuilderException() {
        final var builder = PreziusFileDeletedEventBuilder.create()
                                                          .documentId(null)
                                                          .fileId(FILE_ID)
                                                          .fileName(FILE_NAME);
        //act and assert
        assertThrows(AvroMessageBuilderException.class, builder::build);
    }

    @Test
    void create_whenFileIdIsNull_thenThrowAvroMessageBuilderException() {
        final var builder = PreziusFileDeletedEventBuilder.create().documentId(DOCUMENT_ID).fileName(FILE_NAME).fileId(null);
        //act and assert
        assertThrows(AvroMessageBuilderException.class, builder::build);
    }

    @Test
    void create_whenFileNameIsNull_thenThrowAvroMessageBuilderException() {
        final var builder = PreziusFileDeletedEventBuilder.create().documentId(DOCUMENT_ID).fileId(FILE_ID).fileName(null);
        //act and assert
        assertThrows(AvroMessageBuilderException.class, builder::build);
    }

    @Test
    void create_whenCorrelationIdIsNull_thenThrowAvroMessageBuilderException() {
        final var builder = PreziusFileDeletedEventBuilder.create().documentId(DOCUMENT_ID).fileId(FILE_ID).fileName(FILE_NAME).correlationId(null);
        //act and assert
        assertThrows(AvroMessageBuilderException.class, builder::build);
    }
}
