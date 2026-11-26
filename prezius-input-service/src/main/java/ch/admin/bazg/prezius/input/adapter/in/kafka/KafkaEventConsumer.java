package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusAnalysisSeriesSubmittedEvent;
import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusBillingCreatedEvent;
import ch.admin.bazg.prezius.PreziusInvoiceCreatedEvent;
import ch.admin.bazg.prezius.PreziusLegacyFileAvailableEvent;
import ch.admin.bazg.prezius.common.kafka.consumer.PreziusMessageConsumer;
import ch.admin.bazg.prezius.event.application.PreziusApplicationApprovedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationCreatedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDeletedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDocumentsRejectedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationReadyForApprovalEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationSubmittedEvent;
import ch.admin.bazg.prezius.event.application.accepted.v1.PreziusApplicationAcceptedEvent;
import ch.admin.bazg.prezius.event.application.draftrequireddocumentschanged.v1.PreziusDraftApplicationRequiredDocumentsChangedEvent;
import ch.admin.bazg.prezius.event.application.PreziusAuditCaseCanceledEvent;
import ch.admin.bazg.prezius.event.application.PreziusAuditCaseClosedEvent;
import ch.admin.bazg.prezius.event.application.documentreview.PreziusAuditDocumentReviewStartedEvent;
import ch.admin.bazg.prezius.event.application.auditstarted.PreziusAuditStartedEvent;
import ch.admin.bazg.prezius.event.registration.auditdocumentsrequested.PreziusAuditDocumentsRequestedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class KafkaEventConsumer {
    private final PreziusBatchCreatedEventAdapter batchCreatedEventAdapter;
    private final PreziusBatchCancelledEventAdapter batchCancelledEventAdapter;
    private final PreziusInvoiceCreatedEventAdapter invoiceCreatedEventAdapter;
    private final PreziusBillingCreatedEventAdapter billingCreatedEventAdapter;
    private final PreziusAnalysisSeriesSubmittedEventAdapter analysisSeriesSubmittedEventAdapter;
    private final PreziusLegacyFileAvailableEventAdapter preziusLegacyFileAvailableEventAdapter;
    private final PreziusApplicationSubmittedEventAdapter applicationSubmittedEventAdapter;
    private final PreziusApplicationReadyForApprovalEventAdapter applicationReadyForApprovalEventAdapter;
    private final PreziusApplicationCreatedEventAdapter applicationCreatedEventAdapter;
    private final PreziusApplicationAcceptedEventAdapter applicationAcceptedEventAdapter;
    private final PreziusDraftApplicationRequiredDocumentsChangedEventAdapter draftApplicationRequiredDocumentsChangedEventAdapter;
    private final PreziusApplicationApprovedEventAdapter applicationApprovedEventAdapter;
    private final PreziusApplicationDocumentsRejectedEventAdapter applicationDocumentsRejectedEventAdapter;
    private final PreziusApplicationDeletedEventAdapter preziusApplicationDeletedEventAdapter;
    private final PreziusRegistrationCreatedEventAdapter registrationCreatedEventAdapter;
    private final PreziusAuditDocumentReviewStartedEventAdapter auditDocumentReviewStartedEventAdapter;
    private final PreziusAuditCaseClosedEventAdapter auditCaseClosedEventAdapter;
    private final PreziusAuditCaseCanceledEventAdapter auditCaseCanceledEventAdapter;
    private final PreziusAuditStartedEventAdapter auditStartedEventAdapter;
    private final PreziusAuditDocumentsRequestedEventAdapter auditDocumentsRequestedEventAdapter;
    private final PreziusMessageConsumer messageConsumer;

    @KafkaListener(topics = {PreziusBatchCreatedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusBatchCreatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> batchCreatedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusBatchCancelledEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusBatchCancelledEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> batchCancelledEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusInvoiceCreatedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusInvoiceCreatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> invoiceCreatedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusBillingCreatedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusBillingCreatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> billingCreatedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusAnalysisSeriesSubmittedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusAnalysisSeriesSubmittedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> analysisSeriesSubmittedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusLegacyFileAvailableEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusLegacyFileAvailableEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusLegacyFileAvailableEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusApplicationSubmittedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusApplicationSubmittedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> applicationSubmittedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusApplicationReadyForApprovalEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusApplicationReadyForApprovalEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> applicationReadyForApprovalEventAdapter.process(event), event, ack);
    }
    @KafkaListener(topics = {PreziusApplicationCreatedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusApplicationCreatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> applicationCreatedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusApplicationAcceptedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusApplicationAcceptedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> applicationAcceptedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusDraftApplicationRequiredDocumentsChangedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusDraftApplicationRequiredDocumentsChangedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> draftApplicationRequiredDocumentsChangedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusApplicationApprovedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusApplicationApprovedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> applicationApprovedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusApplicationDocumentsRejectedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusApplicationDocumentsRejectedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> applicationDocumentsRejectedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusApplicationDeletedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusApplicationDeletedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusApplicationDeletedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusRegistrationCreatedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusRegistrationCreatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> registrationCreatedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusAuditDocumentReviewStartedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusAuditDocumentReviewStartedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> auditDocumentReviewStartedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusAuditCaseClosedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusAuditCaseClosedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> auditCaseClosedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusAuditCaseCanceledEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusAuditCaseCanceledEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> auditCaseCanceledEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusAuditStartedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusAuditStartedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> auditStartedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusAuditDocumentsRequestedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusAuditDocumentsRequestedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> auditDocumentsRequestedEventAdapter.process(event), event, ack);
    }
}
