/**
 * User module (cqs).
 */
@ApplicationModule(
    displayName = "User",
    allowedDependencies = {
        "shared",
        "axon",
        "common::command",
        "common::event"
    }
)
package com.madbyf.auth.user;

import org.springframework.modulith.ApplicationModule;
