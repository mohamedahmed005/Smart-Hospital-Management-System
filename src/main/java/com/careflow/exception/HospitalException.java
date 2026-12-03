package com.careflow.exception;

import java.time.LocalDateTime;

public class HospitalException extends RuntimeException {
    private final String errorCode;
    private final LocalDateTime timestamp;

    public HospitalException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }

    public HospitalException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }

    public String getErrorCode() {
        return errorCode;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
