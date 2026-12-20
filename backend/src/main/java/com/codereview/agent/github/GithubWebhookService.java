package com.codereview.agent.github;

import com.codereview.agent.dto.review.StartReviewRequest;
import com.codereview.agent.entity.PullRequest;
import com.codereview.agent.entity.Repository;
import com.codereview.agent.exception.UnauthorizedException;
import com.codereview.agent.repository.PullRequestRepository;
import com.codereview.agent.repository.RepositoryRepository;
import com.codereview.agent.service.GithubService;
import com.codereview.agent.service.ReviewService;
import com.codereview.agent.util.WebhookSignatureVerifier;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class GithubWebhookService {

    private static final Logger log = LoggerFactory.getLogger(GithubWebhookService.class);
    private static final Set<String> TRIGGER_ACTIONS = Set.of("opened", "synchronize", "reopened");

    private final RepositoryRepository repositoryRepository;
    private final PullRequestRepository pullRequestRepository;
    private final GithubService githubService;
    private final ReviewService reviewService;
    private final ObjectMapper objectMapper;

    @Value("${app.github.webhook-secret:}")
    private String webhookSecret;

    public GithubWebhookService(RepositoryRepository repositoryRepository,
                                PullRequestRepository pullRequestRepository,
                                GithubService githubService,
                                ReviewService reviewService,
                                ObjectMapper objectMapper) {
        this.repositoryRepository = repositoryRepository;
        this.pullRequestRepository = pullRequestRepository;
        this.githubService = githubService;
        this.reviewService = reviewService;
        this.objectMapper = objectMapper;
    }

    public String handleWebhookEvent(String eventType, String signatureHeader, String rawPayload) {
        if (webhookSecret == null || webhookSecret.isBlank()) {
            log.warn("Webhook received but GITHUB_WEBHOOK_SECRET is not configured. Rejecting request.");
            throw new UnauthorizedException("Webhook secret is not configured on the server.");
        }
        if (!WebhookSignatureVerifier.isValidSignature(rawPayload, signatureHeader, webhookSecret)) {
            log.warn("Invalid GitHub webhook signature rejected.");
            throw new UnauthorizedException("Invalid X-Hub-Signature-256 webhook signature.");
        }

        if ("ping".equalsIgnoreCase(eventType)) {
            return "Webhook ping verified successfully.";
        }
        if (!"pull_request".equalsIgnoreCase(eventType)) {
            return "Ignored event type: " + eventType;
        }

        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            String action = root.path("action").asText("");
            if (!TRIGGER_ACTIONS.contains(action)) {
                return "Ignored pull_request action: " + action;
            }

            String fullName = root.path("repository").path("full_name").asText();
            JsonNode prNode = root.path("pull_request");
            int prNumber = prNode.path("number").asInt();

            List<Repository> matchingRepos = repositoryRepository.findByFullNameIgnoreCase(fullName);
            if (matchingRepos.isEmpty()) {
                return "No connected repository matched " + fullName;
            }

            for (Repository repo : matchingRepos) {
                PullRequest pr = pullRequestRepository.findByRepositoryIdAndPrNumber(repo.getId(), prNumber)
                    .orElseGet(PullRequest::new);
                githubService.populatePrFromJson(pr, repo, prNode);
                PullRequest savedPr = pullRequestRepository.save(pr);
                triggerAsyncReview(repo.getUser().getId(), savedPr.getId());
            }
            return "Webhook accepted. AI review queued for " + fullName + " PR #" + prNumber;
        } catch (Exception ex) {
            log.error("Failed processing GitHub webhook payload", ex);
            return "Webhook processing error: " + ex.getMessage();
        }
    }

    @Async
    protected void triggerAsyncReview(Long userId, Long pullRequestId) {
        try {
            reviewService.startReview(userId, pullRequestId, new StartReviewRequest(), "GITHUB_WEBHOOK");
        } catch (Exception ex) {
            log.error("Async webhook review failed for PR id={}", pullRequestId, ex);
        }
    }
}
