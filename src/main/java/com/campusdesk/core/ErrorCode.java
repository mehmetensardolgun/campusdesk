package com.campusdesk.core;

public enum ErrorCode {
    VALIDATION_ERROR(400), FORBIDDEN(403), NOT_FOUND(404), INVALID_TRANSITION(409),
    WORKLOAD_LIMIT(409), REOPEN_NOT_ALLOWED(409), CONFLICT(409);

    private final int httpStatus;

    ErrorCode(int httpStatus) { this.httpStatus = httpStatus; }

    public int httpStatus() { return httpStatus; }
}
