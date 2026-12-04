package net.n2oapp.platform.jaxrs.autoconfigure;

import brave.Tracing;
import org.apache.cxf.jaxrs.client.Client;
import org.apache.cxf.spring.boot.autoconfigure.CxfAutoConfiguration;
import org.apache.cxf.tracing.brave.jaxrs.BraveClientProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@AutoConfiguration(before = CxfAutoConfiguration.class,
        afterName = "org.springframework.boot.micrometer.tracing.brave.autoconfigure.BraveAutoConfiguration")
@ConditionalOnClass(Client.class)
public class JaxRsClientAutoConfiguration {
    @Bean
    RestClientExceptionMapper restClientExceptionMapper() {
        return new RestClientExceptionMapper();
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass({Tracing.class, BraveClientProvider.class})
    @ConditionalOnBean(Tracing.class)
    @ConditionalOnBooleanProperty("management.tracing.export.enabled")
    static class BraveClientConfiguration {
        @Bean
        BraveClientProvider braveClientProvider(Tracing brave) {
            return new BraveClientProvider(brave);
        }
    }

    @Configuration
    @ConditionalOnProperty(prefix = "cxf.jaxrs.client", name = "classes-scan", havingValue = "true")
    @Import(JaxRsProxyClientRegistrar.class)
    static class JaxRsProxyClientScanAutoConfiguration {}
}
