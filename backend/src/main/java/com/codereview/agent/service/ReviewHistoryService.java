package com.codereview.agent.service;

import com.codereview.agent.dto.review.ReviewHistoryDto;
import com.codereview.agent.entity.CodeReview;
import com.codereview.agent.entity.ReviewHistory;
import com.codereview.agent.entity.User;
import com.codereview.agent.repository.ReviewHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewHistoryService {

    private final ReviewHistoryRepository reviewHistoryRepository;

    public ReviewHistoryService(ReviewHistoryRepository reviewHistoryRepository) {
        this.reviewHistoryRepository = reviewHistoryRepository;
    }

    @Transactional
    public void record(User user, CodeReview review, String repoName, Integer prNumber, String prTitle,
                       String action, String status, int totalIssues, String details) {
        ReviewHistory history = new ReviewHistory();
        history.setUser(user);
        history.setCodeReview(review);
        history.setRepositoryName(repoName);
        history.setPrNumber(prNumber);
        history.setPrTitle(prTitle);
        history.setAction(action);
        history.setStatus(status);
        history.setTotalIssues(totalIssues);
        history.setDetails(details);
        reviewHistoryRepository.save(history);
    }

    @Transactional(readOnly = true)
    public List<ReviewHistoryDto> getUserHistory(Long userId) {
        return reviewHistoryRepository.findTop50ByUserIdOrderByCreatedAtDesc(userId)
            .stream()
            .map(this::toDto)
            .toList();
    }

    private ReviewHistoryDto toDto(ReviewHistory h) {
        ReviewHistoryDto dto = new ReviewHistoryDto();
        dto.setId(h.getId());
        dto.setCodeReviewId(h.getCodeReview() != null ? h.getCodeReview().getId() : null);
        dto.setRepositoryName(h.getRepositoryName());
        dto.setPrNumber(h.getPrNumber());
        dto.setPrTitle(h.getPrTitle());
        dto.setAction(h.getAction());
        dto.setStatus(h.getStatus());
        dto.setTotalIssues(h.getTotalIssues());
        dto.setDetails(h.getDetails());
        dto.setCreatedAt(h.getCreatedAt());
        return dto;
    }
}
