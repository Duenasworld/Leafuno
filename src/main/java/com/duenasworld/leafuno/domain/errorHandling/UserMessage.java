package com.duenasworld.leafuno.domain.errorHandling;

public class UserMessage {

    public enum Type {
        INFO, WARNING, ERROR, SEVERE, FATAL
    }

    private final Type type;
    private final UserCode userCode;
    private final String additionalInformation;

    // Konstruktor und Getter

    public UserMessage(Type type, UserCode userCode, String additionalInformation) {
        this.type = type;
        this.userCode = userCode;
        this.additionalInformation = additionalInformation;
    }

    public UserMessage(Type type, UserCode userCode) {
        this(type, userCode, null);
    }

    public Type getType() {
        return type;
    }

    public UserCode getErrorCode() {
        return userCode;
    }

    public String getAdditionalInformation() {
        return additionalInformation;
    }
}