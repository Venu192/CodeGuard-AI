package com.codereview.agent.dto.dashboard;

import com.codereview.agent.dto.review.CodeReviewDto;
import java.util.ArrayList;
import java.util.List;

public class DashboardStatsDto {
    private long totalRepositories;
    private long totalPullRequestsReviewed;
    private long totalIssuesDetected;
    private long criticalIssues;
    private long highIssues;
    private long mediumIssues;
    private long lowIssues;
    private boolean githubConnected;
    private String githubUsername;
    private List<CodeReviewDto> recentReviews = new ArrayList<>();
    private List<ActivityPointDto> activityChart = new ArrayList<>();

    public long getTotalRepositories() { return totalRepositories; }
    public void setTotalRepositories(long totalRepositories) { this.totalRepositories = totalRepositories; }

    public long getTotalPullRequestsReviewed() { return totalPullRequestsReviewed; }
    public void setTotalPullRequestsReviewed(long totalPullRequestsReviewed) { this.totalPullRequestsReviewed = totalPullRequestsReviewed; }

    public long getTotalIssuesDetected() { return totalIssuesDetected; }
    public void setTotalIssuesDetected(long totalIssuesDetected) { this.totalIssuesDetected = totalIssuesDetected; }

    public long getCriticalIssues() { return criticalIssues; }
    public void setCriticalIssues(long criticalIssues) { this.criticalIssues = criticalIssues; }

    public long getHighIssues() { return highIssues; }
    public void setHighIssues(long highIssues) { this.highIssues = highIssues; }

    public long getMediumIssues() { return mediumIssues; }
    public void setMediumIssues(long mediumIssues) { this.mediumIssues = mediumIssues; }

    public long getLowIssues() { return lowIssues; }
    public void setLowIssues(long lowIssues) { this.lowIssues = lowIssues; }

    public boolean isGithubConnected() { return githubConnected; }
    public void setGithubConnected(boolean githubConnected) { this.githubConnected = githubConnected; }

    public String getGithubUsername() { return githubUsername; }
    public void setGithubUsername(String githubUsername) { this.githubUsername = githubUsername; }

    public List<CodeReviewDto> getRecentReviews() { return recentReviews; }
    public void setRecentReviews(List<CodeReviewDto> recentReviews) { this.recentReviews = recentReviews; }

    public List<ActivityPointDto> getActivityChart() { return activityChart; }
    public void setActivityChart(List<ActivityPointDto> activityChart) { this.activityChart = activityChart; }
}
