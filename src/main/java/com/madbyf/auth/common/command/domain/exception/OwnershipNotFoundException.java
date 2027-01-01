package com.madbyf.auth.common.command.domain.exception;

/** Thrown when a shared aggregate has no ownership link for the requested parent. */
public class OwnershipNotFoundException extends RuntimeException {

    private final String code = "OWNERSHIP_NOT_FOUND";

    public OwnershipNotFoundException(String aggregate, String id, String owner) {
        super(aggregate + " " + id + " is not owned by " + owner);
    }

    public String code() {
        return code;
    }
}
