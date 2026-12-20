package com.codereview.agent.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "review_history", indexes = {
    @Index(name = "idx_review_history_user_id", columnList = "user_id"),
    @Index(name = "idx_review_history_created_at", columnList = "created_at")
})
public class ReviewHistory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "code_review_id")
    private CodeReview codeReview;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "repository_name", nullable = false, length = 300)
    private String repositoryName;

    @Column(name = "pr_number", nullable = false)
    private Integer prNumber;

    @Column(name = "pr_title", length = 500)
    private String prTitle;

    @Column(name = "action", nullable = false, length = 60)
    private String action;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "total_issues", nullable = false)
    private int totalIssues = 0;

    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    public ReviewHistory() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CodeReview getCodeReview() { return codeReview; }
    public void setCodeReview(CodeReview codeReview) { this.codeReview = codeReview; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getRepositoryName() { return repositoryName; }
    public void setRepositoryName(String repositoryName) { this.repositoryName = repositoryName; }

    public Integer getPrNumber() { return prNumber; }
    public void setPrNumber(Integer prNumber) { this.prNumber = prNumber; }

    public String getPrTitle() { return prTitle; }
    public void setPrTitle(String prTitle) { this.prTitle = prTitle; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getTotalIssues() { return totalIssues; }
    public void setTotalIssues(int totalIssues) { this.totalIssues = totalIssues; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
