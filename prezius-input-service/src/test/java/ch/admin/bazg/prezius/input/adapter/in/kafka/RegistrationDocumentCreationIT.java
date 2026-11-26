package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.common.exceptions.MessageProcessingException;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEventReferences;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationCreatedReference;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.Input;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.RegistrationInput;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.Result;
import ch.admin.bazg.prezius.input.application.ports.in.BackfillRegistrationDocumentsUseCase.Status;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.domain.Document;
import ch.admin.bazg.prezius.input.testenvironment.PostgreSqlITBase;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventIdentity;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventPublisher;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static ch.admin.bit.jeap.messaging.avro.errorevent.MessageHandlerExceptionInformation.Temporality.TEMPORARY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class RegistrationDocumentCreationIT extends PostgreSqlITBase {

    @Autowired
    private BackfillRegistrationDocumentsUseCase backfillUnderTest;
    @Autowired
    private KafkaEventConsumer consumerUnderTest;
    @MockitoBean
    private ProcessExternalDocumentsPort processExternalDocumentsPort;

    @Test
    void whenDelayedEventFollowsBackfill_thenAcknowledgeWithoutAnotherExternalCreation() {
        final UUID id = UUID.randomUUID();
        assertThat(backfill(id)).extracting(Result::status).containsExactly(Status.CREATED);
        final Acknowledgment acknowledgment = mock();

        consumerUnderTest.consume(event(id), acknowledgment);

        verify(acknowledgment).acknowledge();
        assertSingleCreation(id);
    }

    @Test
    void whenBackfillFollowsEvent_thenSkipWithoutAnotherExternalCreation() {
        final UUID id = UUID.randomUUID();
        consumerUnderTest.consume(event(id), mock());

        assertThat(backfill(id)).extracting(Result::status).containsExactly(Status.SKIPPED);

        assertSingleCreation(id);
    }

    @ParameterizedTest
    @CsvSource({"BACKFILL, BACKFILL", "BACKFILL, KAFKA", "KAFKA, BACKFILL", "KAFKA, KAFKA"})
    void whenCreationOverlaps_thenRejectBusyAttemptAndAllowIdempotentRetry(final CreationPath firstPath, final CreationPath secondPath) throws Exception {
        final UUID id = UUID.randomUUID();
        final var entered = new CountDownLatch(1);
        final var complete = new CountDownLatch(1);
        blockFirstCreation(entered, complete);
        final var retryEvent = event(id);

        try (final var executor = Executors.newSingleThreadExecutor()) {
            final var first = executor.submit(() -> createFresh(firstPath, id));
            try {
                assertThat(entered.await(10, TimeUnit.SECONDS)).isTrue();
                if (secondPath == CreationPath.BACKFILL) {
                    final var results = backfill(id);
                    assertThat(results).extracting(Result::status).containsExactly(Status.FAILED);
                    assertThat(results.getFirst().reason()).contains("currently being processed");
                } else {
                    final Acknowledgment acknowledgment = mock();
                    final var exception = assertThrows(MessageProcessingException.class,
                            () -> consumerUnderTest.consume(retryEvent, acknowledgment));
                    assertThat(exception.getTemporality()).isEqualTo(TEMPORARY);
                    assertThat(exception.getMessage()).contains("currently being processed");
                    verifyNoInteractions(acknowledgment);
                }
                verify(processExternalDocumentsPort).createDocument(any());
            } finally {
                complete.countDown();
            }
            first.get(10, TimeUnit.SECONDS);
        }

        if (secondPath == CreationPath.BACKFILL) {
            assertThat(backfill(id)).extracting(Result::status).containsExactly(Status.SKIPPED);
        } else {
            final Acknowledgment acknowledgment = mock();
            consumerUnderTest.consume(retryEvent, acknowledgment);
            verify(acknowledgment).acknowledge();
        }
        assertSingleCreation(id);
    }

    @Test
    void whenOneBatchEntryIsBusy_thenProcessOtherRegistrationIndependently() throws Exception {
        final UUID busyId = UUID.randomUUID();
        final UUID otherId = UUID.randomUUID();
        final var entered = new CountDownLatch(1);
        final var complete = new CountDownLatch(1);
        blockFirstCreation(entered, complete);

        try (final var executor = Executors.newSingleThreadExecutor()) {
            final var first = executor.submit(() -> backfill(busyId));
            try {
                assertThat(entered.await(10, TimeUnit.SECONDS)).isTrue();
                final var results = backfillUnderTest.process(new Input(List.of(entry(busyId), entry(otherId)), false));
                assertThat(results).extracting(Result::status).containsExactly(Status.FAILED, Status.CREATED);
                assertThat(documentRepository.findAll()).extracting(Document::getCorrelationId).containsExactly(otherId.toString());
            } finally {
                complete.countDown();
            }
            assertThat(first.get(10, TimeUnit.SECONDS)).extracting(Result::status).containsExactly(Status.CREATED);
        }
        assertThat(documentRepository.findAll()).extracting(Document::getCorrelationId)
                .containsExactlyInAnyOrder(busyId.toString(), otherId.toString());
        verify(processExternalDocumentsPort, times(2)).createDocument(any());
    }

    @Test
    void whenFailedEventIsRetried_thenReleaseLockAndCreateSuccessfully() {
        final UUID id = UUID.randomUUID();
        final var event = event(id);
        final Acknowledgment firstAcknowledgment = mock();
        doThrow(new IllegalStateException("Chartera unavailable")).when(processExternalDocumentsPort).createDocument(any());

        assertThatThrownBy(() -> consumerUnderTest.consume(event, firstAcknowledgment)).isInstanceOf(MessageProcessingException.class);
        verifyNoInteractions(firstAcknowledgment);
        assertThat(documentRepository.findAll()).isEmpty();
        reset(processExternalDocumentsPort);

        final Acknowledgment retryAcknowledgment = mock();
        consumerUnderTest.consume(event, retryAcknowledgment);

        verify(retryAcknowledgment).acknowledge();
        assertSingleCreation(id);
    }

    private void blockFirstCreation(final CountDownLatch entered, final CountDownLatch complete) {
        final var first = new AtomicBoolean(true);
        doAnswer(invocation -> {
            if (first.compareAndSet(true, false)) {
                entered.countDown();
                assertThat(complete.await(20, TimeUnit.SECONDS)).isTrue();
            }
            return null;
        }).when(processExternalDocumentsPort).createDocument(any());
    }

    private void createFresh(final CreationPath path, final UUID id) {
        if (path == CreationPath.BACKFILL) {
            assertThat(backfill(id)).extracting(Result::status).containsExactly(Status.CREATED);
        } else {
            consumerUnderTest.consume(event(id), mock());
        }
    }

    private List<Result> backfill(final UUID id) {
        return backfillUnderTest.process(new Input(List.of(entry(id)), false));
    }

    private static RegistrationInput entry(final UUID id) {
        return new RegistrationInput(id, "partner-12345");
    }

    private void assertSingleCreation(final UUID id) {
        assertThat(documentRepository.findAll()).singleElement().satisfies(document -> {
            assertThat(document.getCorrelationId()).isEqualTo(id.toString());
            assertThat(document.getDocType().getBazgCode()).isEqualTo("MBAAB");
            assertThat(document.getDocumentSource().getContextTypeId()).isEqualTo("PRDMP");
        });
        verify(processExternalDocumentsPort).createContext("PRDMP", id.toString(), "partner-12345");
        verify(processExternalDocumentsPort).createDocument(any());
    }

    private static PreziusRegistrationCreatedEvent event(final UUID registrationId) {
        final var reference = RegistrationCreatedReference.newBuilder()
                .setRegistrationId(registrationId.toString()).setBusinessId("PM-2026-000123")
                .setBusinessPartnerId("partner-12345").setSubtype(RegistrationSubtype.RESPONSIBILITY_MARK).build();
        final var event = new PreziusRegistrationCreatedEvent();
        event.setDomainEventVersion("1.0.0");
        event.setIdentity(AvroDomainEventIdentity.newBuilder().setEventId(UUID.randomUUID().toString())
                .setIdempotenceId(UUID.randomUUID().toString()).setCreated(Instant.now()).build());
        event.setType(AvroDomainEventType.newBuilder().setName("PreziusRegistrationCreatedEvent").setVersion("1.3.0").build());
        event.setPublisher(AvroDomainEventPublisher.newBuilder().setSystem("PREZIUS").setService("prezius-register-scs").build());
        event.setReferences(PreziusRegistrationCreatedEventReferences.newBuilder().setRegistrationReference(reference).build());
        return event;
    }

    enum CreationPath { BACKFILL, KAFKA }
}
