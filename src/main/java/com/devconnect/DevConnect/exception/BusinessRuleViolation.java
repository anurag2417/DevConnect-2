package com.devconnect.DevConnect.exception;

public class BusinessRuleViolation extends RuntimeException{
    private final String violationCode;

    public String getViolationCode() {
        return violationCode;
    }

    public BusinessRuleViolation(String violationCode) {
        this.violationCode = violationCode;
    }

    public BusinessRuleViolation(String violationCode, String message) {
        super(message);
        this.violationCode = violationCode;
    }

    public BusinessRuleViolation(String violationCode, String message, Throwable cause) {
        super(message, cause);
        this.violationCode = violationCode;
    }

    public BusinessRuleViolation(String violationCode, Throwable cause) {
        super(cause);
        this.violationCode = violationCode;
    }

    public BusinessRuleViolation(String violationCode, String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
        this.violationCode = violationCode;
    }
}
