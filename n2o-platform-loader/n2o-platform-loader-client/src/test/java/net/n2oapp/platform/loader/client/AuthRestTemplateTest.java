package net.n2oapp.platform.loader.client;

import net.n2oapp.platform.loader.client.auth.AuthClientHttpRequestInterceptor;
import net.n2oapp.platform.loader.client.auth.BasicAuthClientContext;
import net.n2oapp.platform.loader.client.auth.ClientContext;
import net.n2oapp.platform.loader.client.auth.OAuth2ClientContext;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;

@SpringBootTest(classes = TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthRestTemplateTest {

    @LocalServerPort
    private String port;

    @Test
    void testBasicAuthContext() {
        ClientContext clientContext = new BasicAuthClientContext("user", "password");
        assertThat(clientContext.getTokenType(), is("Basic"));
        assertThat(clientContext.getAccessToken(), is("dXNlcjpwYXNzd29yZA=="));
    }

    @Test
    void testOauth2Context() {
        ClientContext clientContext = new OAuth2ClientContext("testClient", "testClientSecret", "http://localhost:" + port + "/token");
        assertThat(clientContext.getTokenType(), is("Bearer"));
        assertThat(clientContext.getAccessToken(), is("test_token"));
    }

    @Test
    void testAuthRestTemplate() {
        //token acquire failed
        try {
            RestClient client = restClient(Map.of("http://localhost:" + port + "/resource", new OAuth2ClientContext("testClient", "testClientSecret", "http://localhost:" + port + "/hello")));
            client.get().uri("http://localhost:" + port + "/resource").retrieve().toEntity(String.class);
            assert false;
        } catch (Exception e) {
            assertThat(e instanceof IllegalStateException, is(true));
        }

        //oauth success
        RestClient client = restClient(Map.of("http://localhost:" + port + "/resource", new OAuth2ClientContext("testClient", "testClientSecret", "http://localhost:" + port + "/token")));
        ResponseEntity<String> token = client.get().uri("http://localhost:" + port + "/resource").retrieve().toEntity(String.class);
        assertThat(token.getBody(), is("Bearer test_token"));

        //basic auth success
        client = restClient(Map.of("http://localhost:" + port + "/resource", new BasicAuthClientContext("user", "password")));
        token = client.get().uri("http://localhost:" + port + "/resource").retrieve().toEntity(String.class);
        assertThat(token.getBody(), is("Basic dXNlcjpwYXNzd29yZA=="));
    }

    @Test
    void preservesExplicitAuthorizationHeader() {
        String url = "http://localhost:" + port + "/resource";
        RestClient client = restClient(Map.of(url, new BasicAuthClientContext("user", "password")));

        String authorization = client.get()
                .uri(url)
                .headers(headers -> headers.setBearerAuth("explicit-token"))
                .retrieve()
                .body(String.class);

        assertThat(authorization, is("Bearer explicit-token"));
    }

    private RestClient restClient(Map<String, ClientContext> contextStorage) {
        return RestClient.builder()
                .requestInterceptor(new AuthClientHttpRequestInterceptor(contextStorage))
                .build();
    }
}
