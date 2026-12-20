package com.codereview.agent.dto.review;

public class StartReviewRequest {
    private boolean forceDemoMode = false;
    private String customInstructions;

    public boolean isForceDemoMode() { return forceDemoMode; }
    public void setForceDemoMode(boolean forceDemoMode) { this.forceDemoMode = forceDemoMode; }

    public String getCustomInstructions() { return customInstructions; }
    public void setCustomInstructions(String customInstructions) { this.customInstructions = customInstructions; }
}
