package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.Tenant;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bazg.prezius.input.testenvironment.generator.event.PreziusAnalysisSeriesSubmittedEventGenerator;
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
class PreziusAnalysisSeriesSubmittedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusAnalysisSeriesSubmittedEventAdapter adapterUnderTest;
    @Mock
    private CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    private final PreziusAnalysisSeriesSubmittedEventGenerator analysisSeriesSubmittedEventGenerator = new PreziusAnalysisSeriesSubmittedEventGenerator();

    @Test
    void whenReceivedEventWithTenantBazg_thenCallCreateContextAndDocumentsUseCaseWithControlOfficeZemk(){
        final UUID analysisSeriesId = UUID.randomUUID();
        final var event = analysisSeriesSubmittedEventGenerator.generate(analysisSeriesId, Tenant.BAZG);

        this.adapterUnderTest.process(event);

        final var inputArgumentCaptor = ArgumentCaptor.forClass(CreateContextAndDocumentsUseCase.Input.class);
        verify(createContextAndDocumentsUseCase).process(inputArgumentCaptor.capture());
        assertThat(inputArgumentCaptor.getValue().documentSource()).isEqualTo(DocumentSource.ANALYSIS_SERIES);
        assertThat(inputArgumentCaptor.getValue().correlationId()).isEqualTo(analysisSeriesId.toString());
        assertThat(inputArgumentCaptor.getValue().businessPartnerId()).isNull();
        assertThat(inputArgumentCaptor.getValue().intermediaryBusinessPartnerId()).isNull();
        assertThat(inputArgumentCaptor.getValue().controlOffice()).isEqualTo(ControlOffice.ZEMK);
    }

    @Test
    void whenReceivedEventWithTenantNe_thenCallCreateContextAndDocumentsUseCaseWithControlOfficeCdfc(){
        final UUID analysisSeriesId = UUID.randomUUID();
        final var event = analysisSeriesSubmittedEventGenerator.generate(analysisSeriesId, Tenant.NE);

        this.adapterUnderTest.process(event);

        final var inputArgumentCaptor = ArgumentCaptor.forClass(CreateContextAndDocumentsUseCase.Input.class);
        verify(createContextAndDocumentsUseCase).process(inputArgumentCaptor.capture());
        assertThat(inputArgumentCaptor.getValue().documentSource()).isEqualTo(DocumentSource.ANALYSIS_SERIES);
        assertThat(inputArgumentCaptor.getValue().correlationId()).isEqualTo(analysisSeriesId.toString());
        assertThat(inputArgumentCaptor.getValue().businessPartnerId()).isNull();
        assertThat(inputArgumentCaptor.getValue().intermediaryBusinessPartnerId()).isNull();
        assertThat(inputArgumentCaptor.getValue().controlOffice()).isEqualTo(ControlOffice.CDFC);
    }
}