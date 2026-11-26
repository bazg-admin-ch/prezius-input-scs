package ch.admin.bazg.prezius.input.testenvironment.generator.event;

import ch.admin.bazg.prezius.BatchCancelledOrderReference;
import ch.admin.bazg.prezius.BatchReference;
import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchCancelledEventReferences;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;

import java.util.UUID;

public class PreziusBatchCancelledEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusBatchCancelledEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusBatchCancelledEvent generate(final String batchId, final String orderBusinessId) {
        final PreziusBatchCancelledEvent event = this.randomGenerator.nextObject(PreziusBatchCancelledEvent.class);
        event.setReferences(PreziusBatchCancelledEventReferences
                                    .newBuilder()
                                    .setOrderRef(BatchCancelledOrderReference.newBuilder()
                                                                             .setOrderId(UUID.randomUUID().toString())
                                                                             .setOrderBusinessId(orderBusinessId)
                                                                             .build())
                                    .setOrderReference(OrderReference.newBuilder()
                                                                     .setOrderId(orderBusinessId)
                                                                     .build())
                                    .setBatchReference(BatchReference
                                                               .newBuilder()
                                                               .setBatchId(batchId)
                                                               .build())
                                    .build());
        return event;
    }
}
