package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.BatchCreatedOrderReference;
import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.OrderType;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class PreziusBatchCreatedEventAdapter {

    private final CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusBatchCreatedEvent event) {
        final String businessPartnerId = event.getReferences().getBusinessPartnerAndIntermediaryReference().getBusinessPartnerId();
        final String intermediaryBusinessPartnerId = event.getReferences().getBusinessPartnerAndIntermediaryReference().getIntermediaryBusinessPartnerId();
        final ControlOffice controlOffice = ControlOffice.valueOf(event.getReferences().getControlOfficeReference().getControlOffice());
        final String positionId = event.getReferences().getBatchReference().getBatchId();
        final DocumentSource documentSource = extractDocumentSource(event.getReferences().getOrderRef());
        createContextAndDocumentsUseCase.process(new CreateContextAndDocumentsUseCase.Input(
                documentSource,
                positionId,
                controlOffice,
                businessPartnerId,
                intermediaryBusinessPartnerId,
                null
                ));
    }

    private DocumentSource extractDocumentSource(final BatchCreatedOrderReference orderReference) {
        final OrderType orderType = OrderType.valueOf(orderReference.getType());
        return orderType == OrderType.HALLMARKING
                ? DocumentSource.HALLMARKING_POSITION
                : DocumentSource.ANALYSIS_POSITION;
    }

}
