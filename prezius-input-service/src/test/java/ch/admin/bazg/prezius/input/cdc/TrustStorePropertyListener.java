package ch.admin.bazg.prezius.input.cdc;

import org.springframework.test.context.TestContext;
import org.springframework.test.context.TestExecutionListener;

import java.util.Objects;

public class TrustStorePropertyListener implements TestExecutionListener {

    /**
     * Set trust store with certificate to access pactbroker before test execution
     */
    @Override
    public void beforeTestClass(TestContext testContext) throws Exception {
        String filePath = Objects.requireNonNull(Thread.currentThread()
                .getContextClassLoader().getResource("truststore.jks")).getFile();
        System.setProperty("javax.net.ssl.trustStore", filePath);
        System.setProperty("javax.net.ssl.trustStorePassword", "changeit");
    }
}
