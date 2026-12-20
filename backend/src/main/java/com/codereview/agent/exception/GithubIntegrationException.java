package com.codereview.agent.exception;

public class GithubIntegrationException extends RuntimeException {
    private final int statusCode;

    public GithubIntegrationException(String message) {
        super(message);
        this.statusCode = 502;
    }

    public GithubIntegrationException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public GithubIntegrationException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 502;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
