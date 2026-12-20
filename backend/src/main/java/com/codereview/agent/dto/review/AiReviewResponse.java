package com.codereview.agent.dto.review;

import java.util.ArrayList;
import java.util.List;

public class AiReviewResponse {
    private String overallSummary;
    private List<AiIssuePayload> issues = new ArrayList<>();
    private String modelUsed;
    private boolean demoMode;

    public AiReviewResponse() {}

    public String getOverallSummary() { return overallSummary; }
    public void setOverallSummary(String overallSummary) { this.overallSummary = overallSummary; }

    public List<AiIssuePayload> getIssues() { return issues; }
    public void setIssues(List<AiIssuePayload> issues) { this.issues = issues; }

    public String getModelUsed() { return modelUsed; }
    public void setModelUsed(String modelUsed) { this.modelUsed = modelUsed; }

    public boolean isDemoMode() { return demoMode; }
    public void setDemoMode(boolean demoMode) { this.demoMode = demoMode; }
}
