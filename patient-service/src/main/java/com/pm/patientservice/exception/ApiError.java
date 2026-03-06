package com.pm.patientservice.exception;

public class ApiError {
    private String message;
    private Long status;
    private String timestamp;
    private String uri;

    public ApiError() {
    }

    public ApiError(String message, Long status, String timestamp, String uri) {
        this.message = message;
        this.status = status;
        this.timestamp = timestamp;
        this.uri = uri;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getStatus() {
        return status;
    }

    public void setStatus(Long status) {
        this.status = status;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }
}
