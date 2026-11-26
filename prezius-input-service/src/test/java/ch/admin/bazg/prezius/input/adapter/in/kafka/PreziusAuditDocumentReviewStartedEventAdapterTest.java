package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.event.application.documentreview.PreziusAuditDocumentReviewStartedEvent;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreziusAuditDocumentReviewStartedEventAdapterTest {

    private static final String AUDIT_CASE_ID = UUID.randomUUID().toString();
    private static final String BUSINESS_PARTNER_ID = UUID.randomUUID().toString();

    @Mock
    private CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @InjectMocks
    private PreziusAuditDocumentReviewStartedEventAdapter adapterUnderTest;

    @Test
    void givenEvent_whenProcess_thenCallCreateContextAndDocumentsUseCaseWithAuditProof() {
        final PreziusAuditDocumentReviewStartedEvent event = mock(PreziusAuditDocumentReviewStartedEvent.class, RETURNS_DEEP_STUBS);
        when(event.getReferences().getAuditDocumentReviewStartedReference().getAuditCaseId()).thenReturn(AUDIT_CASE_ID);
        when(event.getReferences().getBusinessPartnerReference().getBusinessPartnerId()).thenReturn(BUSINESS_PARTNER_ID);

        adapterUnderTest.process(event);

        verify(createContextAndDocumentsUseCase).process(new CreateContextAndDocumentsUseCase.Input(
                DocumentSource.AUDIT_CASE,
                AUDIT_CASE_ID,
                ControlOffice.ZEMK,
                BUSINESS_PARTNER_ID,
                null,
                Set.of(DocumentType.AUDIT_PROOF)
        ));
    }
}
