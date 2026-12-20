package com.codereview.agent.dto.github;

import jakarta.validation.constraints.NotBlank;

public class ConnectGithubRequest {
    @NotBlank(message = "GitHub personal access token is required")
    private String accessToken;

    private String webhookSecret;

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

    public String getWebhookSecret() { return webhookSecret; }
    public void setWebhookSecret(String webhookSecret) { this.webhookSecret = webhookSecret; }
}
