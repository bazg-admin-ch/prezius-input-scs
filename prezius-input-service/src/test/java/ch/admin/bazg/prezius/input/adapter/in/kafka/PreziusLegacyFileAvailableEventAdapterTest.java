package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.LegacyFileAvailableDocumentType;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.input.application.ports.in.UploadLegacyFileUseCase;
import ch.admin.bazg.prezius.input.testenvironment.generator.event.PreziusLegacyFileAvailableEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusLegacyFileAvailableEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusLegacyFileAvailableEventAdapter adapterUnderTest;
    @Mock
    private UploadLegacyFileUseCase uploadLegacyFileUseCase;
    private final PreziusLegacyFileAvailableEventGenerator legacyFileAvailableEventGenerator = new PreziusLegacyFileAvailableEventGenerator();
    @Captor
    private ArgumentCaptor<UploadLegacyFileUseCase.Input> inputArgumentCaptor;

    @Test
    void whenConsumePreziusLegacyFileAvailableEvent_thenCallUploadLegacyFileUseCaseWithCorrectInput() {
        final var correlationId = UUID.randomUUID().toString();
        final var legacyFileObjectKey = UUID.randomUUID().toString();
        final var preziusLegacyFileAvailableEvent = legacyFileAvailableEventGenerator.generate(correlationId,
                                                                                               LegacyFileAvailableDocumentType.ANALYSIS_PROTOCOL,
                                                                                               legacyFileObjectKey);

        adapterUnderTest.process(preziusLegacyFileAvailableEvent);

        verify(uploadLegacyFileUseCase).process(inputArgumentCaptor.capture());
        final var input = inputArgumentCaptor.getValue();
        assertThat(input.correlationId()).isEqualTo(correlationId);
        assertThat(input.legacyFileObjectKey()).isEqualTo(legacyFileObjectKey);
        assertThat(input.documentType()).isEqualTo(DocumentType.ANALYSIS_PROTOCOL);
    }
}
