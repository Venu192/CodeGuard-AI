package com.codereview.agent.dto.github;

import java.util.List;

public class PublishReviewRequest {
    private boolean includeInlineComments = true;
    private String reviewEvent = "COMMENT"; // COMMENT, REQUEST_CHANGES, APPROVE
    private String customSummaryNote;
    private List<Long> issueIds; // optional subset; null/empty means all

    public boolean isIncludeInlineComments() { return includeInlineComments; }
    public void setIncludeInlineComments(boolean includeInlineComments) { this.includeInlineComments = includeInlineComments; }

    public String getReviewEvent() { return reviewEvent; }
    public void setReviewEvent(String reviewEvent) { this.reviewEvent = reviewEvent; }

    public String getCustomSummaryNote() { return customSummaryNote; }
    public void setCustomSummaryNote(String customSummaryNote) { this.customSummaryNote = customSummaryNote; }

    public List<Long> getIssueIds() { return issueIds; }
    public void setIssueIds(List<Long> issueIds) { this.issueIds = issueIds; }
}
