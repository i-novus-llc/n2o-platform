package net.n2oapp.platform.loader.client.auth;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.util.Map;

/**
 * Добавляет заголовок авторизации из {@link ClientContext} по URL запроса, если заголовок ещё не задан.
 */
public class AuthClientHttpRequestInterceptor implements ClientHttpRequestInterceptor {

    private final Map<String, ClientContext> contextStorage;

    public AuthClientHttpRequestInterceptor(Map<String, ClientContext> contextStorage) {
        this.contextStorage = contextStorage;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        HttpHeaders headers = request.getHeaders();
        if (contextStorage != null && !headers.containsHeader(HttpHeaders.AUTHORIZATION)) {
            ClientContext ctx = contextStorage.get(request.getURI().toString());
            if (ctx != null) {
                String accessToken = ctx.getAccessToken();
                if (accessToken != null)
                    headers.set(HttpHeaders.AUTHORIZATION, String.format("%s %s", ctx.getTokenType(), accessToken));
            }
        }
        return execution.execute(request, body);
    }
}
