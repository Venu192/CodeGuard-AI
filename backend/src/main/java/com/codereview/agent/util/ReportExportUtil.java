package com.codereview.agent.util;

import com.codereview.agent.entity.CodeReview;
import com.codereview.agent.entity.ReviewIssue;

public final class ReportExportUtil {

    private ReportExportUtil() {}

    public static String toMarkdownReport(CodeReview review) {
        StringBuilder sb = new StringBuilder();
        sb.append("# AI Code Review Report\n\n");
        sb.append("- **Repository:** ").append(review.getPullRequest().getRepository().getFullName()).append("\n");
        sb.append("- **Pull Request:** #").append(review.getPullRequest().getPrNumber())
          .append(" — ").append(review.getPullRequest().getTitle()).append("\n");
        sb.append("- **Status:** ").append(review.getStatus()).append("\n");
        sb.append("- **Model:** ").append(review.getModelUsed() != null ? review.getModelUsed() : "N/A").append("\n");
        if (review.isDemoMode()) {
            sb.append("- **Mode:** DEMO / FALLBACK (Configure ANTHROPIC_API_KEY for live AI review)\n");
        }
        sb.append("- **Files Analyzed:** ").append(review.getFilesAnalyzed()).append("\n");
        sb.append("- **Completed At:** ").append(review.getCompletedAt()).append("\n\n");

        sb.append("## Summary\n\n");
        sb.append(review.getOverallSummary() != null ? review.getOverallSummary() : "No summary available.").append("\n\n");

        sb.append("## Severity Breakdown\n\n");
        sb.append("| Total | Critical | High | Medium | Low |\n");
        sb.append("|---:|---:|---:|---:|---:|\n");
        sb.append("| ").append(review.getTotalIssues())
          .append(" | ").append(review.getCriticalCount())
          .append(" | ").append(review.getHighCount())
          .append(" | ").append(review.getMediumCount())
          .append(" | ").append(review.getLowCount()).append(" |\n\n");

        sb.append("## Findings\n\n");
        if (review.getIssues().isEmpty()) {
            sb.append("No issues were reported in this review.\n");
            return sb.toString();
        }
        int idx = 1;
        for (ReviewIssue issue : review.getIssues()) {
            sb.append("### ").append(idx++).append(". [").append(issue.getSeverity()).append("] ").append(issue.getTitle()).append("\n\n");
            sb.append("- **File:** `").append(issue.getFileName()).append("`");
            if (issue.getLineNumber() != null) {
                sb.append(" (Line ").append(issue.getLineNumber())
                  .append(issue.isLineVerified() ? " - verified" : " - unverified").append(")");
            }
            sb.append("\n");
            sb.append("- **Category:** ").append(issue.getCategory()).append("\n");
            sb.append("- **Source:** ").append(issue.getSourceEngine()).append("\n\n");
            sb.append("**Description:** ").append(issue.getDescription()).append("\n\n");
            sb.append("**Why it is a problem:** ").append(issue.getWhyProblem()).append("\n\n");
            sb.append("**Recommended solution:** ").append(issue.getRecommendedSolution()).append("\n\n");
            if (issue.getSuggestedCode() != null && !issue.getSuggestedCode().isBlank()) {
                sb.append("**Suggested fix:**\n```\n").append(issue.getSuggestedCode()).append("\n```\n\n");
            }
        }
        return sb.toString();
    }
}
