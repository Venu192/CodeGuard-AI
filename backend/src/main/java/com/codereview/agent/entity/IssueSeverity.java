package com.codereview.agent.entity;

public enum IssueSeverity {
    CRITICAL,
    HIGH,
    MEDIUM,
    LOW;

    public static IssueSeverity fromString(String value) {
        if (value == null) return LOW;
        try {
            return IssueSeverity.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return LOW;
        }
    }
}
