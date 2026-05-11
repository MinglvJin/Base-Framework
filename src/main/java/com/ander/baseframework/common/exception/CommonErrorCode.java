package com.ander.baseframework.common.exception;

public enum CommonErrorCode implements ErrorCode {
    SUCCESS(200, "Success", "Success"),
    UNKNOWN_ERROR(9999, "Unknown error", "An unexpected error occurred"),
    VALIDATION_FAILED(4000, "Validation failed", "Request validation failed"),
    UNAUTHORIZED(4001, "Unauthorized", "Authentication required"),
    FORBIDDEN(4003, "Forbidden", "Insufficient permissions"),
    NOT_FOUND(4004, "Not found", "Resource not found"),
    METHOD_NOT_ALLOWED(4005, "Method not allowed", "HTTP method not supported"),
    INTERNAL_ERROR(5000, "Internal error", "Internal server error");

    private final int code;
    private final String message;
    private final String detail;

    CommonErrorCode(int code, String message, String detail) {
        this.code = code;
        this.message = message;
        this.detail = detail;
    }

    @Override public int getCode() { return code; }
    @Override public String getMessage() { return message; }
    @Override public String getDetail() { return detail; }
}
