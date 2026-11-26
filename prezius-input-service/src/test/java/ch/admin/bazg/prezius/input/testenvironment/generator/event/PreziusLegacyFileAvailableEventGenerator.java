package ch.admin.bazg.prezius.input.testenvironment.generator.event;

import ch.admin.bazg.prezius.LegacyFileAvailableCorrelationReference;
import ch.admin.bazg.prezius.LegacyFileAvailableDocumentType;
import ch.admin.bazg.prezius.PreziusLegacyFileAvailableEvent;
import ch.admin.bazg.prezius.PreziusLegacyFileAvailableEventReferences;
import ch.admin.bazg.prezius.PreziusLegacyFileAvailableEventReferencesPayload;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;

public class PreziusLegacyFileAvailableEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusLegacyFileAvailableEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusLegacyFileAvailableEvent generate(final String correlationId, final LegacyFileAvailableDocumentType documentType, final String legacyFileObjectKey) {
        final PreziusLegacyFileAvailableEvent event = this.randomGenerator.nextObject(PreziusLegacyFileAvailableEvent.class);
        event.setReferences(PreziusLegacyFileAvailableEventReferences
                                    .newBuilder()
                                    .setCorrelationReference(LegacyFileAvailableCorrelationReference.newBuilder()
                                                                                                    .setCorrelationId(correlationId)
                                                                                                    .build())
                                    .build());
        event.setPayload(PreziusLegacyFileAvailableEventReferencesPayload.newBuilder()
                                                                         .setDocumentType(documentType)
                                                                         .setLegacyFileObjectKey(legacyFileObjectKey)
                                                                         .build());
        return event;
    }
}
