package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bazg.prezius.input.testenvironment.generator.event.PreziusInvoiceCreatedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusInvoiceCreatedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusInvoiceCreatedEventAdapter adapterUnderTest;
    @Mock
    private CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    private final PreziusInvoiceCreatedEventGenerator invoiceCreatedEventGenerator = new PreziusInvoiceCreatedEventGenerator();

    @Test
    void whenReceivedEvent_thenCallCreateContextAndDocumentsUseCase(){
        final UUID invoiceId = UUID.randomUUID();
        final ControlOffice controlOffice = ControlOffice.BIEC;
        final String bpId = "1223";
        final String intermediaryBpId = "55666";
        final var event = invoiceCreatedEventGenerator.generate(
                invoiceId,
                controlOffice,
                bpId,
                intermediaryBpId);

        this.adapterUnderTest.process(event);

        final var inputArgumentCaptor = ArgumentCaptor.forClass(CreateContextAndDocumentsUseCase.Input.class);
        verify(createContextAndDocumentsUseCase).process(inputArgumentCaptor.capture());
        assertThat(inputArgumentCaptor.getValue().documentSource()).isEqualTo(DocumentSource.INVOICE);
        assertThat(inputArgumentCaptor.getValue().correlationId()).isEqualTo(invoiceId.toString());
        assertThat(inputArgumentCaptor.getValue().controlOffice()).isEqualTo(controlOffice);
        assertThat(inputArgumentCaptor.getValue().businessPartnerId()).isEqualTo(bpId);
        assertThat(inputArgumentCaptor.getValue().intermediaryBusinessPartnerId()).isEqualTo(intermediaryBpId);
    }

    @Test
    void whenReceivedEventWithoutBusinessPartner_thenCallUseCaseWithNullBusinessPartner() {
        final UUID invoiceId = UUID.randomUUID();
        final var event = invoiceCreatedEventGenerator.generate(invoiceId, ControlOffice.BIEC, null, null);

        this.adapterUnderTest.process(event);

        final var inputArgumentCaptor = ArgumentCaptor.forClass(CreateContextAndDocumentsUseCase.Input.class);
        verify(createContextAndDocumentsUseCase).process(inputArgumentCaptor.capture());
        assertThat(inputArgumentCaptor.getValue().correlationId()).isEqualTo(invoiceId.toString());
        assertThat(inputArgumentCaptor.getValue().businessPartnerId()).isNull();
        assertThat(inputArgumentCaptor.getValue().intermediaryBusinessPartnerId()).isNull();
    }
}