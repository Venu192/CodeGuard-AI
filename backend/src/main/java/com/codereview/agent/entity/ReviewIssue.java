package com.codereview.agent.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "review_issues", indexes = {
    @Index(name = "idx_review_issues_review_id", columnList = "code_review_id"),
    @Index(name = "idx_review_issues_severity", columnList = "severity"),
    @Index(name = "idx_review_issues_file_name", columnList = "file_name")
})
public class ReviewIssue extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "code_review_id", nullable = false)
    private CodeReview codeReview;

    @Column(name = "file_name", nullable = false, length = 500)
    private String fileName;

    @Column(name = "line_number")
    private Integer lineNumber;

    @Column(name = "line_verified", nullable = false)
    private boolean lineVerified = false;

    @Column(name = "title", nullable = false, length = 300)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private IssueSeverity severity = IssueSeverity.LOW;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private IssueCategory category = IssueCategory.BEST_PRACTICE;

    @Column(name = "why_problem", nullable = false, columnDefinition = "TEXT")
    private String whyProblem;

    @Column(name = "recommended_solution", nullable = false, columnDefinition = "TEXT")
    private String recommendedSolution;

    @Column(name = "original_code", columnDefinition = "TEXT")
    private String originalCode;

    @Column(name = "suggested_code", columnDefinition = "TEXT")
    private String suggestedCode;

    @Column(name = "source_engine", nullable = false, length = 40)
    private String sourceEngine = "AI_LLM";

    @Column(name = "evidence", columnDefinition = "TEXT")
    private String evidence;

    @Column(name = "published_comment_id")
    private Long publishedCommentId;

    public ReviewIssue() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CodeReview getCodeReview() { return codeReview; }
    public void setCodeReview(CodeReview codeReview) { this.codeReview = codeReview; }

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
