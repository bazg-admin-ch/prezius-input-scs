package ch.admin.bazg.prezius.input.testenvironment.generator.event;

import ch.admin.bazg.prezius.AnalysisSeriesSubmittedPayload;
import ch.admin.bazg.prezius.AnalysisSeriesSubmittedReference;
import ch.admin.bazg.prezius.PreziusAnalysisSeriesSubmittedEvent;
import ch.admin.bazg.prezius.PreziusAnalysisSeriesSubmittedEventReferences;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import ch.admin.bazg.prezius.Tenant;

import java.util.List;
import java.util.UUID;

public class PreziusAnalysisSeriesSubmittedEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusAnalysisSeriesSubmittedEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusAnalysisSeriesSubmittedEvent generate(final UUID analysisSeriesId, final Tenant tenant) {
        final var event = this.randomGenerator.nextObject(PreziusAnalysisSeriesSubmittedEvent.class);
        event.setReferences(PreziusAnalysisSeriesSubmittedEventReferences
                                    .newBuilder()
                                    .setAnalysisSeriesReference(AnalysisSeriesSubmittedReference
                                                           .newBuilder()
                                                           .setAnalysisSeriesId(analysisSeriesId.toString())
                                                           .setProtocolNumber("protocol-" + analysisSeriesId)
                                                           .build())
                                    .setPositionReferences(List.of())
                                    .build());
        event.setPayload(AnalysisSeriesSubmittedPayload.newBuilder().setTenant(tenant).build());
        return event;
    }
}
