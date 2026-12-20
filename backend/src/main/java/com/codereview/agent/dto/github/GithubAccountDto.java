package com.codereview.agent.dto.github;

import java.time.Instant;

public class GithubAccountDto {
    private Long id;
    private Long githubUserId;
    private String githubUsername;
    private String displayName;
    private String avatarUrl;
    private String tokenLastFour;
    private boolean webhookSecretConfigured;
    private Instant connectedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getGithubUserId() { return githubUserId; }
    public void setGithubUserId(Long githubUserId) { this.githubUserId = githubUserId; }

    public String getGithubUsername() { return githubUsername; }
    public void setGithubUsername(String githubUsername) { this.githubUsername = githubUsername; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getTokenLastFour() { return tokenLastFour; }
    public void setTokenLastFour(String tokenLastFour) { this.tokenLastFour = tokenLastFour; }

    public boolean isWebhookSecretConfigured() { return webhookSecretConfigured; }
    public void setWebhookSecretConfigured(boolean webhookSecretConfigured) { this.webhookSecretConfigured = webhookSecretConfigured; }

    public Instant getConnectedAt() { return connectedAt; }
    public void setConnectedAt(Instant connectedAt) { this.connectedAt = connectedAt; }
}
