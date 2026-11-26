package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.event.application.ApplicationDocumentsRejectedReference;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDocumentsRejectedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDocumentsRejectedEventReferences;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDocumentsRejectedPayload;
import ch.admin.bazg.prezius.event.application.RegistrationDetailType;
import ch.admin.bazg.prezius.event.application.RejectedDocument;
import ch.admin.bazg.prezius.input.application.ports.in.ResetDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.ResetDocumentsUseCase.DocumentReset;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusApplicationDocumentsRejectedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusApplicationDocumentsRejectedEventAdapter adapterUnderTest;

    @Mock
    private ResetDocumentsUseCase resetDocumentsUseCase;

    @Test
    void whenReceivedEventWithMultipleRejectedDocumentsWithoutFileNames_thenCallResetDocumentsUseCase() {
        // Given
        final String applicationId = UUID.randomUUID().toString();
        final List<RejectedDocument> rejectedDocuments = List.of(
                createRejectedDocument(DocumentType.INVOICE.name(), null),
                createRejectedDocument(DocumentType.TEST_REPORT.name(), null));
        final PreziusApplicationDocumentsRejectedEvent event = createEvent(applicationId, rejectedDocuments);

        // When
        adapterUnderTest.process(event);

        // Then
        verify(resetDocumentsUseCase).process(applicationId, List.of(
                new DocumentReset(DocumentType.INVOICE, null),
                new DocumentReset(DocumentType.TEST_REPORT, null)));
    }

    @Test
    void whenReceivedEventWithRejectedDocumentWithSpecificFileNames_thenCallResetDocumentsUseCaseWithFileNames() {
        // Given
        final String applicationId = UUID.randomUUID().toString();
        final List<String> fileNames = List.of("file1.pdf", "file2.pdf");
        final List<RejectedDocument> rejectedDocuments = List.of(
                createRejectedDocument(DocumentType.INVOICE.name(), fileNames));
        final PreziusApplicationDocumentsRejectedEvent event = createEvent(applicationId, rejectedDocuments);

        // When
        adapterUnderTest.process(event);

        // Then
        verify(resetDocumentsUseCase).process(applicationId, List.of(
                new DocumentReset(DocumentType.INVOICE, fileNames)));
    }

    private RejectedDocument createRejectedDocument(final String documentType, final List<String> fileNames) {
        final RejectedDocument rejectedDocument = new RejectedDocument();
        rejectedDocument.setDocumentType(documentType);
        rejectedDocument.setFileNames(fileNames);
        return rejectedDocument;
    }

    private PreziusApplicationDocumentsRejectedEvent createEvent(final String applicationId, final List<RejectedDocument> rejectedDocuments) {
        final PreziusApplicationDocumentsRejectedEvent event = new PreziusApplicationDocumentsRejectedEvent();

        final var applicationReference = new ApplicationDocumentsRejectedReference();
        applicationReference.setType("LICENCE");
        applicationReference.setApplicationId(applicationId);
        applicationReference.setApplicationBusinessId("test-business-id");
        applicationReference.setRegistrationDetailType(RegistrationDetailType.ASSAYER_LICENCE);

        final var payload = new PreziusApplicationDocumentsRejectedPayload();
        payload.setRejectedDocuments(rejectedDocuments);

        final PreziusApplicationDocumentsRejectedEventReferences references = new PreziusApplicationDocumentsRejectedEventReferences();
        references.setApplicationReference(applicationReference);

        event.setReferences(references);
        event.setPayload(payload);

        return event;
    }
}

