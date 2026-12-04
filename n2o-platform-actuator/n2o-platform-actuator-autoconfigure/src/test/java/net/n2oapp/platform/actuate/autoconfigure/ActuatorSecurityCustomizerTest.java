package net.n2oapp.platform.actuate.autoconfigure;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;

import static org.assertj.core.api.Assertions.assertThat;

class ActuatorSecurityCustomizerTest {

    @Test
    void skipsCustomizerWithoutBootSecurityModule() {
        new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(ActuatorAutoConfiguration.class))
                .withClassLoader(new FilteredClassLoader("org.springframework.boot.security"))
                .run(context -> assertThat(context).hasNotFailed().doesNotHaveBean(WebSecurityCustomizer.class));
    }
}
