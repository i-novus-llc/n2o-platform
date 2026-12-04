package net.n2oapp.platform.jaxrs;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.jakarta.rs.json.JacksonJsonProvider;
import jakarta.ws.rs.core.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class JaxRsJsonCompatibilityTest {

    private static final Payload PAYLOAD = new Payload(LocalDate.of(2026, 1, 2), null);

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withUserConfiguration(JsonTestConfiguration.class)
            .withPropertyValues("cxf.jaxrs.component-scan=false");

    @Test
    void mvcUsesTheCxfJsonContractByDefault() {
        contextRunner.run(context -> {
            JacksonJsonProvider provider = context.getBean(JacksonJsonProvider.class);
            String cxfJson = provider.locateMapper(Payload.class, MediaType.APPLICATION_JSON_TYPE)
                    .writeValueAsString(PAYLOAD);

            MockMvcBuilders.webAppContextSetup(context).build()
                    .perform(get("/payload"))
                    .andExpect(status().isOk())
                    .andExpect(content().json(cxfJson, JsonCompareMode.STRICT))
                    .andExpect(content().json("""
                            {"created_at":"2026-01-02"}
                            """, JsonCompareMode.STRICT));
        });
    }

    @Test
    void applicationCanSelectJackson3ForMvc() {
        contextRunner.withPropertyValues("spring.http.converters.preferred-json-mapper=jackson")
                .run(context -> MockMvcBuilders.webAppContextSetup(context).build()
                        .perform(get("/payload"))
                        .andExpect(status().isOk())
                        .andExpect(content().json("""
                                {"createdAt":"2026-01-02","description":null}
                                """, JsonCompareMode.STRICT)));
    }

    @TestConfiguration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @RestController
    static class JsonTestConfiguration {

        @Bean
        MapperConfigurer snakeCaseMapperConfigurer() {
            return mapper -> mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
        }

        @GetMapping("/payload")
        Payload payload() {
            return PAYLOAD;
        }
    }

    record Payload(LocalDate createdAt, String description) {
    }
}
