package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.event.registration.auditdocumentsrequested.PreziusAuditDocumentsRequestedEvent;
import ch.admin.bazg.prezius.event.registration.auditdocumentsrequested.RejectedDocument;
import ch.admin.bazg.prezius.input.application.ports.in.ResetDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.ResetDocumentsUseCase.DocumentReset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreziusAuditDocumentsRequestedEventAdapterTest {

    private static final String AUDIT_CASE_ID = UUID.randomUUID().toString();

    @Mock
    private ResetDocumentsUseCase resetDocumentsUseCase;

    @InjectMocks
    private PreziusAuditDocumentsRequestedEventAdapter adapterUnderTest;

    @Test
    void givenRejectedDocuments_whenProcess_thenOneResetPerRejectedDocumentWithResolvedType() {
        final PreziusAuditDocumentsRequestedEvent event = createEvent(
                rejected("AUDIT_PROOF", List.of("a.pdf", "b.pdf")),
                rejected("AUDIT_REPORT", null));

        adapterUnderTest.process(event);

        verify(resetDocumentsUseCase).process(AUDIT_CASE_ID, List.of(
                new DocumentReset(DocumentType.AUDIT_PROOF, List.of("a.pdf", "b.pdf")),
                new DocumentReset(DocumentType.AUDIT_REPORT, null)));
    }

    private static RejectedDocument rejected(final String documentType, final List<String> fileNames) {
        final RejectedDocument rejectedDocument = new RejectedDocument();
        rejectedDocument.setDocumentType(documentType);
        rejectedDocument.setFileNames(fileNames);
        return rejectedDocument;
    }

    private static PreziusAuditDocumentsRequestedEvent createEvent(final RejectedDocument... rejectedDocuments) {
        final PreziusAuditDocumentsRequestedEvent event = mock(PreziusAuditDocumentsRequestedEvent.class, RETURNS_DEEP_STUBS);
        when(event.getReferences().getAuditCaseReference().getAuditCaseId()).thenReturn(AUDIT_CASE_ID);
        when(event.getPayload().getRejectedDocuments()).thenReturn(List.of(rejectedDocuments));
        return event;
    }
}
