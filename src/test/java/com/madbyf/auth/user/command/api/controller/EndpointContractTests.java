package com.madbyf.auth.user.command.api.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.madbyf.auth.common.command.api.controller.AddressController;
import com.madbyf.auth.common.command.api.controller.ContactController;
import com.madbyf.auth.common.command.api.controller.GeographicalUnitController;
import com.madbyf.auth.common.command.api.controller.UsernameController;
import com.madbyf.auth.shared.security.Policy;
import com.madbyf.auth.user.saga.api.controller.UserRegistrationController;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RequestMapping;

class EndpointContractTests {

    @Test
    void commonAggregateEndpointsAreIndependentAndSingularAtApiRoot() {
        assertThat(UsernameController.class.getAnnotation(RequestMapping.class).value())
                .containsExactly("/api/{version}/username");
        assertThat(ContactController.class.getAnnotation(RequestMapping.class).value())
                .containsExactly("/api/{version}/contact");
        assertThat(AddressController.class.getAnnotation(RequestMapping.class).value())
                .containsExactly("/api/{version}/address");
        assertThat(GeographicalUnitController.class.getAnnotation(RequestMapping.class).value())
                .containsExactly("/api/{version}/geographical-unit");
    }

    @Test
    void userEndpointsAreSingularUnderUserPath() {
        assertThat(AccountController.class.getAnnotation(RequestMapping.class).value())
                .containsExactly("/api/{version}/user/account");
        assertThat(ProfileController.class.getAnnotation(RequestMapping.class).value())
                .containsExactly("/api/{version}/user/profile");
        assertThat(UserRegistrationController.class.getAnnotation(RequestMapping.class).value())
                .containsExactly("/api/{version}/user/registration");
    }

    @Test
    void endpointsCarryPolicyAnnotations() throws Exception {
        assertThat(UsernameController.class.getMethod("find", String.class).getAnnotation(Policy.class)).isNotNull();
        assertThat(AccountController.class.getMethod("register", java.util.UUID.class).getAnnotation(Policy.class))
                .isNotNull();
        assertThat(ProfileController.class.getMethod("find", java.util.UUID.class).getAnnotation(Policy.class))
                .isNotNull();
    }
}
