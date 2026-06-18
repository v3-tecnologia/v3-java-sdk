package br.com.v3.sdk.auth;

import br.com.v3.sdk.api.ApplyClient;
import br.com.v3.sdk.core.ApplyClientProvider;
import br.com.v3.sdk.core.V3ClientFactory;
import br.com.v3.sdk.http.DefaultHttpClientFactory;
import br.com.v3.sdk.http.HttpApplyClient;
import br.com.v3.sdk.http.HttpClientFactory;

/**
 * Default provider that wires OAuth2 auth with the generic HTTP apply transport.
 */
public final class DefaultApplyClientProvider implements ApplyClientProvider {

    @Override
    public ApplyClient create(V3ClientFactory.Config config) {
        String baseUrl = config.environment().buildBaseUrl(config.tenant());
        String tokenEndpoint = baseUrl + "/v1/auth/token";
        HttpClientFactory httpClientFactory = new DefaultHttpClientFactory(config.requestTimeoutSeconds());
        AuthenticationService authService = new OAuth2AuthenticationService(
                config.tenant(),
                config.secret(),
                tokenEndpoint,
                httpClientFactory);

        return new HttpApplyClient(baseUrl, authService, httpClientFactory);
    }
}
