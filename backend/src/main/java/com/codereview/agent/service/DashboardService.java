package com.codereview.agent.service;

import com.codereview.agent.dto.dashboard.ActivityPointDto;
import com.codereview.agent.dto.dashboard.DashboardStatsDto;
import com.codereview.agent.entity.CodeReview;
import com.codereview.agent.entity.GithubAccount;
import com.codereview.agent.entity.ReviewStatus;
import com.codereview.agent.repository.CodeReviewRepository;
import com.codereview.agent.repository.GithubAccountRepository;
import com.codereview.agent.repository.RepositoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DashboardService {

    private final RepositoryRepository repositoryRepository;
    private final CodeReviewRepository codeReviewRepository;
    private final GithubAccountRepository githubAccountRepository;
    private final ReviewService reviewService;

    public DashboardService(RepositoryRepository repositoryRepository,
                            CodeReviewRepository codeReviewRepository,
                            GithubAccountRepository githubAccountRepository,
                            ReviewService reviewService) {
        this.repositoryRepository = repositoryRepository;
        this.codeReviewRepository = codeReviewRepository;
        this.githubAccountRepository = githubAccountRepository;
        this.reviewService = reviewService;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getStats(Long userId) {
        DashboardStatsDto stats = new DashboardStatsDto();
        stats.setTotalRepositories(repositoryRepository.countByUserId(userId));
        stats.setTotalPullRequestsReviewed(codeReviewRepository.countByUserIdAndStatus(userId, ReviewStatus.COMPLETED));
        stats.setTotalIssuesDetected(codeReviewRepository.sumTotalIssuesByUserId(userId));
        stats.setCriticalIssues(codeReviewRepository.sumCriticalByUserId(userId));
        stats.setHighIssues(codeReviewRepository.sumHighByUserId(userId));
        stats.setMediumIssues(codeReviewRepository.sumMediumByUserId(userId));
        stats.setLowIssues(codeReviewRepository.sumLowByUserId(userId));

        Optional<GithubAccount> gh = githubAccountRepository.findByUserId(userId);
        stats.setGithubConnected(gh.isPresent());
        gh.ifPresent(acc -> stats.setGithubUsername(acc.getGithubUsername()));

        List<CodeReview> recent = codeReviewRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId);
        stats.setRecentReviews(recent.stream().map(r -> reviewService.toDto(r, false)).toList());

        List<CodeReview> allReviews = codeReviewRepository.findByUserIdOrderByCreatedAtDesc(userId);
        stats.setActivityChart(buildLast14DaysChart(allReviews));
        return stats;
    }

    private List<ActivityPointDto> buildLast14DaysChart(List<CodeReview> reviews) {
        Map<LocalDate, int[]> daily = new LinkedHashMap<>();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        for (int i = 13; i >= 0; i--) {
            daily.put(today.minusDays(i), new int[]{0, 0});
        }
        for (CodeReview r : reviews) {
            if (r.getCreatedAt() == null) continue;
            LocalDate day = r.getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate();
            if (daily.containsKey(day)) {
                int[] counts = daily.get(day);
                counts[0] += 1;
                counts[1] += r.getTotalIssues();
            }
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d");
        List<ActivityPointDto> points = new ArrayList<>();
        daily.forEach((date, counts) ->
            points.add(new ActivityPointDto(date.format(fmt), counts[0], counts[1]))
        );
        return points;
    }
}
