package ch.admin.bazg.prezius.input.testenvironment.generator.event;

import ch.admin.bazg.prezius.BatchCreatedOrderReference;
import ch.admin.bazg.prezius.BatchReference;
import ch.admin.bazg.prezius.ControlOfficeReference;
import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusBatchCreatedEventReferences;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.OrderType;
import ch.admin.bazg.prezius.v2.BusinessPartnerReference;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;

import java.util.UUID;

public class PreziusBatchCreatedEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusBatchCreatedEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusBatchCreatedEvent generate(final UUID positionId, final ControlOffice controlOffice,
                                             final OrderType orderType,
                                             final String businessPartnerId, final String intermediaryBpId) {
        final PreziusBatchCreatedEvent event = this.randomGenerator.nextObject(PreziusBatchCreatedEvent.class);
        final String orderBusinessId = "obid";
        final UUID orderId = UUID.randomUUID();
        event.setReferences(PreziusBatchCreatedEventReferences
                                    .newBuilder()
                                    .setBusinessPartnerAndIntermediaryReference(BusinessPartnerReference
                                                                                        .newBuilder()
                                                                                        .setBusinessPartnerId(businessPartnerId)
                                                                                        .setIntermediaryBusinessPartnerId(intermediaryBpId)
                                                                                        .build())
                                    .setControlOfficeReference(ControlOfficeReference
                                                                       .newBuilder()
                                                                       .setControlOffice(controlOffice.name())
                                                                       .build())
                                    .setBatchReference(BatchReference
                                                               .newBuilder()
                                                               .setBatchId(positionId.toString())
                                                               .build())
                                    .setOrderReference(OrderReference
                                                               .newBuilder()
                                                               .setOrderId(orderBusinessId)
                                                               .setType(orderType.name())
                                                               .build())
                                    .setOrderRef(BatchCreatedOrderReference
                                                         .newBuilder()
                                                         .setOrderId(orderId.toString())
                                                         .setOrderBusinessId(orderBusinessId)
                                                         .setType(orderType.name())
                                                         .build())
                                    .build());
        return event;
    }
}
