package com.madbyf.auth.common.command.domain.exception;

/** Thrown when an unverified geographical unit is used. */
public class GeographicalUnitNotVerifiedException extends RuntimeException {

    private final String code = "GEOGRAPHICAL_UNIT_NOT_VERIFIED";

    public GeographicalUnitNotVerifiedException(Object unitId) {
        super("Geographical unit " + unitId + " is not verified");
    }

    public String code() {
        return code;
    }
}
