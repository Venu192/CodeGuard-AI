package com.codereview.agent.ai;

import com.codereview.agent.dto.github.PrFileDto;
import com.codereview.agent.dto.review.AiIssuePayload;
import com.codereview.agent.entity.PullRequest;
import com.codereview.agent.util.DiffParser;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PromptBuilder {

    public String buildReviewPrompt(PullRequest pr,
                                    List<PrFileDto> files,
                                    List<AiIssuePayload> staticFindings,
                                    String customInstructions,
                                    int maxPatchChars) {
        StringBuilder sb = new StringBuilder();
        sb.append("Review the following GitHub Pull Request carefully.\n\n");
        sb.append("PR #").append(pr.getPrNumber()).append(": ").append(pr.getTitle()).append("\n");
        if (pr.getBody() != null && !pr.getBody().isBlank()) {
            sb.append("PR Description:\n").append(pr.getBody()).append("\n\n");
        }
        sb.append("Analyze for ALL of the following:\n");
        sb.append("1. Logical bugs\n");
        sb.append("2. Security vulnerabilities\n");
        sb.append("3. SQL injection\n");
        sb.append("4. Authentication problems\n");
        sb.append("5. Authorization problems\n");
        sb.append("6. Null pointer exceptions\n");
        sb.append("7. Performance problems\n");
        sb.append("8. Unnecessary database queries (e.g., N+1)\n");
        sb.append("9. Duplicate code\n");
        sb.append("10. Bad coding practices\n");
        sb.append("11. Exception handling problems\n");
        sb.append("12. Maintainability problems\n\n");

        if (customInstructions != null && !customInstructions.isBlank()) {
            sb.append("Additional team review instructions:\n").append(customInstructions).append("\n\n");
        }

        if (staticFindings != null && !staticFindings.isEmpty()) {
            sb.append("Static analyzer preliminary signals (verify and avoid duplicating verbatim):\n");
            for (AiIssuePayload sf : staticFindings) {
                sb.append("- ").append(sf.getFileName()).append(" L").append(sf.getLineNumber())
                  .append(": ").append(sf.getTitle()).append("\n");
            }
            sb.append("\n");
        }

        sb.append("STRICT GROUNDING RULES:\n");
        sb.append("- Each diff line is annotated with [L<number>] for the RIGHT (new) file side or [DEL] for deleted lines.\n");
        sb.append("- Use ONLY the exact [L<number>] shown in the diff for lineNumber. If unsure, set lineNumber to null.\n");
        sb.append("- NEVER invent line numbers, file names, or issues without quoting exact evidence from the diff.\n");
        sb.append("- Respond ONLY with valid JSON matching the schema below (no markdown fences):\n");
        sb.append("""
            {
              "overallSummary": "Concise technical summary of the PR and key risks.",
              "issues": [
                {
                  "fileName": "exact/path/from/diff.java",
                  "lineNumber": 42,
                  "title": "Short issue title",
                  "description": "What is wrong",
                  "severity": "CRITICAL | HIGH | MEDIUM | LOW",
                  "category": "LOGIC_BUG | SECURITY | SQL_INJECTION | AUTHENTICATION | AUTHORIZATION | NULL_POINTER | PERFORMANCE | DATABASE_QUERY | DUPLICATE_CODE | BEST_PRACTICE | EXCEPTION_HANDLING | MAINTAINABILITY",
                  "whyProblem": "Impact and risk explanation",
                  "recommendedSolution": "Concrete actionable fix",
                  "originalCode": "Exact snippet from diff",
                  "suggestedCode": "Corrected code snippet",
                  "evidence": "Exact line or code token from diff proving this issue"
                }
              ]
            }
            """);
        sb.append("\nCHANGED FILES AND DIFFS:\n");

        int remaining = maxPatchChars;
        for (PrFileDto file : files) {
            if (remaining <= 0) {
                sb.append("\n[Additional files omitted due to prompt size limit]\n");
                break;
            }
            sb.append("\n--- FILE: ").append(file.getFilename())
              .append(" (status: ").append(file.getStatus())
              .append(", +").append(file.getAdditions())
              .append(" -").append(file.getDeletions()).append(") ---\n");
            String annotated = DiffParser.annotatePatchWithLineNumbers(file.getPatch());
            if (annotated.isBlank()) {
                sb.append("[No textual diff available]\n");
                continue;
            }
            if (annotated.length() > remaining) {
                sb.append(annotated, 0, remaining).append("\n[Diff truncated]\n");
                remaining = 0;
            } else {
                sb.append(annotated);
                remaining -= annotated.length();
            }
        }
        return sb.toString();
    }
}
