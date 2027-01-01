package com.madbyf.auth.user.saga.domain.exception;

/** Thrown when a step is reported against an already ended registration process. */
public class UserRegistrationClosedException extends RuntimeException {

    private final String code = "USER_REGISTRATION_CLOSED";

    public UserRegistrationClosedException(String message) {
        super(message);
    }

    public String code() {
        return code;
    }
}
