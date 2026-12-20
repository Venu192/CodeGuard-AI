package com.codereview.agent.entity;

public enum IssueCategory {
    LOGIC_BUG,
    SECURITY,
    SQL_INJECTION,
    AUTHENTICATION,
    AUTHORIZATION,
    NULL_POINTER,
    PERFORMANCE,
    DATABASE_QUERY,
    DUPLICATE_CODE,
    BEST_PRACTICE,
    EXCEPTION_HANDLING,
    MAINTAINABILITY;

    public static IssueCategory fromString(String value) {
        if (value == null) return BEST_PRACTICE;
        String normalized = value.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        try {
            return IssueCategory.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            if (normalized.contains("SQL")) return SQL_INJECTION;
            if (normalized.contains("AUTHZ") || normalized.contains("AUTHORIZ")) return AUTHORIZATION;
            if (normalized.contains("AUTH")) return AUTHENTICATION;
            if (normalized.contains("SEC")) return SECURITY;
            if (normalized.contains("NULL") || normalized.contains("NPE")) return NULL_POINTER;
            if (normalized.contains("PERF")) return PERFORMANCE;
            if (normalized.contains("DB") || normalized.contains("QUERY")) return DATABASE_QUERY;
            if (normalized.contains("DUP")) return DUPLICATE_CODE;
            if (normalized.contains("EXCEP") || normalized.contains("ERROR")) return EXCEPTION_HANDLING;
            if (normalized.contains("BUG") || normalized.contains("LOGIC")) return LOGIC_BUG;
            if (normalized.contains("MAINT")) return MAINTAINABILITY;
            return BEST_PRACTICE;
        }
    }
}
