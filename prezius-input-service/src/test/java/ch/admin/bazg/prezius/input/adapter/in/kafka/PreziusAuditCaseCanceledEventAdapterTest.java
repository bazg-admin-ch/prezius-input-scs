package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.PreziusAuditCaseCanceledEvent;
import ch.admin.bazg.prezius.input.application.ports.in.ConfirmContextUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreziusAuditCaseCanceledEventAdapterTest {

    private static final String AUDIT_CASE_ID = UUID.randomUUID().toString();

    @Mock
    private ConfirmContextUseCase confirmContextUseCase;

    @InjectMocks
    private PreziusAuditCaseCanceledEventAdapter adapterUnderTest;

    @Test
    void givenEvent_whenProcess_thenCallConfirmContextUseCaseWithAuditCaseId() {
        final PreziusAuditCaseCanceledEvent event = mock(PreziusAuditCaseCanceledEvent.class, RETURNS_DEEP_STUBS);
        when(event.getReferences().getAuditCaseReference().getAuditCaseId()).thenReturn(AUDIT_CASE_ID);

        adapterUnderTest.process(event);

        verify(confirmContextUseCase).process(AUDIT_CASE_ID);
    }

    @Test
    void givenManualAuditCaseEvent_whenProcess_thenCallConfirmContextUseCaseWithAuditCaseId() {
        final PreziusAuditCaseCanceledEvent event = mock(PreziusAuditCaseCanceledEvent.class, RETURNS_DEEP_STUBS);
        when(event.getReferences().getAuditCaseReference().getAuditCaseId()).thenReturn(AUDIT_CASE_ID);

        adapterUnderTest.process(event);

        verify(confirmContextUseCase).process(AUDIT_CASE_ID);
    }
}
