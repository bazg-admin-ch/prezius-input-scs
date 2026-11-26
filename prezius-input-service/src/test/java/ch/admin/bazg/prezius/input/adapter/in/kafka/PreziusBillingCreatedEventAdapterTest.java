package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.BillingType;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bazg.prezius.input.testenvironment.generator.event.PreziusBillingCreatedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class PreziusBillingCreatedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusBillingCreatedEventAdapter adapterUnderTest;

    @Mock
    private CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @Test
    void givenManualBillingCreatedEvent_whenProcessed_thenCallCreateContextAndDocumentsUseCaseWithCorrectParameters() {
        final String businessPartnerId = "business-partner-id";
        final ControlOffice controlOffice = ControlOffice.BASC;
        final String invoiceId = "invoice-id";

        final var event = PreziusBillingCreatedEventGenerator.generate(
                BillingType.MANUAL,
                controlOffice,
                businessPartnerId,
                invoiceId);

        adapterUnderTest.process(event);

        final ArgumentCaptor<CreateContextAndDocumentsUseCase.Input> inputCaptor = ArgumentCaptor.forClass(CreateContextAndDocumentsUseCase.Input.class);
        verify(createContextAndDocumentsUseCase).process(inputCaptor.capture());

        final CreateContextAndDocumentsUseCase.Input capturedInput = inputCaptor.getValue();
        assertThat(capturedInput.documentSource()).isEqualTo(DocumentSource.INVOICE);
        assertThat(capturedInput.correlationId()).isEqualTo(invoiceId);
        assertThat(capturedInput.controlOffice()).isEqualTo(controlOffice);
        assertThat(capturedInput.businessPartnerId()).isEqualTo(businessPartnerId);
        assertThat(capturedInput.intermediaryBusinessPartnerId()).isNull();
        assertThat(capturedInput.documentTypes()).isEqualTo(Set.of(DocumentType.ADDITIONAL_INVOICE_DOCUMENTS));
    }

    @Test
    void givenManualBillingCreatedEventWithoutBusinessPartner_whenProcessed_thenCallUseCaseWithNullBusinessPartner() {
        final var event = PreziusBillingCreatedEventGenerator.generate(
                BillingType.MANUAL,
                ControlOffice.BASC,
                null,
                "invoice-id");

        adapterUnderTest.process(event);

        final ArgumentCaptor<CreateContextAndDocumentsUseCase.Input> inputCaptor = ArgumentCaptor.forClass(CreateContextAndDocumentsUseCase.Input.class);
        verify(createContextAndDocumentsUseCase).process(inputCaptor.capture());
        assertThat(inputCaptor.getValue().businessPartnerId()).isNull();
        assertThat(inputCaptor.getValue().correlationId()).isEqualTo("invoice-id");
    }

    @Test
    void givenNonManualBillingCreatedEvent_whenProcessed_thenDoNotCallCreateContextAndDocumentsUseCase() {
        final var event = PreziusBillingCreatedEventGenerator.generate(
                BillingType.ANALYSIS_ORDER,
                ControlOffice.BASC,
                "business-partner-id",
                "invoice-id");

        adapterUnderTest.process(event);

        verifyNoInteractions(createContextAndDocumentsUseCase);
    }

    @Test
    void givenRegistrationBillingCreatedEvent_whenProcessed_thenDoNotCallCreateContextAndDocumentsUseCase() {
        final var event = PreziusBillingCreatedEventGenerator.generate(
                BillingType.REGISTRATION,
                ControlOffice.BASC,
                "business-partner-id",
                "invoice-id");

        adapterUnderTest.process(event);

        verifyNoInteractions(createContextAndDocumentsUseCase);
    }
}


