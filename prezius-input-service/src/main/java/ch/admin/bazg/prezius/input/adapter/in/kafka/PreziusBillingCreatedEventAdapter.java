package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.BillingType;
import ch.admin.bazg.prezius.PreziusBillingCreatedEvent;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
@RequiredArgsConstructor
class PreziusBillingCreatedEventAdapter {

    private final CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusBillingCreatedEvent event) {
        if(event.getReferences().getOrderReference().getBillingType() == BillingType.MANUAL) {
            final ControlOffice controlOffice = ControlOffice.valueOf(event.getReferences().getBusinessPartnerReference().getControlOffice());
            final String businessPartnerId = event.getReferences().getBusinessPartnerReference().getBusinessPartnerId();
            final String invoiceId = event.getReferences().getInvoiceReference().getInvoiceId();

            createContextAndDocumentsUseCase.process(new CreateContextAndDocumentsUseCase.Input(
                    DocumentSource.INVOICE,
                    invoiceId,
                    controlOffice,
                    businessPartnerId,
                    null,
                    Set.of(DocumentType.ADDITIONAL_INVOICE_DOCUMENTS)
            ));
        }
    }
}
