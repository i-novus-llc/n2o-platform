package net.n2oapp.platform.loader.client;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.URI;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;

class RestClientLoaderTest {

    @Test
    void sendsEmptyPostWhenDataIsNull() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestClientLoader<String> loader = new RestClientLoader<>(builder.build()) {
            @Override
            protected String getData(Resource file) {
                return null;
            }
        };

        server.expect(requestTo("http://localhost/loaders/foo/bar"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(""))
                .andRespond(withNoContent());

        loader.load(URI.create("http://localhost"), "foo", "bar", new ByteArrayResource(new byte[0]));

        server.verify();
    }
}
