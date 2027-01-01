package com.madbyf.auth.user.command.domain.exception;

/** Thrown when a profile state transition is invalid. */
public class ProfileStateException extends RuntimeException {

    private final String code = "PROFILE_INVALID_STATE";

    public ProfileStateException(String message) {
        super(message);
    }

    public String code() {
        return code;
    }
}
