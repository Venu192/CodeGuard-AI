package com.codereview.agent.controller;

import com.codereview.agent.dto.common.ApiResponse;
import com.codereview.agent.dto.github.PublishReviewRequest;
import com.codereview.agent.dto.github.PublishReviewResponse;
import com.codereview.agent.dto.review.CodeReviewDto;
import com.codereview.agent.dto.review.StartReviewRequest;
import com.codereview.agent.security.UserPrincipal;
import com.codereview.agent.service.ReviewService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/pull-requests/{prId}/start")
    public ResponseEntity<ApiResponse<CodeReviewDto>> startReview(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long prId,
            @RequestBody(required = false) StartReviewRequest request) {
        CodeReviewDto result = reviewService.startReview(principal.getId(), prId, request, "MANUAL");
        return ResponseEntity.ok(ApiResponse.ok("AI code review completed", result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CodeReviewDto>>> listReviews(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(reviewService.listUserReviews(principal.getId())));
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<CodeReviewDto>> getReview(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long reviewId) {
        return ResponseEntity.ok(ApiResponse.ok(reviewService.getReview(principal.getId(), reviewId)));
    }

    @PostMapping("/{reviewId}/publish")
    public ResponseEntity<ApiResponse<PublishReviewResponse>> publishReview(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long reviewId,
            @RequestBody(required = false) PublishReviewRequest request) {
        PublishReviewRequest effective = request != null ? request : new PublishReviewRequest();
        return ResponseEntity.ok(ApiResponse.ok("Review published to GitHub", reviewService.publishToGithub(principal.getId(), reviewId, effective)));
    }

    @GetMapping("/{reviewId}/export")
    public ResponseEntity<String> exportMarkdown(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long reviewId) {
        String markdown = reviewService.exportMarkdown(principal.getId(), reviewId);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=code-review-" + reviewId + ".md")
            .contentType(MediaType.TEXT_MARKDOWN)
            .body(markdown);
    }
}
