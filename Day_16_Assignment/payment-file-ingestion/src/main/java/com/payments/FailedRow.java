package com.payments;

/**
 * Stores details of a row that failed validation or reconciliation so Streams can summarize errors.
 */
public class FailedRow {
    private final int lineNumber;
    private final String errorType;
    private final String rawLine;
    private final String reason;

    public FailedRow(int lineNumber, String errorType, String rawLine, String reason) {
        this.lineNumber = lineNumber;
        this.errorType = errorType;
        this.rawLine = rawLine;
        this.reason = reason;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getErrorType() {
        return errorType;
    }

    public String getRawLine() {
        return rawLine;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String toString() {
        return String.format("Line %03d | %-24s | %s | Raw: %s", lineNumber, errorType, reason, rawLine);
    }
}
