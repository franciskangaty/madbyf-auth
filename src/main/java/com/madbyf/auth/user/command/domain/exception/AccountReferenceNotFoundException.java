package com.madbyf.auth.user.command.domain.exception;

/** Thrown when an account default references a child not owned by the account. */
public class AccountReferenceNotFoundException extends RuntimeException {

    private final String code = "ACCOUNT_REFERENCE_NOT_FOUND";

    public AccountReferenceNotFoundException(String message) {
        super(message);
    }

    public String code() {
        return code;
    }
}
