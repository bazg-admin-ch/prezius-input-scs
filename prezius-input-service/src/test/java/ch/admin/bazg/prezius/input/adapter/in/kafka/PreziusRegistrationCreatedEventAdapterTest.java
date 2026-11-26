package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEventReferences;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationCreatedReference;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusRegistrationCreatedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusRegistrationCreatedEventAdapter adapterUnderTest;

    @Mock
    private CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "test-bp-id")
    void whenReceivedEvent_thenUsePartnerIdWithoutFallingBackToRegistrationBusinessId(final String businessPartnerId) {
        // Given
        final String registrationId = "test-registration-id";

        final PreziusRegistrationCreatedEvent event = createEvent(registrationId, businessPartnerId);

        // When
        adapterUnderTest.process(event);

        // Then
        final ArgumentCaptor<CreateContextAndDocumentsUseCase.Input> inputCaptor = ArgumentCaptor.forClass(CreateContextAndDocumentsUseCase.Input.class);
        verify(createContextAndDocumentsUseCase).process(inputCaptor.capture());

        final CreateContextAndDocumentsUseCase.Input capturedInput = inputCaptor.getValue();
        assertThat(capturedInput.documentSource()).isEqualTo(DocumentSource.REGISTRATION);
        assertThat(capturedInput.correlationId()).isEqualTo(registrationId);
        assertThat(capturedInput.controlOffice()).isEqualTo(ControlOffice.ZEMK);
        assertThat(capturedInput.businessPartnerId()).isEqualTo(businessPartnerId);
        assertThat(capturedInput.intermediaryBusinessPartnerId()).isNull();
        assertThat(capturedInput.documentTypes()).isEqualTo(Set.of(DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS));
    }

    private PreziusRegistrationCreatedEvent createEvent(final String registrationId, final String businessPartnerId) {
        final PreziusRegistrationCreatedEvent event = new PreziusRegistrationCreatedEvent();

        final RegistrationCreatedReference registrationReference = new RegistrationCreatedReference();
        registrationReference.setType("LICENCE");
        registrationReference.setRegistrationId(registrationId);
        registrationReference.setBusinessId("PM-2026-000123");
        registrationReference.setBusinessPartnerId(businessPartnerId);
        registrationReference.setSubtype(RegistrationSubtype.RESPONSIBILITY_MARK);
        registrationReference.setCreatedByApplicationId(null);
        registrationReference.setIsPrimaryRegistration(true);

        final PreziusRegistrationCreatedEventReferences references = new PreziusRegistrationCreatedEventReferences();
        references.setRegistrationReference(registrationReference);

        event.setReferences(references);

        return event;
    }
}
