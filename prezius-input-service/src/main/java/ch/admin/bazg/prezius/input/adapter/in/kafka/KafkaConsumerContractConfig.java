package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusAnalysisSeriesSubmittedEvent;
import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusInvoiceCreatedEvent;
import ch.admin.bazg.prezius.PreziusBillingCreatedEvent;
import ch.admin.bazg.prezius.PreziusLegacyFileAvailableEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationApprovedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationCreatedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDeletedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDocumentsRejectedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationReadyForApprovalEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationSubmittedEvent;
import ch.admin.bazg.prezius.event.application.PreziusAuditCaseCanceledEvent;
import ch.admin.bazg.prezius.event.application.PreziusAuditCaseClosedEvent;
import ch.admin.bazg.prezius.event.application.accepted.v1.PreziusApplicationAcceptedEvent;
import ch.admin.bazg.prezius.event.application.documentreview.PreziusAuditDocumentReviewStartedEvent;
import ch.admin.bazg.prezius.event.application.draftrequireddocumentschanged.v1.PreziusDraftApplicationRequiredDocumentsChangedEvent;
import ch.admin.bazg.prezius.event.application.auditstarted.PreziusAuditStartedEvent;
import ch.admin.bazg.prezius.event.registration.auditdocumentsrequested.PreziusAuditDocumentsRequestedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bit.jeap.messaging.annotations.JeapMessageConsumerContracts;
import org.springframework.context.annotation.Configuration;

@JeapMessageConsumerContracts({
        PreziusBatchCreatedEvent.TypeRef.class,
        PreziusBatchCancelledEvent.TypeRef.class,
        PreziusInvoiceCreatedEvent.TypeRef.class,
        PreziusBillingCreatedEvent.TypeRef.class,
        PreziusAnalysisSeriesSubmittedEvent.TypeRef.class,
        PreziusLegacyFileAvailableEvent.TypeRef.class,
        PreziusApplicationSubmittedEvent.TypeRef.class,
        PreziusApplicationReadyForApprovalEvent.TypeRef.class,
        PreziusApplicationCreatedEvent.TypeRef.class,
        PreziusApplicationAcceptedEvent.TypeRef.class,
        PreziusDraftApplicationRequiredDocumentsChangedEvent.TypeRef.class,
        PreziusApplicationApprovedEvent.TypeRef.class,
        PreziusApplicationDeletedEvent.TypeRef.class,
        PreziusApplicationDocumentsRejectedEvent.TypeRef.class,
        PreziusRegistrationCreatedEvent.TypeRef.class,
        PreziusAuditDocumentReviewStartedEvent.TypeRef.class,
        PreziusAuditCaseClosedEvent.TypeRef.class,
        PreziusAuditCaseCanceledEvent.TypeRef.class,
        PreziusAuditStartedEvent.TypeRef.class,
        PreziusAuditDocumentsRequestedEvent.TypeRef.class
})
@Configuration
class KafkaConsumerContractConfig {
}
