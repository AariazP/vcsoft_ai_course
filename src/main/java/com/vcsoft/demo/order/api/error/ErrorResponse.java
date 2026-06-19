package com.vcsoft.demo.order.api.error;

import java.time.Instant;

public class ErrorResponse {
    private String errorCode;
    private String message;
    private Instant timestamp;
    private String path;

    public ErrorResponse() {}

    public ErrorResponse(String errorCode, String message, String path) {
        this.errorCode = errorCode;
        this.message = message;
        this.timestamp = Instant.now();
        this.path = path;
    }

    public String getErrorCode() { return errorCode; }
    public String getMessage() { return message; }
    public Instant getTimestamp() { return timestamp; }
    public String getPath() { return path; }

    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    public void setMessage(String message) { this.message = message; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public void setPath(String path) { this.path = path; }
}
