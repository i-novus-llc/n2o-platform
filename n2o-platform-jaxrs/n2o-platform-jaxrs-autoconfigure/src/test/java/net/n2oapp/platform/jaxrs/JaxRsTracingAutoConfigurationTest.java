package net.n2oapp.platform.jaxrs;

import brave.Tracing;
import org.apache.cxf.tracing.brave.jaxrs.BraveClientProvider;
import org.apache.cxf.tracing.brave.jaxrs.BraveFeature;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.micrometer.tracing.brave.autoconfigure.BraveAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class JaxRsTracingAutoConfigurationTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withUserConfiguration(TracingTestConfiguration.class)
            .withPropertyValues("cxf.jaxrs.component-scan=false");

    @Test
    void enablesCxfTracingWhenExportIsEnabledAndBraveIsAvailable() {
        contextRunner.withPropertyValues("management.tracing.export.enabled=true")
                .run(context -> assertThat(context)
                        .hasSingleBean(Tracing.class)
                        .hasSingleBean(BraveClientProvider.class)
                        .hasSingleBean(BraveFeature.class));
    }

    @Test
    void disablesCxfTracingWhenExportIsDisabled() {
        contextRunner.withPropertyValues("management.tracing.export.enabled=false")
                .run(context -> assertThat(context)
                        .hasSingleBean(Tracing.class)
                        .doesNotHaveBean(BraveClientProvider.class)
                        .doesNotHaveBean(BraveFeature.class));
    }

    @Test
    void keepsStandaloneCxfTracingDisabledByDefault() {
        contextRunner.run(context -> assertThat(context)
                .hasSingleBean(Tracing.class)
                .doesNotHaveBean(BraveClientProvider.class)
                .doesNotHaveBean(BraveFeature.class));
    }

    @Test
    void startsWithoutBraveTracingWhenExportIsEnabled() {
        contextRunner.withPropertyValues("management.tracing.export.enabled=true",
                        "spring.autoconfigure.exclude=" + BraveAutoConfiguration.class.getName())
                .run(context -> assertThat(context)
                        .doesNotHaveBean(Tracing.class)
                        .doesNotHaveBean(BraveClientProvider.class)
                        .doesNotHaveBean(BraveFeature.class));
    }

    @TestConfiguration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class TracingTestConfiguration {
    }
}
