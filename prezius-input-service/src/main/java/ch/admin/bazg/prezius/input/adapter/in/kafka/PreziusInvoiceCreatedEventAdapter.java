package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusInvoiceCreatedEvent;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class PreziusInvoiceCreatedEventAdapter {

    private final CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusInvoiceCreatedEvent event) {
        final String businessPartnerId = event.getReferences().getBusinessPartnerAndIntermediaryReference().getBusinessPartnerId();
        final String intermediaryBusinessPartnerId = event.getReferences().getBusinessPartnerAndIntermediaryReference().getIntermediaryBusinessPartnerId();
        final ControlOffice controlOffice = ControlOffice.valueOf(event.getReferences().getControlOfficeReference().getControlOffice());
        final String invoiceId = event.getReferences().getInvoiceReference().getInvoiceId();
        createContextAndDocumentsUseCase.process(new CreateContextAndDocumentsUseCase.Input(
                DocumentSource.INVOICE,
                invoiceId,
                controlOffice,
                businessPartnerId,
                intermediaryBusinessPartnerId,
                null
                ));
    }

}
