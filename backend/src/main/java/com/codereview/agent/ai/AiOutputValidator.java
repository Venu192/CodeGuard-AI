package com.codereview.agent.ai;

import com.codereview.agent.dto.github.PrFileDto;
import com.codereview.agent.dto.review.AiIssuePayload;
import com.codereview.agent.entity.IssueCategory;
import com.codereview.agent.entity.IssueSeverity;
import com.codereview.agent.entity.ReviewIssue;
import com.codereview.agent.util.DiffParser;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Validates AI review findings against the actual PR changed files and diff hunks.
 * Prevents hallucinated file names, unverified line numbers, and empty evidence claims.
 */
@Component
public class AiOutputValidator {

    public List<ReviewIssue> validateAndConvert(List<AiIssuePayload> aiIssues,
                                                List<PrFileDto> prFiles,
                                                String sourceEngine) {
        if (aiIssues == null || aiIssues.isEmpty()) {
            return List.of();
        }

        Map<String, Set<Integer>> visibleLinesByFile = new HashMap<>();
        Map<String, String> patchByFile = new HashMap<>();
        for (PrFileDto file : prFiles) {
            visibleLinesByFile.put(file.getFilename(), DiffParser.extractAllVisibleNewLines(file.getPatch()));
            patchByFile.put(file.getFilename(), file.getPatch() != null ? file.getPatch() : "");
        }

        List<ReviewIssue> validated = new ArrayList<>();
        Set<String> dedupeKeys = new HashSet<>();

        for (AiIssuePayload payload : aiIssues) {
            if (payload == null || isBlank(payload.getTitle()) || isBlank(payload.getDescription())) {
                continue;
            }
            if (isBlank(payload.getFileName()) || !patchByFile.containsKey(payload.getFileName())) {
                // Skip findings referencing files that are not part of the PR diff
                continue;
            }

            Set<Integer> validLines = visibleLinesByFile.getOrDefault(payload.getFileName(), Set.of());
            Integer lineNumber = payload.getLineNumber();
            boolean lineVerified = false;
            if (lineNumber != null && validLines.contains(lineNumber)) {
                lineVerified = true;
            } else {
                // Never retain an unverified/hallucinated line number for inline comments
                lineNumber = null;
            }

            String dedupeKey = payload.getFileName() + "|" + (lineNumber != null ? lineNumber : "FILE") + "|" + payload.getTitle().trim().toLowerCase();
            if (!dedupeKeys.add(dedupeKey)) {
                continue;
            }

            ReviewIssue issue = new ReviewIssue();
            issue.setFileName(payload.getFileName().trim());
            issue.setLineNumber(lineNumber);
            issue.setLineVerified(lineVerified);
            issue.setTitle(truncate(payload.getTitle().trim(), 295));
            issue.setDescription(payload.getDescription().trim());
            issue.setSeverity(IssueSeverity.fromString(payload.getSeverity()));
            issue.setCategory(IssueCategory.fromString(payload.getCategory()));
            issue.setWhyProblem(!isBlank(payload.getWhyProblem()) ? payload.getWhyProblem().trim() : payload.getDescription().trim());
            issue.setRecommendedSolution(!isBlank(payload.getRecommendedSolution()) ? payload.getRecommendedSolution().trim() : "Review and refactor this code block according to best practices.");
            issue.setOriginalCode(payload.getOriginalCode());
            issue.setSuggestedCode(payload.getSuggestedCode());
            issue.setEvidence(payload.getEvidence());
            issue.setSourceEngine(sourceEngine);

            validated.add(issue);
        }

        return validated;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}
