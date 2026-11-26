package ch.admin.bazg.prezius.input.adapter.out.rest.charterainput;

import ch.admin.bit.jeap.security.restclient.JeapOAuth2RestClientBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
@RequiredArgsConstructor
class CharteraInputRestClientConfig {

    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(3);

    private final CharteraInputRestProperties charteraInputRestProperties;
    private final JeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    @Bean
    @Qualifier
    @Profile("!" + ProfileRegistry.CHARTERA_INPUT_MOCK)
    public RestClient charteraInputRestClient() {
        final String clientId = charteraInputRestProperties.clientId();
        final String baseUrl = this.charteraInputRestProperties.apiUrl();
        final var httpClient = HttpClient.newBuilder().connectTimeout(REQUEST_TIMEOUT).build();
        final var requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(REQUEST_TIMEOUT);

        return restClientBuilderFactory
                .createForClientRegistryId(clientId)
                .requestFactory(requestFactory)
                .baseUrl(baseUrl)
                .build();
    }
}
