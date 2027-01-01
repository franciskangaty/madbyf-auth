package com.madbyf.auth.shared.audit;

/** Fixed actor types for technical audit metadata. */
public enum ActorType {
    USER,
    CLIENT,
    ANONYMOUS,
    SAGA,
    SCHEDULER,
    SYSTEM
}
