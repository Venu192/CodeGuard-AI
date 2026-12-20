package com.codereview.agent.repository;

import com.codereview.agent.entity.ReviewHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewHistoryRepository extends JpaRepository<ReviewHistory, Long> {
    List<ReviewHistory> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<ReviewHistory> findTop50ByUserIdOrderByCreatedAtDesc(Long userId);
}
