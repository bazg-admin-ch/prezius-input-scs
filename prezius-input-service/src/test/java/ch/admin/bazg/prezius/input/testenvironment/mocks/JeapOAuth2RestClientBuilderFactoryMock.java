package ch.admin.bazg.prezius.input.testenvironment.mocks;

import ch.admin.bit.jeap.security.restclient.JeapOAuth2RestClientBuilderFactory;
import org.springframework.web.client.RestClient;

public class JeapOAuth2RestClientBuilderFactoryMock implements JeapOAuth2RestClientBuilderFactory {

    @Override
    public RestClient.Builder createForClientRegistryId(String clientId) {
        return RestClient.builder();
    }

    @Override
    public RestClient.Builder createForClientRegistryIdPreferringTokenFromIncomingRequest(String clientId) {
        return RestClient.builder();
    }

    @Override
    public RestClient.Builder createForTokenFromIncomingRequest() {
        return RestClient.builder();
    }
}