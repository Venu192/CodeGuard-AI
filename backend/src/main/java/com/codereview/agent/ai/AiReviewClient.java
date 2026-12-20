package com.codereview.agent.ai;

import com.codereview.agent.dto.github.PrFileDto;
import com.codereview.agent.dto.review.AiIssuePayload;
import com.codereview.agent.dto.review.AiReviewResponse;
import com.codereview.agent.entity.PullRequest;
import com.codereview.agent.exception.AiReviewException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AiReviewClient {

    private static final Logger log = LoggerFactory.getLogger(AiReviewClient.class);

    private final ChatClient chatClient;
    private final PromptBuilder promptBuilder;
    private final ObjectMapper objectMapper;

    @Value("${spring.ai.anthropic.api-key:not-configured}")
    private String anthropicApiKey;

    @Value("${spring.ai.anthropic.chat.options.model:claude-sonnet-4-5}")
    private String modelName;

    @Value("${app.ai.demo-fallback:true}")
    private boolean demoFallbackEnabled;

    @Value("${app.ai.max-patch-chars:12000}")
    private int maxPatchChars;

    public AiReviewClient(ChatClient chatClient, PromptBuilder promptBuilder, ObjectMapper objectMapper) {
        this.chatClient = chatClient;
        this.promptBuilder = promptBuilder;
        this.objectMapper = objectMapper;
    }

    public boolean isAnthropicConfigured() {
        return anthropicApiKey != null
            && !anthropicApiKey.isBlank()
            && !anthropicApiKey.equals("not-configured");
    }

    public String getModelName() {
        return modelName;
    }

    public AiReviewResponse runReview(PullRequest pr,
                                      List<PrFileDto> files,
                                      List<AiIssuePayload> staticFindings,
                                      String customInstructions,
                                      boolean forceDemoMode) {
        if (forceDemoMode || !isAnthropicConfigured()) {
            if (!forceDemoMode && !demoFallbackEnabled) {
                throw new AiReviewException(
                    "ANTHROPIC_API_KEY is not configured. Set ANTHROPIC_API_KEY in the root .env file or enable AI_DEMO_FALLBACK=true."
                );
            }
            log.info("Running PR #{} review in DEMO/STATIC mode (Anthropic key configured: {})", pr.getPrNumber(), isAnthropicConfigured());
            return buildDemoModeResponse(pr, files, staticFindings);
        }

        String prompt = promptBuilder.buildReviewPrompt(pr, files, staticFindings, customInstructions, maxPatchChars);
        try {
            String rawContent = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

            if (rawContent == null || rawContent.isBlank()) {
                throw new AiReviewException("Anthropic returned an empty response.");
            }

            String cleanedJson = stripMarkdownFences(rawContent);
            AiReviewResponse parsed = objectMapper.readValue(cleanedJson, AiReviewResponse.class);
            parsed.setModelUsed(modelName);
            parsed.setDemoMode(false);
            return parsed;
        } catch (AiReviewException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Failed to call Anthropic or parse structured response for PR #{}", pr.getPrNumber(), ex);
            if (demoFallbackEnabled) {
                log.warn("Falling back to static/demo review response after AI error.");
                AiReviewResponse fallback = buildDemoModeResponse(pr, files, staticFindings);
                fallback.setOverallSummary("[Fallback Mode - Anthropic call failed] " + fallback.getOverallSummary());
                return fallback;
            }
            throw new AiReviewException("AI code review failed: " + ex.getMessage(), ex);
        }
    }

    private AiReviewResponse buildDemoModeResponse(PullRequest pr, List<PrFileDto> files, List<AiIssuePayload> staticFindings) {
        AiReviewResponse response = new AiReviewResponse();
        response.setDemoMode(true);
        response.setModelUsed("static-analyzer-demo");

        if (staticFindings != null && !staticFindings.isEmpty()) {
            response.setIssues(staticFindings);
            response.setOverallSummary(
                "DEMO/STATIC ANALYSIS MODE (ANTHROPIC_API_KEY not configured): Analyzed " + files.size() +
                " changed file(s) in PR #" + pr.getPrNumber() + " using deterministic static/security rules and found " +
                staticFindings.size() + " issue(s). Configure ANTHROPIC_API_KEY to enable Claude-powered reviews."
            );
        } else {
            response.setIssues(List.of());
            response.setOverallSummary(
                "DEMO/STATIC ANALYSIS MODE (ANTHROPIC_API_KEY not configured): Scanned " + files.size() +
                " changed file(s) in PR #" + pr.getPrNumber() + " with deterministic rules and detected no obvious pattern violations. " +
                "Configure ANTHROPIC_API_KEY for full semantic, logic, and architectural AI code review."
            );
        }
        return response;
    }

    private String stripMarkdownFences(String raw) {
        String trimmed = raw.trim();
        if (trimmed.startsWith("```json")) {
            trimmed = trimmed.substring(7);
        } else if (trimmed.startsWith("```")) {
            trimmed = trimmed.substring(3);
        }
        if (trimmed.endsWith("```")) {
            trimmed = trimmed.substring(0, trimmed.length() - 3);
        }
        return trimmed.trim();
    }
}
