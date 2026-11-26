package ch.admin.bazg.prezius.input.testenvironment;

import ch.admin.bazg.prezius.input.InputServiceApplication;
import ch.admin.bazg.prezius.input.adapter.out.rest.charterainput.ProfileRegistry;
import ch.admin.bazg.prezius.input.application.ports.out.external.ProcessExternalDocumentsPort;
import ch.admin.bazg.prezius.input.application.ports.out.external.RegisterExternalDocumentContextPort;
import ch.admin.bazg.prezius.input.application.ports.out.message.PublishTransactionalEventsPort;
import ch.admin.bazg.prezius.input.testenvironment.mocks.JeapOAuth2RestClientBuilderFactoryMock;
import ch.admin.bit.jeap.messaging.kafka.KafkaConfiguration;
import ch.admin.bit.jeap.messaging.kafka.KafkaConsumerConfiguration;
import ch.admin.bit.jeap.messaging.kafka.serde.confluent.config.ConfluentSchemaRegistryAutoConfiguration;
import ch.admin.bit.jeap.messaging.mockkafka.KafkaMockTestConfig;
import ch.admin.bit.jeap.messaging.transactionaloutbox.messaging.OutboxMessagingConfig;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.OutboxConfig;
import ch.admin.bit.jeap.messaging.transactionaloutbox.scheduling.OutboxSchedulingConfig;
import ch.admin.bit.jeap.messaging.transactionaloutbox.transaction.OutboxTransactionConfig;
import ch.admin.bit.jeap.security.restclient.JeapOAuth2RestClientBuilderFactory;
import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.MOCK_MESSAGESENDER;

@Configuration
@Import(value = {InputServiceApplication.class})
@EnableAutoConfiguration(exclude = {
        OutboxSchedulingConfig.class,
        OutboxTransactionConfig.class,
        OutboxMessagingConfig.class,
        OutboxConfig.class,
        ConfluentSchemaRegistryAutoConfiguration.class,
        KafkaAutoConfiguration.class,
        KafkaConfiguration.class,
        KafkaConsumerConfiguration.class
})
public class ITMockConfiguration {

    @Bean
    @Primary
    @Profile(ProfileRegistry.CHARTERA_INPUT_MOCK)
    public RegisterExternalDocumentContextPort registerExternalDocumentContextPort() {
        return Mockito.mock();
    }

    @Bean
    @Primary
    @Profile(ProfileRegistry.CHARTERA_INPUT_MOCK)
    public ProcessExternalDocumentsPort processExternalDocumentsPort() {
        return Mockito.mock();
    }

    @Bean
    @Primary
    @Profile(MOCK_MESSAGESENDER)
    public PublishTransactionalEventsPort publishTransactionalEventsPort() {
        return Mockito.mock();
    }

    @Bean
    @Primary
    @Profile(MOCK_JEAPRESTCLIENT)
    public JeapOAuth2RestClientBuilderFactory jeapOAuth2RestClientBuilderFactory() {
        return new JeapOAuth2RestClientBuilderFactoryMock();
    }
}
