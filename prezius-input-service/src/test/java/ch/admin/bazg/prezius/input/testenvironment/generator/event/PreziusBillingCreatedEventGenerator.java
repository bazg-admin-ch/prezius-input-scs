package ch.admin.bazg.prezius.input.testenvironment.generator.event;

import ch.admin.bazg.prezius.BillingCreatedBusinessPartnerReference;
import ch.admin.bazg.prezius.BillingCreatedInvoiceReference;
import ch.admin.bazg.prezius.BillingCreatedOrderReference;
import ch.admin.bazg.prezius.BillingType;
import ch.admin.bazg.prezius.PreziusBillingCreatedEvent;
import ch.admin.bazg.prezius.PreziusBillingCreatedEventReferences;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventIdentity;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventPublisher;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventType;

import java.time.Instant;

public class PreziusBillingCreatedEventGenerator {

    public static PreziusBillingCreatedEvent generate() {
        return generate(BillingType.HALLMARKING_ORDER, ControlOffice.BASC, "business-partner-id", "invoice-id");
    }

    public static PreziusBillingCreatedEvent generate(final BillingType billingType,
                                               final ControlOffice controlOffice,
                                               final String businessPartnerId,
                                               final String invoiceId) {

        return PreziusBillingCreatedEvent.newBuilder()
                .setIdentity(AvroDomainEventIdentity
                        .newBuilder()
                        .setEventId("12345678")
                        .setIdempotenceId("abcdefgh")
                        .setCreated(Instant.now())
                        .build())
                .setType(AvroDomainEventType
                        .newBuilder()
                        .setName("PreziusBillingCreatedEvent")
                        .setVersion("1.4.2")
                        .build())
                .setPublisher(AvroDomainEventPublisher
                        .newBuilder()
                        .setSystem("Dazit")
                        .setService("Prezius")
                        .build())
                .setReferences(PreziusBillingCreatedEventReferences.newBuilder()
                        .setOrderReference(BillingCreatedOrderReference.newBuilder()
                                .setType("HALLMARKING_ORDER")
                                .setBillingType(billingType)
                                .setBillableId("billable-id")
                                .setBillableBusinessId("billable-business-id")
                                .build())
                        .setBusinessPartnerReference(BillingCreatedBusinessPartnerReference.newBuilder()
                                .setBusinessPartnerId(businessPartnerId)
                                .setControlOffice(controlOffice.name())
                                .build())
                        .setInvoiceReference(BillingCreatedInvoiceReference.newBuilder()
                                .setInvoiceId(invoiceId)
                                .build())
                        .build())
                .setDomainEventVersion("1.4.2")
                .build();
    }
}
