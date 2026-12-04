package com.duenasworld.leafuno.domain.errorHandling;

/**
 * Carries a machine-readable user message type and code, with optional context for the presentation layer.
 * The localized text is resolved by the UI, not stored in this object.
 *
 * @author Patricia Lüthi
 */
public class UserMessage {

    /** Broad severity used by the presentation layer to choose how a message is shown. */
    public enum Type {
        INFO, WARNING, ERROR, SEVERE, FATAL
    }

    private final Type type;
    private final UserCode userCode;
    private final String additionalInformation;

    /** Creates a message with additional context such as the ID of an invalid catalogue entry. */
    public UserMessage(Type type, UserCode userCode, String additionalInformation) {
        this.type = type;
        this.userCode = userCode;
        this.additionalInformation = additionalInformation;
    }

    /** Creates a message without additional context. */
    public UserMessage(Type type, UserCode userCode) {
        this(type, userCode, null);
    }

    /** Returns the message severity. */
    public Type getType() {
        return type;
    }

    /** Returns the machine-readable message code. */
    public UserCode getErrorCode() {
        return userCode;
    }

    /** Returns optional context, or {@code null} when no context was supplied. */
    public String getAdditionalInformation() {
        return additionalInformation;
    }
}
