package com.codereview.agent.dto.review;

import com.codereview.agent.entity.IssueCategory;
import com.codereview.agent.entity.IssueSeverity;

public class ReviewIssueDto {
    private Long id;
    private String fileName;
    private Integer lineNumber;
    private boolean lineVerified;
    private String title;
    private String description;
    private IssueSeverity severity;
    private IssueCategory category;
    private String whyProblem;
    private String recommendedSolution;
    private String originalCode;
    private String suggestedCode;
    private String sourceEngine;
    private String evidence;
    private Long publishedCommentId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public Integer getLineNumber() { return lineNumber; }
    public void setLineNumber(Integer lineNumber) { this.lineNumber = lineNumber; }

    public boolean isLineVerified() { return lineVerified; }
    public void setLineVerified(boolean lineVerified) { this.lineVerified = lineVerified; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public IssueSeverity getSeverity() { return severity; }
    public void setSeverity(IssueSeverity severity) { this.severity = severity; }

    public IssueCategory getCategory() { return category; }
    public void setCategory(IssueCategory category) { this.category = category; }

    public String getWhyProblem() { return whyProblem; }
    public void setWhyProblem(String whyProblem) { this.whyProblem = whyProblem; }

    public String getRecommendedSolution() { return recommendedSolution; }
    public void setRecommendedSolution(String recommendedSolution) { this.recommendedSolution = recommendedSolution; }

    public String getOriginalCode() { return originalCode; }
    public void setOriginalCode(String originalCode) { this.originalCode = originalCode; }

    public String getSuggestedCode() { return suggestedCode; }
    public void setSuggestedCode(String suggestedCode) { this.suggestedCode = suggestedCode; }

    public String getSourceEngine() { return sourceEngine; }
    public void setSourceEngine(String sourceEngine) { this.sourceEngine = sourceEngine; }

    public String getEvidence() { return evidence; }
    public void setEvidence(String evidence) { this.evidence = evidence; }

    public Long getPublishedCommentId() { return publishedCommentId; }
    public void setPublishedCommentId(Long publishedCommentId) { this.publishedCommentId = publishedCommentId; }
}
