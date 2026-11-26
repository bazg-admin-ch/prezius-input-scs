package ch.admin.bazg.prezius.input.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.ApplicationApprovedReference;
import ch.admin.bazg.prezius.event.application.PreziusApplicationApprovedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationApprovedReferences;
import ch.admin.bazg.prezius.input.application.ports.in.ConfirmContextUseCase;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventIdentity;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventPublisher;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventType;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusApplicationApprovedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private static final String APPLICATION_ID = UUID.randomUUID().toString();

    @Mock
    private ConfirmContextUseCase confirmContextUseCase;

    @InjectMocks
    private PreziusApplicationApprovedEventAdapter adapterUnderTest;

    @Test
    void whenReceiveEvent_thenCallConfirmContextUseCaseWithApplicationId() {
        final PreziusApplicationApprovedEvent event = generateEvent(APPLICATION_ID);

        adapterUnderTest.process(event);

        verify(confirmContextUseCase).process(APPLICATION_ID);
    }

    private PreziusApplicationApprovedEvent generateEvent(final String applicationId) {
        return PreziusApplicationApprovedEvent.newBuilder()
                .setIdentity(AvroDomainEventIdentity.newBuilder()
                        .setEventId(UUID.randomUUID().toString())
                        .setIdempotenceId(UUID.randomUUID().toString())
                        .setCreated(Instant.now())
                        .build())
                .setType(AvroDomainEventType.newBuilder()
                        .setName("PreziusApplicationApprovedEvent")
                        .setVersion("1.1.0")
                        .build())
                .setPublisher(AvroDomainEventPublisher.newBuilder()
                        .setSystem("PREZIUS")
                        .setService("prezius-application-scs")
                        .build())
                .setReferences(PreziusApplicationApprovedReferences.newBuilder()
                        .setApplicationApprovedReference(ApplicationApprovedReference.newBuilder()
                                .setApplicationId(applicationId)
                                .build())
                        .build())
                .setDomainEventVersion("1.1.0")
                .build();
    }
}
