package com.codereview.agent.repository;

import com.codereview.agent.entity.CodeReview;
import com.codereview.agent.entity.ReviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface CodeReviewRepository extends JpaRepository<CodeReview, Long> {
    List<CodeReview> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<CodeReview> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);
    List<CodeReview> findByPullRequestIdAndUserIdOrderByCreatedAtDesc(Long pullRequestId, Long userId);
    Optional<CodeReview> findByIdAndUserId(Long id, Long userId);
    long countByUserIdAndStatus(Long userId, ReviewStatus status);

    @Query("SELECT COALESCE(SUM(r.totalIssues), 0) FROM CodeReview r WHERE r.user.id = :userId AND r.status = 'COMPLETED'")
    long sumTotalIssuesByUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(r.criticalCount), 0) FROM CodeReview r WHERE r.user.id = :userId AND r.status = 'COMPLETED'")
    long sumCriticalByUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(r.highCount), 0) FROM CodeReview r WHERE r.user.id = :userId AND r.status = 'COMPLETED'")
    long sumHighByUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(r.mediumCount), 0) FROM CodeReview r WHERE r.user.id = :userId AND r.status = 'COMPLETED'")
    long sumMediumByUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(r.lowCount), 0) FROM CodeReview r WHERE r.user.id = :userId AND r.status = 'COMPLETED'")
    long sumLowByUserId(@Param("userId") Long userId);
}
