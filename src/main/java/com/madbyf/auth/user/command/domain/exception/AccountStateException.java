package com.madbyf.auth.user.command.domain.exception;

/** Thrown when an account state transition is invalid. */
public class AccountStateException extends RuntimeException {

    private final String code = "ACCOUNT_INVALID_STATE";

    public AccountStateException(String message) {
        super(message);
    }

    public String code() {
        return code;
    }
}
