package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.LegacyFileAvailableDocumentType;
import ch.admin.bazg.prezius.PreziusBatchCancelledEvent;
import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusBillingCreatedEvent;
import ch.admin.bazg.prezius.PreziusInvoiceCreatedEvent;
import ch.admin.bazg.prezius.Tenant;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.OrderType;
import ch.admin.bazg.prezius.common.kafka.consumer.PreziusMessageConsumer;
import ch.admin.bazg.prezius.event.application.PreziusApplicationApprovedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationCreatedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDeletedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationDocumentsRejectedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationReadyForApprovalEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationSubmittedEvent;
import ch.admin.bazg.prezius.event.application.accepted.v1.PreziusApplicationAcceptedEvent;
import ch.admin.bazg.prezius.event.application.PreziusAuditCaseCanceledEvent;
import ch.admin.bazg.prezius.event.application.PreziusAuditCaseClosedEvent;
import ch.admin.bazg.prezius.event.application.documentreview.PreziusAuditDocumentReviewStartedEvent;
import ch.admin.bazg.prezius.event.application.draftrequireddocumentschanged.v1.PreziusDraftApplicationRequiredDocumentsChangedEvent;
import ch.admin.bazg.prezius.event.application.auditstarted.PreziusAuditStartedEvent;
import ch.admin.bazg.prezius.event.registration.auditdocumentsrequested.PreziusAuditDocumentsRequestedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.input.testenvironment.generator.event.PreziusAnalysisSeriesSubmittedEventGenerator;
import ch.admin.bazg.prezius.input.testenvironment.generator.event.PreziusBatchCancelledEventGenerator;
import ch.admin.bazg.prezius.input.testenvironment.generator.event.PreziusBatchCreatedEventGenerator;
import ch.admin.bazg.prezius.input.testenvironment.generator.event.PreziusBillingCreatedEventGenerator;
import ch.admin.bazg.prezius.input.testenvironment.generator.event.PreziusInvoiceCreatedEventGenerator;
import ch.admin.bazg.prezius.input.testenvironment.generator.event.PreziusLegacyFileAvailableEventGenerator;
import ch.admin.bit.jeap.messaging.avro.AvroMessage;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

