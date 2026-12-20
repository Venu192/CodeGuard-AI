package com.codereview.agent.controller;

import com.codereview.agent.dto.common.ApiResponse;
import com.codereview.agent.dto.review.ReviewHistoryDto;
import com.codereview.agent.security.UserPrincipal;
import com.codereview.agent.service.ReviewHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/history")
public class ReviewHistoryController {

    private final ReviewHistoryService reviewHistoryService;

    public ReviewHistoryController(ReviewHistoryService reviewHistoryService) {
        this.reviewHistoryService = reviewHistoryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ReviewHistoryDto>>> listHistory(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(reviewHistoryService.getUserHistory(principal.getId())));
    }
}
