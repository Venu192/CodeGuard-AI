package com.codereview.agent.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "github_accounts",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_github_accounts_user", columnNames = {"user_id"})
    },
    indexes = {
        @Index(name = "idx_github_accounts_user_id", columnList = "user_id")
    }
)
public class GithubAccount extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "github_user_id")
    private Long githubUserId;

    @Column(name = "github_username", nullable = false, length = 120)
    private String githubUsername;

    @Column(name = "display_name", length = 180)
    private String displayName;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "encrypted_token", nullable = false, columnDefinition = "TEXT")
    private String encryptedToken;

    @Column(name = "token_iv", nullable = false, length = 64)
    private String tokenIv;

    @Column(name = "token_last_four", length = 8)
    private String tokenLastFour;

    @Column(name = "webhook_secret_enc", columnDefinition = "TEXT")
    private String webhookSecretEnc;

    @Column(name = "connected_at", nullable = false)
    private Instant connectedAt = Instant.now();

    public GithubAccount() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Long getGithubUserId() { return githubUserId; }
    public void setGithubUserId(Long githubUserId) { this.githubUserId = githubUserId; }

    public String getGithubUsername() { return githubUsername; }
    public void setGithubUsername(String githubUsername) { this.githubUsername = githubUsername; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getEncryptedToken() { return encryptedToken; }
    public void setEncryptedToken(String encryptedToken) { this.encryptedToken = encryptedToken; }

    public String getTokenIv() { return tokenIv; }
    public void setTokenIv(String tokenIv) { this.tokenIv = tokenIv; }

    public String getTokenLastFour() { return tokenLastFour; }
    public void setTokenLastFour(String tokenLastFour) { this.tokenLastFour = tokenLastFour; }

    public String getWebhookSecretEnc() { return webhookSecretEnc; }
    public void setWebhookSecretEnc(String webhookSecretEnc) { this.webhookSecretEnc = webhookSecretEnc; }

    public Instant getConnectedAt() { return connectedAt; }
    public void setConnectedAt(Instant connectedAt) { this.connectedAt = connectedAt; }
}
