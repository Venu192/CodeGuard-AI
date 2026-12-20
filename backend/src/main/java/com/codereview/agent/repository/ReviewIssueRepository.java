package com.codereview.agent.repository;

import com.codereview.agent.entity.IssueSeverity;
import com.codereview.agent.entity.ReviewIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewIssueRepository extends JpaRepository<ReviewIssue, Long> {
    List<ReviewIssue> findByCodeReviewIdOrderByIdAsc(Long codeReviewId);
    List<ReviewIssue> findByCodeReviewIdAndSeverityOrderByIdAsc(Long codeReviewId, IssueSeverity severity);
}
