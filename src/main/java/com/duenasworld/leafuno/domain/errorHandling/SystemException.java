package com.duenasworld.leafuno.domain.errorHandling;

/** Signals an unrecoverable application error using a language-neutral user error code. */
public class SystemException extends RuntimeException {

    private final UserCode userCode;

    public SystemException(UserCode userCode) {
        super(userCode.name());
        this.userCode = userCode;
    }

    public UserCode getErrorCode() {
        return userCode;
    }
}
