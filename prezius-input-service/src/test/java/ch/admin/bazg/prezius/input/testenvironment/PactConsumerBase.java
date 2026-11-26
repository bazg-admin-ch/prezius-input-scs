package ch.admin.bazg.prezius.input.testenvironment;

import au.com.dius.pact.consumer.junit.MockServerConfig;
import au.com.dius.pact.consumer.junit5.PactConsumerTest;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.client.configuration.JeapOAuth2IntegrationTestClientConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.ObjectMapper;

import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.MOCK_JOB_SCHEDULERS;
import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.input.testenvironment.mocks.MockProfiles.TEST;

@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_JOB_SCHEDULERS})
@SpringBootTest
@PactConsumerTest
@PactTestFor(pactVersion = PactSpecVersion.V4)
@MockServerConfig(hostInterface = "localhost", port = "8888")
@Import(JeapOAuth2IntegrationTestClientConfiguration.class)
public abstract class PactConsumerBase {
    @Autowired
    protected MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;
    protected final String CONSUMER = "bazg-prezius-input-scs";
    @Autowired
    protected ObjectMapper objectMapper;
}
