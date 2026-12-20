package com.codereview.agent.service;

import com.codereview.agent.ai.AiOutputValidator;
import com.codereview.agent.ai.AiReviewClient;
import com.codereview.agent.dto.github.PrFileDto;
import com.codereview.agent.dto.github.PublishReviewRequest;
import com.codereview.agent.dto.github.PublishReviewResponse;
import com.codereview.agent.dto.review.*;
import com.codereview.agent.entity.*;
import com.codereview.agent.exception.BadRequestException;
import com.codereview.agent.exception.ResourceNotFoundException;
import com.codereview.agent.github.GithubApiClient;
import com.codereview.agent.integration.JavaStaticAnalyzer;
import com.codereview.agent.repository.*;
import com.codereview.agent.util.ReportExportUtil;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);

    private final PullRequestRepository pullRequestRepository;
    private final CodeReviewRepository codeReviewRepository;
    private final UserRepository userRepository;
    private final GithubService githubService;
    private final GithubApiClient githubApiClient;
    private final JavaStaticAnalyzer staticAnalyzer;
    private final AiReviewClient aiReviewClient;
    private final AiOutputValidator aiOutputValidator;
    private final ReviewHistoryService reviewHistoryService;

    @Value("${app.ai.max-files-per-review:15}")
    private int maxFilesPerReview = 15;

    public ReviewService(PullRequestRepository pullRequestRepository,
            CodeReviewRepository codeReviewRepository,
            UserRepository userRepository,
            GithubService githubService,
            GithubApiClient githubApiClient,
            JavaStaticAnalyzer staticAnalyzer,
            AiReviewClient aiReviewClient,
            AiOutputValidator aiOutputValidator,
            ReviewHistoryService reviewHistoryService) {
        this.pullRequestRepository = pullRequestRepository;
        this.codeReviewRepository = codeReviewRepository;
        this.userRepository = userRepository;
        this.githubService = githubService;
        this.githubApiClient = githubApiClient;
        this.staticAnalyzer = staticAnalyzer;
        this.aiReviewClient = aiReviewClient;
        this.aiOutputValidator = aiOutputValidator;
        this.reviewHistoryService = reviewHistoryService;
    }

    @Transactional
    public CodeReviewDto startReview(Long userId, Long pullRequestId, StartReviewRequest request,
            String triggerSource) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        PullRequest pr = pullRequestRepository.findByIdAndRepositoryUserId(pullRequestId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pull Request not found or access denied."));

        CodeReview review = new CodeReview();
        review.setPullRequest(pr);
        review.setUser(user);
        review.setStatus(ReviewStatus.IN_PROGRESS);
        review.setTriggerSource(triggerSource != null ? triggerSource : "MANUAL");
        review.setStartedAt(Instant.now());
        review = codeReviewRepository.save(review);

        long startMs = System.currentTimeMillis();
        try {
            // STEP 1 & 2: Fetch PR metadata and changed files from GitHub
            String token = githubService.resolveToken(userId);
            String owner = pr.getRepository().getOwnerLogin();
            String repoName = pr.getRepository().getName();

            JsonNode latestPr = githubApiClient.getPullRequest(owner, repoName, pr.getPrNumber(), token);
            githubService.populatePrFromJson(pr, pr.getRepository(), latestPr);
            pr = pullRequestRepository.save(pr);

            List<PrFileDto> allFiles = githubApiClient.getPullRequestFiles(owner, repoName, pr.getPrNumber(), token);
            List<PrFileDto> filesToAnalyze = allFiles.size() > maxFilesPerReview
                    ? allFiles.subList(0, maxFilesPerReview)
                    : allFiles;

            // STEP 3: Static & security analysis (JavaParser / regex rules)
            List<AiIssuePayload> staticFindings = staticAnalyzer.analyzeFiles(filesToAnalyze);

            // STEP 4 & 5: LLM-based code review through Spring AI (Anthropic Claude)
            boolean forceDemo = request != null && request.isForceDemoMode();
            String customInstructions = request != null ? request.getCustomInstructions() : null;
            AiReviewResponse aiResponse = aiReviewClient.runReview(
                    pr, filesToAnalyze, staticFindings, customInstructions, forceDemo);

            // STEP 6: Validate AI output against actual PR files & diff line numbers
            String engineLabel = aiResponse.isDemoMode() ? "STATIC_ANALYZER" : "AI_LLM";
            List<ReviewIssue> validatedIssues = aiOutputValidator.validateAndConvert(
                    aiResponse.getIssues(), filesToAnalyze, engineLabel);

            // Merge static findings not already captured by the LLM when running live AI
            if (!aiResponse.isDemoMode() && !staticFindings.isEmpty()) {
                List<ReviewIssue> validatedStatic = aiOutputValidator.validateAndConvert(
                        staticFindings, filesToAnalyze, "STATIC_ANALYZER");
                Set<String> existingKeys = new HashSet<>();
                for (ReviewIssue i : validatedIssues) {
                    existingKeys.add(i.getFileName() + "|" + i.getLineNumber() + "|" + i.getCategory());
                }
                for (ReviewIssue s : validatedStatic) {
                    String key = s.getFileName() + "|" + s.getLineNumber() + "|" + s.getCategory();
                    if (existingKeys.add(key)) {
                        validatedIssues.add(s);
                    }
                }
            }

            // STEP 7: Persist findings in PostgreSQL
            for (ReviewIssue issue : validatedIssues) {
                review.addIssue(issue);
            }
            review.recalculateCounts();
            review.setOverallSummary(aiResponse.getOverallSummary());
            review.setModelUsed(aiResponse.getModelUsed());
            review.setDemoMode(aiResponse.isDemoMode());
            review.setFilesAnalyzed(filesToAnalyze.size());
            review.setStatus(ReviewStatus.COMPLETED);
            review.setCompletedAt(Instant.now());
            review.setDurationMs(System.currentTimeMillis() - startMs);

            CodeReview saved = codeReviewRepository.save(review);

            reviewHistoryService.record(
                    user, saved, pr.getRepository().getFullName(), pr.getPrNumber(), pr.getTitle(),
                    "REVIEW_COMPLETED", "COMPLETED", saved.getTotalIssues(),
                    "Analyzed " + saved.getFilesAnalyzed() + " file(s) using " + saved.getModelUsed());

            return toDto(saved, true);
        } catch (Exception ex) {
            log.error("AI review failed for PR #{}", pr.getPrNumber(), ex);
            review.setStatus(ReviewStatus.FAILED);
            review.setErrorMessage(ex.getMessage());
            review.setCompletedAt(Instant.now());
            review.setDurationMs(System.currentTimeMillis() - startMs);
            codeReviewRepository.save(review);

            reviewHistoryService.record(
                    user, review, pr.getRepository().getFullName(), pr.getPrNumber(), pr.getTitle(),
                    "REVIEW_FAILED", "FAILED", 0, ex.getMessage());
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public List<CodeReviewDto> listUserReviews(Long userId) {
        return codeReviewRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(r -> toDto(r, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public CodeReviewDto getReview(Long userId, Long reviewId) {
        CodeReview review = codeReviewRepository.findByIdAndUserId(reviewId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Code review not found."));
        return toDto(review, true);
    }

    @Transactional(readOnly = true)
    public String exportMarkdown(Long userId, Long reviewId) {
        CodeReview review = codeReviewRepository.findByIdAndUserId(reviewId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Code review not found."));
        return ReportExportUtil.toMarkdownReport(review);
    }

    @Transactional
    public PublishReviewResponse publishToGithub(Long userId, Long reviewId, PublishReviewRequest request) {
        CodeReview review = codeReviewRepository.findByIdAndUserId(reviewId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Code review not found."));
        if (review.getStatus() != ReviewStatus.COMPLETED) {
            throw new BadRequestException("Only completed reviews can be published to GitHub.");
        }

        PullRequest pr = review.getPullRequest();
        String token = githubService.resolveToken(userId);
        List<ReviewIssue> targetIssues = filterIssuesForPublish(review.getIssues(), request.getIssueIds());

        String summaryBody = buildGithubSummaryBody(review, targetIssues, request.getCustomSummaryNote());
        List<Map<String, Object>> inlineComments = new ArrayList<>();

        if (request.isIncludeInlineComments()) {
            for (ReviewIssue issue : targetIssues) {
                if (issue.isLineVerified() && issue.getLineNumber() != null && issue.getLineNumber() > 0) {
                    Map<String, Object> comment = new LinkedHashMap<>();
                    comment.put("path", issue.getFileName());
                    comment.put("line", issue.getLineNumber());
                    comment.put("side", "RIGHT");
                    comment.put("body", formatInlineComment(issue));
                    inlineComments.add(comment);
                }
            }
        }

        JsonNode ghRes = githubApiClient.createPullRequestReview(
                pr.getRepository().getOwnerLogin(),
                pr.getRepository().getName(),
                pr.getPrNumber(),
                pr.getHeadSha(),
                summaryBody,
                request.getReviewEvent(),
                inlineComments,
                token);

        Long githubReviewId = ghRes.hasNonNull("id") ? ghRes.get("id").asLong() : null;
        String htmlUrl = ghRes.hasNonNull("html_url") ? ghRes.get("html_url").asText() : pr.getHtmlUrl();

        review.setPublishedToGithub(true);
        review.setGithubReviewId(githubReviewId);
        codeReviewRepository.save(review);

        reviewHistoryService.record(
                review.getUser(), review, pr.getRepository().getFullName(), pr.getPrNumber(), pr.getTitle(),
                "PUBLISHED_TO_GITHUB", "PUBLISHED", targetIssues.size(),
                "Published summary with " + inlineComments.size() + " inline comment(s).");

        PublishReviewResponse resp = new PublishReviewResponse();
        resp.setGithubReviewId(githubReviewId);
        resp.setHtmlUrl(htmlUrl);
        resp.setInlineCommentsPublished(inlineComments.size());
        resp.setFindingsInSummary(targetIssues.size());
        resp.setMessage("Review published successfully to GitHub Pull Request #" + pr.getPrNumber());
        return resp;
    }

    private List<ReviewIssue> filterIssuesForPublish(List<ReviewIssue> all, List<Long> issueIds) {
        if (issueIds == null || issueIds.isEmpty()) {
            return all;
        }
        Set<Long> idSet = new HashSet<>(issueIds);
        return all.stream().filter(i -> idSet.contains(i.getId())).toList();
    }

    private String buildGithubSummaryBody(CodeReview review, List<ReviewIssue> issues, String customNote) {
        StringBuilder sb = new StringBuilder();
        sb.append("## AI Code Review Summary\n\n");
        if (review.isDemoMode()) {
            sb.append("> **Note:** Generated in Demo/Static Analysis mode.\n\n");
        }
        if (customNote != null && !customNote.isBlank()) {
            sb.append(customNote.trim()).append("\n\n");
        }
        sb.append(review.getOverallSummary() != null ? review.getOverallSummary() : "").append("\n\n");
        sb.append("| Total | Critical | High | Medium | Low |\n");
        sb.append("|---:|---:|---:|---:|---:|\n");
        sb.append("| ").append(issues.size())
                .append(" | ").append(countSeverity(issues, IssueSeverity.CRITICAL))
                .append(" | ").append(countSeverity(issues, IssueSeverity.HIGH))
                .append(" | ").append(countSeverity(issues, IssueSeverity.MEDIUM))
                .append(" | ").append(countSeverity(issues, IssueSeverity.LOW))
                .append(" |\n\n");

        for (IssueSeverity sev : IssueSeverity.values()) {
            List<ReviewIssue> group = issues.stream().filter(i -> i.getSeverity() == sev).toList();
            if (group.isEmpty())
                continue;
            sb.append("### ").append(sev.name()).append(" (").append(group.size()).append(")\n");
            for (ReviewIssue issue : group) {
                sb.append("- **").append(issue.getTitle()).append("** — `").append(issue.getFileName()).append("`");
                if (issue.getLineNumber() != null) {
                    sb.append(":").append(issue.getLineNumber());
                }
                sb.append("\n");
            }
            sb.append("\n");
        }
        sb.append("_Reviewed by AI Code Review Agent (human-confirmed before publishing)._");
        return sb.toString();
    }

    private String formatInlineComment(ReviewIssue issue) {
        StringBuilder sb = new StringBuilder();
        sb.append("**[").append(issue.getSeverity()).append("] ").append(issue.getTitle()).append("** (`")
                .append(issue.getCategory()).append("`)\n\n")
                .append(issue.getDescription()).append("\n\n")
                .append("**Why it matters:** ").append(issue.getWhyProblem()).append("\n\n")
                .append("**Recommended fix:** ").append(issue.getRecommendedSolution());
        if (issue.getSuggestedCode() != null && !issue.getSuggestedCode().isBlank()) {
            sb.append("\n```suggestion\n").append(issue.getSuggestedCode()).append("\n```");
        }
        return sb.toString();
    }

    private long countSeverity(List<ReviewIssue> issues, IssueSeverity severity) {
        return issues.stream().filter(i -> i.getSeverity() == severity).count();
    }

    public CodeReviewDto toDto(CodeReview r, boolean includeIssues) {
        CodeReviewDto dto = new CodeReviewDto();
        dto.setId(r.getId());
        dto.setPullRequestId(r.getPullRequest().getId());
        dto.setRepositoryId(r.getPullRequest().getRepository().getId());
        dto.setRepositoryFullName(r.getPullRequest().getRepository().getFullName());
        dto.setPrNumber(r.getPullRequest().getPrNumber());
        dto.setPrTitle(r.getPullRequest().getTitle());
        dto.setPrHtmlUrl(r.getPullRequest().getHtmlUrl());
        dto.setStatus(r.getStatus());
        dto.setModelUsed(r.getModelUsed());
        dto.setTriggerSource(r.getTriggerSource());
        dto.setDemoMode(r.isDemoMode());
        dto.setOverallSummary(r.getOverallSummary());
        dto.setTotalIssues(r.getTotalIssues());
        dto.setCriticalCount(r.getCriticalCount());
        dto.setHighCount(r.getHighCount());
        dto.setMediumCount(r.getMediumCount());
        dto.setLowCount(r.getLowCount());
        dto.setFilesAnalyzed(r.getFilesAnalyzed());
        dto.setDurationMs(r.getDurationMs());
        dto.setPublishedToGithub(r.isPublishedToGithub());
        dto.setGithubReviewId(r.getGithubReviewId());
        dto.setErrorMessage(r.getErrorMessage());
        dto.setStartedAt(r.getStartedAt());
        dto.setCompletedAt(r.getCompletedAt());
        dto.setCreatedAt(r.getCreatedAt());

        if (includeIssues) {
            dto.setIssues(r.getIssues().stream().map(this::toIssueDto).toList());
        }
        return dto;
    }

    private ReviewIssueDto toIssueDto(ReviewIssue i) {
        ReviewIssueDto dto = new ReviewIssueDto();
        dto.setId(i.getId());
        dto.setFileName(i.getFileName());
        dto.setLineNumber(i.getLineNumber());
        dto.setLineVerified(i.isLineVerified());
        dto.setTitle(i.getTitle());
        dto.setDescription(i.getDescription());
        dto.setSeverity(i.getSeverity());
        dto.setCategory(i.getCategory());
        dto.setWhyProblem(i.getWhyProblem());
        dto.setRecommendedSolution(i.getRecommendedSolution());
        dto.setOriginalCode(i.getOriginalCode());
        dto.setSuggestedCode(i.getSuggestedCode());
        dto.setSourceEngine(i.getSourceEngine());
        dto.setEvidence(i.getEvidence());
        dto.setPublishedCommentId(i.getPublishedCommentId());
        return dto;
    }
}
