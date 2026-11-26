package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusAnalysisSeriesSubmittedEvent;
import ch.admin.bazg.prezius.Tenant;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.input.application.ports.in.CreateContextAndDocumentsUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
class PreziusAnalysisSeriesSubmittedEventAdapter {

    private final CreateContextAndDocumentsUseCase createContextAndDocumentsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusAnalysisSeriesSubmittedEvent event) {
        final String analysisSeriesId = event.getReferences().getAnalysisSeriesReference().getAnalysisSeriesId();
        final ControlOffice controlOffice = event.getPayload().getTenant().equals(Tenant.BAZG) ? ControlOffice.ZEMK : ControlOffice.CDFC;
        createContextAndDocumentsUseCase.process(new CreateContextAndDocumentsUseCase.Input(
                DocumentSource.ANALYSIS_SERIES,
                analysisSeriesId,
                controlOffice, null, null, null
                ));
    }

}
