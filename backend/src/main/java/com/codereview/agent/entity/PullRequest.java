package com.codereview.agent.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "pull_requests",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_pull_requests_repo_number", columnNames = {"repository_id", "pr_number"})
    },
    indexes = {
        @Index(name = "idx_pull_requests_repo_id", columnList = "repository_id"),
        @Index(name = "idx_pull_requests_state", columnList = "state")
    }
)
public class PullRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "repository_id", nullable = false)
    private Repository repository;

    @Column(name = "pr_number", nullable = false)
    private Integer prNumber;

    @Column(name = "github_pr_id")
    private Long githubPrId;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "body", columnDefinition = "TEXT")
    private String body;

    @Column(name = "state", nullable = false, length = 30)
    private String state = "open";

    @Column(name = "author_login", length = 120)
    private String authorLogin;

    @Column(name = "author_avatar", length = 500)
    private String authorAvatar;

    @Column(name = "head_branch", length = 255)
    private String headBranch;

    @Column(name = "head_sha", length = 64)
    private String headSha;

    @Column(name = "base_branch", length = 255)
    private String baseBranch;

    @Column(name = "html_url", length = 500)
    private String htmlUrl;

    @Column(name = "additions", nullable = false)
    private int additions = 0;

    @Column(name = "deletions", nullable = false)
    private int deletions = 0;

    @Column(name = "changed_files", nullable = false)
    private int changedFiles = 0;

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    public PullRequest() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Repository getRepository() { return repository; }
    public void setRepository(Repository repository) { this.repository = repository; }

    public Integer getPrNumber() { return prNumber; }
    public void setPrNumber(Integer prNumber) { this.prNumber = prNumber; }

    public Long getGithubPrId() { return githubPrId; }
    public void setGithubPrId(Long githubPrId) { this.githubPrId = githubPrId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getAuthorLogin() { return authorLogin; }
    public void setAuthorLogin(String authorLogin) { this.authorLogin = authorLogin; }

    public String getAuthorAvatar() { return authorAvatar; }
    public void setAuthorAvatar(String authorAvatar) { this.authorAvatar = authorAvatar; }

    public String getHeadBranch() { return headBranch; }
    public void setHeadBranch(String headBranch) { this.headBranch = headBranch; }

    public String getHeadSha() { return headSha; }
    public void setHeadSha(String headSha) { this.headSha = headSha; }

    public String getBaseBranch() { return baseBranch; }
    public void setBaseBranch(String baseBranch) { this.baseBranch = baseBranch; }

    public String getHtmlUrl() { return htmlUrl; }
    public void setHtmlUrl(String htmlUrl) { this.htmlUrl = htmlUrl; }

    public int getAdditions() { return additions; }
    public void setAdditions(int additions) { this.additions = additions; }

    public int getDeletions() { return deletions; }
    public void setDeletions(int deletions) { this.deletions = deletions; }

    public int getChangedFiles() { return changedFiles; }
    public void setChangedFiles(int changedFiles) { this.changedFiles = changedFiles; }

    public Instant getLastSyncedAt() { return lastSyncedAt; }
    public void setLastSyncedAt(Instant lastSyncedAt) { this.lastSyncedAt = lastSyncedAt; }
}
