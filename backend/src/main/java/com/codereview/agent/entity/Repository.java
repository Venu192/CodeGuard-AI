package com.codereview.agent.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "repositories",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_repositories_user_github_repo", columnNames = {"user_id", "github_repo_id"})
    },
    indexes = {
        @Index(name = "idx_repositories_user_id", columnList = "user_id"),
        @Index(name = "idx_repositories_full_name", columnList = "full_name")
    }
)
public class Repository extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "github_account_id")
    private GithubAccount githubAccount;

    @Column(name = "github_repo_id", nullable = false)
    private Long githubRepoId;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "full_name", nullable = false, length = 300)
    private String fullName;

    @Column(name = "owner_login", nullable = false, length = 120)
    private String ownerLogin;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "html_url", nullable = false, length = 500)
    private String htmlUrl;

    @Column(name = "default_branch", nullable = false, length = 120)
    private String defaultBranch = "main";

    @Column(name = "primary_language", length = 80)
    private String primaryLanguage;

    @Column(name = "is_private", nullable = false)
    private boolean isPrivate = false;

    @Column(name = "webhook_enabled", nullable = false)
    private boolean webhookEnabled = false;

    @Column(name = "stars_count", nullable = false)
    private int starsCount = 0;

    @Column(name = "open_issues_count", nullable = false)
    private int openIssuesCount = 0;

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    public Repository() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public GithubAccount getGithubAccount() { return githubAccount; }
    public void setGithubAccount(GithubAccount githubAccount) { this.githubAccount = githubAccount; }

    public Long getGithubRepoId() { return githubRepoId; }
    public void setGithubRepoId(Long githubRepoId) { this.githubRepoId = githubRepoId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getOwnerLogin() { return ownerLogin; }
    public void setOwnerLogin(String ownerLogin) { this.ownerLogin = ownerLogin; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getHtmlUrl() { return htmlUrl; }
    public void setHtmlUrl(String htmlUrl) { this.htmlUrl = htmlUrl; }

    public String getDefaultBranch() { return defaultBranch; }
    public void setDefaultBranch(String defaultBranch) { this.defaultBranch = defaultBranch; }

    public String getPrimaryLanguage() { return primaryLanguage; }
    public void setPrimaryLanguage(String primaryLanguage) { this.primaryLanguage = primaryLanguage; }

    public boolean isPrivate() { return isPrivate; }
    public void setPrivate(boolean isPrivate) { this.isPrivate = isPrivate; }

    public boolean isWebhookEnabled() { return webhookEnabled; }
    public void setWebhookEnabled(boolean webhookEnabled) { this.webhookEnabled = webhookEnabled; }

    public int getStarsCount() { return starsCount; }
    public void setStarsCount(int starsCount) { this.starsCount = starsCount; }

    public int getOpenIssuesCount() { return openIssuesCount; }
    public void setOpenIssuesCount(int openIssuesCount) { this.openIssuesCount = openIssuesCount; }

    public Instant getLastSyncedAt() { return lastSyncedAt; }
    public void setLastSyncedAt(Instant lastSyncedAt) { this.lastSyncedAt = lastSyncedAt; }
}
