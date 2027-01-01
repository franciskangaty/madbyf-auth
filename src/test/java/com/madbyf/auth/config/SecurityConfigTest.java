package com.madbyf.auth.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.madbyf.auth.config.security.SecurityConfig;
import com.madbyf.auth.config.security.WebAuthnProperties;
import com.madbyf.auth.config.server.AuthorizationConfig;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.InMemoryOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.InMemoryOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.util.UriComponentsBuilder;

@WebMvcTest
@Import({SecurityConfig.class, AuthorizationConfig.class, SecurityConfigTest.TestBeans.class})
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "madbyf.security.webauthn.rp-id=localhost",
        "madbyf.security.webauthn.rp-name=Madbyf Auth",
        "madbyf.security.webauthn.allowed-origins[0]=http://localhost:8080",
        "madbyf.security.webauthn.disable-default-registration-page=false"
})
class SecurityConfigTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    WebAuthnProperties webAuthnProperties;

    @TestConfiguration(proxyBeanMethods = false)
    static class TestBeans {

        @Bean
        UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
            UserDetails user = User.withUsername("user")
                    .password(passwordEncoder.encode("password"))
                    .roles("SUPERUSER")
                    .build();
            return new InMemoryUserDetailsManager(user);
        }

        @Bean
        AuthorizationServerSettings authorizationServerSettings() {
            return AuthorizationServerSettings.builder().issuer("http://localhost").build();
        }

        @Bean
        RegisteredClientRepository registeredClientRepository() {
            RegisteredClient client = RegisteredClient.withId(UUID.randomUUID().toString())
                    .clientId("test-client")
                    .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .redirectUri("http://localhost")
                    .scope(OidcScopes.OPENID)
                    .build();
            return new InMemoryRegisteredClientRepository(client);
        }

        @Bean
        OAuth2AuthorizationService authorizationService() {
            return new InMemoryOAuth2AuthorizationService();
        }

        @Bean
        OAuth2AuthorizationConsentService authorizationConsentService() {
            return new InMemoryOAuth2AuthorizationConsentService();
        }
    }

    @Test
    void defaultLoginPageRendersFormLoginOneTimeTokenAndPasskeyOptions() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Please sign in")))
                .andExpect(content().string(containsString("Request a One-Time Token")))
                .andExpect(content().string(containsString("Login with Passkeys")));
    }

    @Test
    void defaultOttSubmitPageIsAvailable() throws Exception {
        mockMvc.perform(get("/login/ott"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Please input the token")));
    }

    @Test
    void webauthnPropertiesAreBoundFromApplicationConfiguration() {
        assertThat(webAuthnProperties.rpId()).isEqualTo("localhost");
        assertThat(webAuthnProperties.rpName()).isEqualTo("Madbyf Auth");
        assertThat(webAuthnProperties.allowedOrigins()).containsExactly("http://localhost:8080");
        assertThat(webAuthnProperties.disableDefaultRegistrationPage()).isFalse();
    }

    @Test
    void formLoginAuthenticatesDefaultLoginPage() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "user")
                        .param("password", "password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void ottFlowUsesDefaultGenerationAndSubmitPages() throws Exception {
        var generateResult = mockMvc.perform(post("/ott/generate")
                        .with(csrf())
                        .param("username", "user"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/login/ott?token=*"))
                .andReturn();

        String location = generateResult.getResponse().getRedirectedUrl();
        String token = UriComponentsBuilder.fromUriString(location)
                .build()
                .getQueryParams()
                .getFirst("token");
        assertThat(token).isNotBlank();

        mockMvc.perform(get("/login/ott").param("token", token))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"" + token + "\"")));

        mockMvc.perform(post("/login/ott")
                        .with(csrf())
                        .param("token", token))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void unauthorizedRequestRedirectsToLoginWithoutBasicChallenge() throws Exception {
        mockMvc.perform(get("/protected"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", endsWith("/login")))
                .andExpect(header().doesNotExist("WWW-Authenticate"));
    }

    @Test
    void authorizationServerMetadataIsServed() throws Exception {
        mockMvc.perform(get("/.well-known/openid-configuration").accept("application/json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.issuer").value("http://localhost"));
    }

    @Test
    void authorizationServerJwksIsServed() throws Exception {
        mockMvc.perform(get("/oauth2/jwks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys").isArray());
    }
}
