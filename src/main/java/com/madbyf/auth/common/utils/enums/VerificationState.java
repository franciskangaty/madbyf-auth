package com.madbyf.auth.common.utils.enums;

/** State of one owner link on a shared aggregate. */
public enum VerificationState {
    PENDING_VERIFICATION,
    VERIFIED,
    RELEASED,
    REJECTED,
    RETIRED
}
