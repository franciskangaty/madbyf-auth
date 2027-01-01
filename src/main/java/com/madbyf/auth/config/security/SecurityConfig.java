package com.madbyf.auth.config.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.ott.OneTimeTokenGenerationSuccessHandler;
import org.springframework.web.util.UriComponentsBuilder;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableConfigurationProperties(WebAuthnProperties.class)
public class SecurityConfig {

    private static final String DEFAULT_OTT_SUBMIT_PAGE = "/login/ott";

    private static final String[] PUBLIC_URL = {
            "/login",
            DEFAULT_OTT_SUBMIT_PAGE,
            "/ott/generate",
            "/register",
            "/user/register",
            "/api/v1/users/register",
            "/swagger-ui.html",
            "/v3/api-docs",
            "/error",
            "/",
            "/css/**",
            "/js/**",
            "/images/**"
    };

    @Bean
    @Order(2)
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http, WebAuthnProperties webAuthnProperties)
            throws Exception {
        return http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .authorizeHttpRequests(auth ->
                        auth
                                .requestMatchers(PUBLIC_URL).permitAll()
                                .requestMatchers("/**").hasRole("SUPERUSER")
                                .anyRequest().authenticated()
                )
                .formLogin(withDefaults())
                .oneTimeTokenLogin(withDefaults())
                .webAuthn(webAuthn ->
                        webAuthn
                                .disableDefaultRegistrationPage(
                                        webAuthnProperties.disableDefaultRegistrationPage())
                                .allowedOrigins(webAuthnProperties.allowedOrigins())
                                .rpName(webAuthnProperties.rpName())
                                .rpId(webAuthnProperties.rpId())
                )
                .build();
    }

    @Bean
    OneTimeTokenGenerationSuccessHandler oneTimeTokenGenerationSuccessHandler() {
        var redirectStrategy = new DefaultRedirectStrategy();
        return (request, response, oneTimeToken) -> {
            String submitUrl = UriComponentsBuilder.fromPath(DEFAULT_OTT_SUBMIT_PAGE)
                    .queryParam("token", oneTimeToken.getTokenValue())
                    .build()
                    .encode()
                    .toUriString();
            redirectStrategy.sendRedirect(request, response, submitUrl);
        };
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
