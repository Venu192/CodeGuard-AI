package com.codereview.agent.repository;

import com.codereview.agent.entity.PullRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PullRequestRepository extends JpaRepository<PullRequest, Long> {
    List<PullRequest> findByRepositoryIdOrderByUpdatedAtDesc(Long repositoryId);
    List<PullRequest> findByRepositoryUserIdOrderByUpdatedAtDesc(Long userId);
    Optional<PullRequest> findByRepositoryIdAndPrNumber(Long repositoryId, Integer prNumber);
    Optional<PullRequest> findByIdAndRepositoryUserId(Long id, Long userId);
    long countByRepositoryUserId(Long userId);
}
