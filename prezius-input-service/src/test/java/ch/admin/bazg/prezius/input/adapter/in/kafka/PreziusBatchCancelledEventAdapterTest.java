package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.input.application.ports.in.DeleteContextAndDocumentsUseCase;
import ch.admin.bazg.prezius.input.testenvironment.generator.event.PreziusBatchCancelledEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusBatchCancelledEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private PreziusBatchCancelledEventAdapter adapterUnderTest;
    @Mock
    private DeleteContextAndDocumentsUseCase deleteContextAndDocumentsUseCase;

    private PreziusBatchCancelledEventGenerator preziusBatchCancelledEventGenerator = new PreziusBatchCancelledEventGenerator();
    private final static String BATCH_ID = "batchId";
    private final static String ORDER_ID = "orderBusinessId";

    @Test
    void process_whenReceiveCancelledEventAsPara_thenCallDeleteContextAndDocumentsForBatchUseCase(){
        final PreziusBatchCancelledEvent batchCancelledEvent = this.preziusBatchCancelledEventGenerator.generate(BATCH_ID, ORDER_ID);

        this.adapterUnderTest.process(batchCancelledEvent);

        verify(deleteContextAndDocumentsUseCase).process(BATCH_ID);
    }
}
