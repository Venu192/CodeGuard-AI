package com.codereview.agent.dto.github;

public class PublishReviewResponse {
    private Long githubReviewId;
    private String htmlUrl;
    private int inlineCommentsPublished;
    private int findingsInSummary;
    private String message;

    public Long getGithubReviewId() { return githubReviewId; }
    public void setGithubReviewId(Long githubReviewId) { this.githubReviewId = githubReviewId; }

    public String getHtmlUrl() { return htmlUrl; }
    public void setHtmlUrl(String htmlUrl) { this.htmlUrl = htmlUrl; }

    public int getInlineCommentsPublished() { return inlineCommentsPublished; }
    public void setInlineCommentsPublished(int inlineCommentsPublished) { this.inlineCommentsPublished = inlineCommentsPublished; }

    public int getFindingsInSummary() { return findingsInSummary; }
    public void setFindingsInSummary(int findingsInSummary) { this.findingsInSummary = findingsInSummary; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
