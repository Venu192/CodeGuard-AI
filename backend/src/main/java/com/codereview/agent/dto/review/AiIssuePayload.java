package com.codereview.agent.dto.review;

public class AiIssuePayload {
    private String fileName;
    private Integer lineNumber;
    private String title;
    private String description;
    private String severity;
    private String category;
    private String whyProblem;
    private String recommendedSolution;
    private String originalCode;
    private String suggestedCode;
    private String evidence;

    public AiIssuePayload() {}

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public Integer getLineNumber() { return lineNumber; }
    public void setLineNumber(Integer lineNumber) { this.lineNumber = lineNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getWhyProblem() { return whyProblem; }
    public void setWhyProblem(String whyProblem) { this.whyProblem = whyProblem; }

    public String getRecommendedSolution() { return recommendedSolution; }
    public void setRecommendedSolution(String recommendedSolution) { this.recommendedSolution = recommendedSolution; }

    public String getOriginalCode() { return originalCode; }
    public void setOriginalCode(String originalCode) { this.originalCode = originalCode; }

    public String getSuggestedCode() { return suggestedCode; }
    public void setSuggestedCode(String suggestedCode) { this.suggestedCode = suggestedCode; }

    public String getEvidence() { return evidence; }
    public void setEvidence(String evidence) { this.evidence = evidence; }
}
