package com.codereview.agent.repository;

import com.codereview.agent.entity.GithubAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface GithubAccountRepository extends JpaRepository<GithubAccount, Long> {
    Optional<GithubAccount> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    void deleteByUserId(Long userId);
}
