package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.ApplicationDeletedReference;
import ch.admin.bazg.prezius.event.application.BusinessPartnerReference;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDeletedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDeletedEventReferences;
import ch.admin.bazg.prezius.event.application.RegistrationDetailType;
import ch.admin.bazg.prezius.input.application.ports.in.DeleteContextAndDocumentsUseCase;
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
class PreziusApplicationDeletedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusApplicationDeletedEventAdapter adapterUnderTest;

    @Mock
    private DeleteContextAndDocumentsUseCase deleteContextAndDocumentsUseCase;

    @Test
    void whenReceivedEvent_thenCallDeleteContextAndDocumentsUseCaseWithApplicationId() {
        // Given
        final String applicationId = "test-application-id";
        final String businessPartnerId = "test-bp-id";

        final PreziusApplicationDeletedEvent event = createEvent(applicationId, businessPartnerId);

        // When
        adapterUnderTest.process(event);

        // Then
        final ArgumentCaptor<String> correlationIdCaptor = ArgumentCaptor.forClass(String.class);
        verify(deleteContextAndDocumentsUseCase).process(correlationIdCaptor.capture());
        assertThat(correlationIdCaptor.getValue()).isEqualTo(applicationId);
    }

    private PreziusApplicationDeletedEvent createEvent(final String applicationId, final String businessPartnerId) {
        final PreziusApplicationDeletedEvent event = new PreziusApplicationDeletedEvent();

        final ApplicationDeletedReference applicationReference = new ApplicationDeletedReference();
        applicationReference.setType("LICENCE");
        applicationReference.setApplicationId(applicationId);
        applicationReference.setApplicationBusinessId("test-business-id");
        applicationReference.setRegistrationDetailType(RegistrationDetailType.MELTERS_LICENCE);

        final BusinessPartnerReference bpReference = new BusinessPartnerReference();
        bpReference.setType("BusinessPartner");
        bpReference.setBusinessPartnerId(businessPartnerId);

        final PreziusApplicationDeletedEventReferences references = new PreziusApplicationDeletedEventReferences();
        references.setApplicationReference(applicationReference);
        references.setBusinessPartnerReference(bpReference);

        event.setReferences(references);

        return event;
    }
}
