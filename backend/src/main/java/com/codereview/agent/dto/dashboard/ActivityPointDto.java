package com.codereview.agent.dto.dashboard;

public class ActivityPointDto {
    private String date;
    private int reviews;
    private int issues;

    public ActivityPointDto() {}

    public ActivityPointDto(String date, int reviews, int issues) {
        this.date = date;
        this.reviews = reviews;
        this.issues = issues;
    }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public int getReviews() { return reviews; }
    public void setReviews(int reviews) { this.reviews = reviews; }

    public int getIssues() { return issues; }
    public void setIssues(int issues) { this.issues = issues; }
}
