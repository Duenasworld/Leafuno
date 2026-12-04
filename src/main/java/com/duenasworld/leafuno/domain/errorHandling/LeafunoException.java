package com.duenasworld.leafuno.domain.errorHandling;

public class LeafunoException extends RuntimeException {

    private final UserCode userCode;

    public LeafunoException(UserCode userCode) {
        super(userCode.name());
        this.userCode = userCode;
    }

    public UserCode getErrorCode() {
        return userCode;
    }
}