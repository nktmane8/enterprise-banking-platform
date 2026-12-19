package com.enterprisebanking.security;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityConfigurationNonWebContextTest {

    @Test
    void doesNotRequireServletSecurityInfrastructureInNonWebContext() {
        new ApplicationContextRunner()
                .withUserConfiguration(SecurityConfiguration.class)
                .withBean(SecurityHeadersInterceptor.class, SecurityHeadersInterceptor::new)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(SecurityFilterChain.class);
                    assertThat(context).doesNotHaveBean(JwtDecoder.class);
                });
    }
}
