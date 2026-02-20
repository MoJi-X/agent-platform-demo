package com.agentplatform.common.exception;

public enum ErrorCode {
    // Authentication errors (1000-1099)
    UNAUTHORIZED(1000, "Authentication required"),
    INVALID_TOKEN(1001, "Invalid or expired token"),
    INSUFFICIENT_PERMISSIONS(1002, "Insufficient permissions"),

    // Agent errors (2000-2099)
    AGENT_NOT_FOUND(2000, "Agent not found"),
    AGENT_ALREADY_EXISTS(2001, "Agent already exists"),
    INVALID_AGENT_STATUS(2002, "Invalid agent status"),

    // General errors (9000-9999)
    INTERNAL_ERROR(9000, "Internal server error"),
    VALIDATION_ERROR(9001, "Validation error"),
    RESOURCE_NOT_FOUND(9002, "Resource not found"),
    DUPLICATE_RESOURCE(9003, "Resource already exists");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}