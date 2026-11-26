package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.ApplicationSubmittedReference;
import ch.admin.bazg.prezius.event.application.BusinessPartnerReference;
import ch.admin.bazg.prezius.event.application.PreziusApplicationSubmittedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationSubmittedEventReferences;
import ch.admin.bazg.prezius.event.application.RegistrationDetailType;
import ch.admin.bazg.prezius.input.application.ports.in.LockDocumentsUseCase;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusApplicationSubmittedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusApplicationSubmittedEventAdapter adapterUnderTest;

    @Mock
    private LockDocumentsUseCase lockDocumentsUseCase;

    @Test
    void whenReceivedEvent_thenCallLockDocumentsUseCaseWithApplicationId() {
        // Given
        final String applicationId = "test-application-id";
        final String businessPartnerId = "test-bp-id";

        final PreziusApplicationSubmittedEvent event = createEvent(applicationId, businessPartnerId);

        // When
        adapterUnderTest.process(event);

        // Then
        final ArgumentCaptor<String> correlationIdCaptor = ArgumentCaptor.forClass(String.class);
        verify(lockDocumentsUseCase).process(correlationIdCaptor.capture());
        assertThat(correlationIdCaptor.getValue()).isEqualTo(applicationId);
    }

    private PreziusApplicationSubmittedEvent createEvent(final String applicationId, final String businessPartnerId) {
        final PreziusApplicationSubmittedEvent event = new PreziusApplicationSubmittedEvent();

        final ApplicationSubmittedReference applicationReference = new ApplicationSubmittedReference();
        applicationReference.setType("LICENCE");
        applicationReference.setApplicationId(applicationId);
        applicationReference.setApplicationBusinessId("test-business-id");
        applicationReference.setRegistrationDetailType(RegistrationDetailType.MELTERS_LICENCE);

        final BusinessPartnerReference bpReference = new BusinessPartnerReference();
        bpReference.setType("BusinessPartner");
        bpReference.setBusinessPartnerId(businessPartnerId);

        final PreziusApplicationSubmittedEventReferences references = new PreziusApplicationSubmittedEventReferences();
        references.setApplicationReference(applicationReference);
        references.setBusinessPartnerReference(bpReference);

        event.setReferences(references);

        return event;
    }
}
