package com.campusdesk.core;

/** Business-rule violation. A failed operation never changes ticket state. */
public class DeskException extends RuntimeException {
    private final ErrorCode code;

    public DeskException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public ErrorCode getCode() { return code; }
}
