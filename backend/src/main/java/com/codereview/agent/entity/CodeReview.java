package com.codereview.agent.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "code_reviews", indexes = {
    @Index(name = "idx_code_reviews_pr_id", columnList = "pull_request_id"),
    @Index(name = "idx_code_reviews_user_id", columnList = "user_id"),
    @Index(name = "idx_code_reviews_status", columnList = "status"),
    @Index(name = "idx_code_reviews_created_at", columnList = "created_at")
})
public class CodeReview extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pull_request_id", nullable = false)
    private PullRequest pullRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ReviewStatus status = ReviewStatus.PENDING;

    @Column(name = "model_used", length = 100)
    private String modelUsed;

    @Column(name = "trigger_source", nullable = false, length = 40)
    private String triggerSource = "MANUAL";

    @Column(name = "demo_mode", nullable = false)
    private boolean demoMode = false;

    @Column(name = "overall_summary", columnDefinition = "TEXT")
    private String overallSummary;

    @Column(name = "total_issues", nullable = false)
    private int totalIssues = 0;

    @Column(name = "critical_count", nullable = false)
    private int criticalCount = 0;

    @Column(name = "high_count", nullable = false)
    private int highCount = 0;

    @Column(name = "medium_count", nullable = false)
    private int mediumCount = 0;

    @Column(name = "low_count", nullable = false)
    private int lowCount = 0;

    @Column(name = "files_analyzed", nullable = false)
    private int filesAnalyzed = 0;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "published_to_github", nullable = false)
    private boolean publishedToGithub = false;

    @Column(name = "github_review_id")
    private Long githubReviewId;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @OneToMany(mappedBy = "codeReview", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReviewIssue> issues = new ArrayList<>();

    public CodeReview() {}

    public void addIssue(ReviewIssue issue) {
        issues.add(issue);
        issue.setCodeReview(this);
    }

    public void recalculateCounts() {
        int crit = 0, high = 0, med = 0, low = 0;
        for (ReviewIssue issue : issues) {
            if (issue.getSeverity() == IssueSeverity.CRITICAL) crit++;
            else if (issue.getSeverity() == IssueSeverity.HIGH) high++;
            else if (issue.getSeverity() == IssueSeverity.MEDIUM) med++;
            else low++;
        }
        this.criticalCount = crit;
        this.highCount = high;
        this.mediumCount = med;
        this.lowCount = low;
        this.totalIssues = issues.size();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PullRequest getPullRequest() { return pullRequest; }
    public void setPullRequest(PullRequest pullRequest) { this.pullRequest = pullRequest; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public ReviewStatus getStatus() { return status; }
    public void setStatus(ReviewStatus status) { this.status = status; }

    public String getModelUsed() { return modelUsed; }
    public void setModelUsed(String modelUsed) { this.modelUsed = modelUsed; }

    public String getTriggerSource() { return triggerSource; }
    public void setTriggerSource(String triggerSource) { this.triggerSource = triggerSource; }

    public boolean isDemoMode() { return demoMode; }
    public void setDemoMode(boolean demoMode) { this.demoMode = demoMode; }

    public String getOverallSummary() { return overallSummary; }
    public void setOverallSummary(String overallSummary) { this.overallSummary = overallSummary; }

    public int getTotalIssues() { return totalIssues; }
    public void setTotalIssues(int totalIssues) { this.totalIssues = totalIssues; }

    public int getCriticalCount() { return criticalCount; }
    public void setCriticalCount(int criticalCount) { this.criticalCount = criticalCount; }

    public int getHighCount() { return highCount; }
    public void setHighCount(int highCount) { this.highCount = highCount; }

    public int getMediumCount() { return mediumCount; }
    public void setMediumCount(int mediumCount) { this.mediumCount = mediumCount; }

    public int getLowCount() { return lowCount; }
    public void setLowCount(int lowCount) { this.lowCount = lowCount; }

    public int getFilesAnalyzed() { return filesAnalyzed; }
    public void setFilesAnalyzed(int filesAnalyzed) { this.filesAnalyzed = filesAnalyzed; }

    public Long getDurationMs() { return durationMs; }
    public void setDurationMs(Long durationMs) { this.durationMs = durationMs; }

    public boolean isPublishedToGithub() { return publishedToGithub; }
    public void setPublishedToGithub(boolean publishedToGithub) { this.publishedToGithub = publishedToGithub; }

    public Long getGithubReviewId() { return githubReviewId; }
    public void setGithubReviewId(Long githubReviewId) { this.githubReviewId = githubReviewId; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }

    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }

    public List<ReviewIssue> getIssues() { return issues; }
    public void setIssues(List<ReviewIssue> issues) { this.issues = issues; }
}
