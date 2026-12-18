package com.devconnect.DevConnect.exception;

public class BusinessRuleViolationException extends RuntimeException {

    /**
     * A short, machine-readable code for the specific rule violation.
     * The frontend can use this code to display a localized error message
     * without parsing the human-readable message.
     *
     * Examples: "OWNER_CANNOT_APPLY", "PROJECT_NOT_OPEN", "TEAM_SIZE_EXCEEDED"
     */
    private final String violationCode;

    public BusinessRuleViolationException(String violationCode, String message) {
        super(message);
        this.violationCode = violationCode;
    }

    public String getViolationCode() {
        return violationCode;
    }
}
