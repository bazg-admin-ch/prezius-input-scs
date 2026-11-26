package ch.admin.bazg.prezius.input.testenvironment.generator.event;

import ch.admin.bazg.prezius.ControlOfficeReference;
import ch.admin.bazg.prezius.InvoiceCreatedBusinessPartnerReference;
import ch.admin.bazg.prezius.InvoiceReference;
import ch.admin.bazg.prezius.PreziusInvoiceCreatedEvent;
import ch.admin.bazg.prezius.PreziusInvoiceCreatedEventReferences;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;

import java.util.UUID;

public class PreziusInvoiceCreatedEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusInvoiceCreatedEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusInvoiceCreatedEvent generate(final UUID invoiceId, final ControlOffice controlOffice,
                                             final String businessPartnerId, final String intermediaryBpId) {
        final PreziusInvoiceCreatedEvent event = this.randomGenerator.nextObject(PreziusInvoiceCreatedEvent.class);
        event.setReferences(PreziusInvoiceCreatedEventReferences
                                    .newBuilder()
                                    .setBusinessPartnerAndIntermediaryReference(InvoiceCreatedBusinessPartnerReference
                                                                                        .newBuilder()
                                                                                        .setBusinessPartnerId(businessPartnerId)
                                                                                        .setIntermediaryBusinessPartnerId(intermediaryBpId)
                                                                                        .build())
                                    .setControlOfficeReference(ControlOfficeReference
                                                                       .newBuilder()
                                                                       .setControlOffice(controlOffice.name())
                                                                       .build())
                                    .setInvoiceReference(InvoiceReference
                                                               .newBuilder()
                                                               .setInvoiceId(invoiceId.toString())
                                                               .build())
                                    .build());
        return event;
    }
}