import java.util.UUID;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@SuppressWarnings("unchecked")
@ExtendWith(MockitoExtension.class)
class KafkaEventConsumerTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private KafkaEventConsumer consumerUnderTest;
    @Mock
    private PreziusBatchCreatedEventAdapter batchCreatedEventAdapter;
    @Mock
    private PreziusBatchCancelledEventAdapter batchCancelledEventAdapter;
    @Mock
    private PreziusInvoiceCreatedEventAdapter invoiceCreatedEventAdapter;
    @Mock
    private PreziusBillingCreatedEventAdapter billingCreatedEventAdapter;
    @Mock
    private PreziusAnalysisSeriesSubmittedEventAdapter analysisSeriesSubmittedEventAdapter;
    @Mock
    private PreziusLegacyFileAvailableEventAdapter preziusLegacyFileAvailableEventAdapter;
    @Mock
    private PreziusApplicationSubmittedEventAdapter applicationSubmittedEventAdapter;
    @Mock
    private PreziusApplicationCreatedEventAdapter applicationCreatedEventAdapter;
    @Mock
    private PreziusApplicationAcceptedEventAdapter applicationAcceptedEventAdapter;
    @Mock
    private PreziusDraftApplicationRequiredDocumentsChangedEventAdapter draftApplicationRequiredDocumentsChangedEventAdapter;
    @Mock
    private PreziusApplicationReadyForApprovalEventAdapter applicationReadyForApprovalEventAdapter;
    @Mock
    private PreziusApplicationDocumentsRejectedEventAdapter applicationDocumentsRejectedEventAdapter;
    @Mock
    private PreziusApplicationApprovedEventAdapter applicationApprovedEventAdapter;
    @Mock
    private PreziusApplicationDeletedEventAdapter preziusApplicationDeletedEventAdapter;
    @Mock
    private PreziusRegistrationCreatedEventAdapter registrationCreatedEventAdapter;
    @Mock
    private PreziusAuditDocumentReviewStartedEventAdapter auditDocumentReviewStartedEventAdapter;
    @Mock
    private PreziusAuditCaseClosedEventAdapter auditCaseClosedEventAdapter;
    @Mock
    private PreziusAuditCaseCanceledEventAdapter auditCaseCanceledEventAdapter;
    @Mock
    private PreziusAuditStartedEventAdapter auditStartedEventAdapter;
    @Mock
    private PreziusAuditDocumentsRequestedEventAdapter auditDocumentsRequestedEventAdapter;
    @Mock
    private Acknowledgment acknowledgmentMock;
    @Mock
    private PreziusMessageConsumer messageConsumer;

    private final PreziusBatchCreatedEventGenerator preziusBatchCreatedEventGenerator = new PreziusBatchCreatedEventGenerator();
    private final PreziusBatchCancelledEventGenerator preziusBatchCancelledEventGenerator = new PreziusBatchCancelledEventGenerator();
    private final PreziusInvoiceCreatedEventGenerator preziusInvoiceCreatedEventGenerator = new PreziusInvoiceCreatedEventGenerator();
    private final PreziusAnalysisSeriesSubmittedEventGenerator analysisSeriesSubmittedEventGenerator = new PreziusAnalysisSeriesSubmittedEventGenerator();
    private final PreziusLegacyFileAvailableEventGenerator preziusLegacyFileAvailableEventGenerator = new PreziusLegacyFileAvailableEventGenerator();
    private static final String BATCH_ID = "batchId";
    private static final String ORDER_ID = "orderBusinessId";

    @Test
    void consume_whenBatchCreatedEventReceived_thenCallPreziusBatchCreatedEventProcessor() {
        final PreziusBatchCreatedEvent event = this.preziusBatchCreatedEventGenerator.generate(
                UUID.randomUUID(), ControlOffice.BASC,
                OrderType.HALLMARKING, "1", "2");

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(batchCreatedEventAdapter).process(event);
    }

    @Test
    void consume_whenInvoiceCreatedEventReceived_thenCallPreziusInvoiceCreatedEventProcessor() {
        final PreziusInvoiceCreatedEvent event = this.preziusInvoiceCreatedEventGenerator.generate(
                UUID.randomUUID(), ControlOffice.BIEC, "bp", null);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(invoiceCreatedEventAdapter).process(event);
    }

    @Test
    void consume_whenBillingCreatedEventReceived_thenCallPreziusBillingCreatedEventProcessor() {
        final PreziusBillingCreatedEvent event = PreziusBillingCreatedEventGenerator.generate();

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(billingCreatedEventAdapter).process(event);
    }

    @Test
    void consume_whenBatchCancelledEventReceived_thenCallPreziusBatchCancelledEventAdapter() {
        final PreziusBatchCancelledEvent event = this.preziusBatchCancelledEventGenerator.generate(BATCH_ID, ORDER_ID);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(batchCancelledEventAdapter).process(event);
    }

    @Test
    void consume_whenAnalysisSeriesSubmittedEventReceived_thenCallPreziusAnalysisSeriesSubmittedEventAdapter() {
        final var analysisSeriesId = UUID.randomUUID();
        final var event = analysisSeriesSubmittedEventGenerator.generate(analysisSeriesId, Tenant.BAZG);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(analysisSeriesSubmittedEventAdapter).process(event);
    }

    @Test
    void consume_whenPreziusLegacyFileAvailableEventReceived_thenCallPreziusLegacyFileAvailableEventAdapter() {
        final var correlationId = UUID.randomUUID().toString();
        final var legacyFileObjectKey = UUID.randomUUID().toString();
        final var event = preziusLegacyFileAvailableEventGenerator.generate(correlationId,
                                                                                                   LegacyFileAvailableDocumentType.ANALYSIS_PROTOCOL,
                                                                                                   legacyFileObjectKey);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(preziusLegacyFileAvailableEventAdapter).process(event);
    }

    @Test
    void consume_whenPreziusApplicationSubmittedEventReceived_thenCallPreziusApplicationSubmittedEventAdapter() {
        final var event = mock(PreziusApplicationSubmittedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(applicationSubmittedEventAdapter).process(event);
    }

    @Test
    void consume_whenPreziusApplicationReadyForApprovalEventReceived_thenCallPreziusApplicationReadyForApprovalEventAdapter() {
        final var event = mock(PreziusApplicationReadyForApprovalEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(applicationReadyForApprovalEventAdapter).process(event);
    }
    @Test
    void consume_whenApplicationCreatedEventReceived_thenCallPreziusApplicationCreatedEventAdapter() {
        final var event = mock(PreziusApplicationCreatedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(applicationCreatedEventAdapter).process(event);
    }

    @Test
    void consume_whenApplicationAcceptedEventReceived_thenCallPreziusApplicationAcceptedEventAdapter() {
        final var event = mock(PreziusApplicationAcceptedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(applicationAcceptedEventAdapter).process(event);
    }

    @Test
    void consume_whenDraftApplicationRequiredDocumentsChangedEventReceived_thenCallDraftApplicationRequiredDocumentsChangedEventAdapter() {
        final var event = mock(PreziusDraftApplicationRequiredDocumentsChangedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(draftApplicationRequiredDocumentsChangedEventAdapter).process(event);
    }

    @Test
    void consume_whenPreziusApplicationDeletedEventReceived_thenCallPreziusApplicationDeletedEventAdapter() {
        final var event = mock(PreziusApplicationDeletedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(preziusApplicationDeletedEventAdapter).process(event);
    }

    @Test
    void consume_whenApplicationApprovedEventReceived_thenCallPreziusApplicationApprovedEventAdapter() {
        final var event = mock(PreziusApplicationApprovedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(applicationApprovedEventAdapter).process(event);
    }

    @Test
    void consume_whenApplicationDocumentsRejectedEvent_thenCallPreziusApplicationDocumentsRejectedEventAdapter() {
        final var event = mock(PreziusApplicationDocumentsRejectedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(applicationDocumentsRejectedEventAdapter).process(event);
    }

    @Test
    void consume_whenPreziusRegistrationCreatedEventReceived_thenCallPreziusRegistrationCreatedEventAdapter() {
        final var event = mock(PreziusRegistrationCreatedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(registrationCreatedEventAdapter).process(event);
    }

    @Test
    void consume_whenPreziusAuditDocumentReviewStartedEventReceived_thenCallPreziusAuditDocumentReviewStartedEventAdapter() {
        final var event = mock(PreziusAuditDocumentReviewStartedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(auditDocumentReviewStartedEventAdapter).process(event);
    }

    @Test
    void consume_whenPreziusAuditCaseClosedEventReceived_thenCallPreziusAuditCaseClosedEventAdapter() {
        final var event = mock(PreziusAuditCaseClosedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(auditCaseClosedEventAdapter).process(event);
    }

    @Test
    void consume_whenPreziusAuditCaseCanceledEventReceived_thenCallPreziusAuditCaseCanceledEventAdapter() {
        final var event = mock(PreziusAuditCaseCanceledEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(auditCaseCanceledEventAdapter).process(event);
    }

    @Test
    void consume_whenPreziusAuditStartedEventReceived_thenCallPreziusAuditStartedEventAdapter() {
        final var event = mock(PreziusAuditStartedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(auditStartedEventAdapter).process(event);
    }

    @Test
    void consume_whenPreziusAuditDocumentsRequestedEventReceived_thenCallPreziusAuditDocumentsRequestedEventAdapter() {
        final var event = mock(PreziusAuditDocumentsRequestedEvent.class);

        this.consumerUnderTest.consume(event, acknowledgmentMock);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(messageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), eq(acknowledgmentMock));
        argumentCaptor.getValue().accept(event);
        verify(auditDocumentsRequestedEventAdapter).process(event);
    }
}
