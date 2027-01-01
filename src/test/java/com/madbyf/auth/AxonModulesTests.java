package com.madbyf.auth;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class AxonModulesTests {

    @Test
    void modulesVerify() {
        ApplicationModules.of(AuthApplication.class).verify();
    }
}
