package com.codereview.agent.dto.review;

import com.codereview.agent.entity.ReviewStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class CodeReviewDto {
    private Long id;
    private Long pullRequestId;
    private Long repositoryId;
    private String repositoryFullName;
    private Integer prNumber;
    private String prTitle;
    private String prHtmlUrl;
    private ReviewStatus status;
    private String modelUsed;
    private String triggerSource;
    private boolean demoMode;
    private String overallSummary;
    private int totalIssues;
    private int criticalCount;
    private int highCount;
    private int mediumCount;
    private int lowCount;
    private int filesAnalyzed;
    private Long durationMs;
    private boolean publishedToGithub;
    private Long githubReviewId;
    private String errorMessage;
    private Instant startedAt;
    private Instant completedAt;
    private Instant createdAt;
    private List<ReviewIssueDto> issues = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPullRequestId() { return pullRequestId; }
    public void setPullRequestId(Long pullRequestId) { this.pullRequestId = pullRequestId; }

    public Long getRepositoryId() { return repositoryId; }
    public void setRepositoryId(Long repositoryId) { this.repositoryId = repositoryId; }

    public String getRepositoryFullName() { return repositoryFullName; }
    public void setRepositoryFullName(String repositoryFullName) { this.repositoryFullName = repositoryFullName; }

    public Integer getPrNumber() { return prNumber; }
    public void setPrNumber(Integer prNumber) { this.prNumber = prNumber; }

    public String getPrTitle() { return prTitle; }
    public void setPrTitle(String prTitle) { this.prTitle = prTitle; }

    public String getPrHtmlUrl() { return prHtmlUrl; }
    public void setPrHtmlUrl(String prHtmlUrl) { this.prHtmlUrl = prHtmlUrl; }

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

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public List<ReviewIssueDto> getIssues() { return issues; }
    public void setIssues(List<ReviewIssueDto> issues) { this.issues = issues; }
}
