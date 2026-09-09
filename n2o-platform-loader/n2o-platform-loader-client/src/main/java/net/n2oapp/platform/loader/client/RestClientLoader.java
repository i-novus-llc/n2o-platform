package net.n2oapp.platform.loader.client;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.net.URI;

/**
 * Загрузчик данных через REST API
 *
 * @param <T> Тип данных
 */
public abstract class RestClientLoader<T> implements ClientLoader {
    private RestClient restClient;
    private String endpointPattern = "/loaders/{subject}/{target}";

    public RestClientLoader(RestClient restClient) {
        this.restClient = restClient;
    }

    public RestClientLoader(RestClient restClient, String endpointPattern) {
        this.restClient = restClient;
        this.endpointPattern = endpointPattern;
    }

    @Override
    public void load(URI server, String subject, String target, Resource file) {
        T data = getData(file);
        MultiValueMap<String, String> extraHeaders = getHeaders();
        ResponseEntity<String> response = restClient.post()
                .uri(getUrl(server, subject, target))
                .headers(headers -> {
                    if (extraHeaders != null)
                        extraHeaders.forEach(headers::addAll);
                })
                .body(data)
                .retrieve()
                .toEntity(String.class);
        if (!response.getStatusCode().is2xxSuccessful())
            throw new LoadingException("Loading failed status " + response.getStatusCode().value() + " response " + response.getBody());
    }

    protected MultiValueMap<String, String> getHeaders() {
        return null;
    }

    protected abstract T getData(Resource file);

    protected String getUrl(URI server, String subject, String target) {
        String serverUrl = (server.toString().endsWith("/") ?
                server.toString().substring(0, server.toString().length() - 1) :
                server.toString());
        return serverUrl + endpointPattern.replace("{subject}", subject).replace("{target}", target);
    }

    public RestClient getRestClient() {
        return restClient;
    }

    public void setEndpointPattern(String endpointPattern) {
        this.endpointPattern = endpointPattern;
    }
}
