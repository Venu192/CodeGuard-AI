package com.codereview.agent.repository;

import com.codereview.agent.entity.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RepositoryRepository extends JpaRepository<Repository, Long> {
    List<Repository> findByUserIdOrderByUpdatedAtDesc(Long userId);
    Optional<Repository> findByIdAndUserId(Long id, Long userId);
    Optional<Repository> findByUserIdAndGithubRepoId(Long userId, Long githubRepoId);
    List<Repository> findByFullNameIgnoreCase(String fullName);
    long countByUserId(Long userId);
}
