package com.codereview.agent.service;

import com.codereview.agent.ai.AiOutputValidator;
import com.codereview.agent.ai.AiReviewClient;
import com.codereview.agent.dto.github.PrFileDto;
import com.codereview.agent.dto.github.PublishReviewRequest;
import com.codereview.agent.dto.github.PublishReviewResponse;
import com.codereview.agent.dto.review.AiIssuePayload;
import com.codereview.agent.dto.review.AiReviewResponse;
import com.codereview.agent.dto.review.CodeReviewDto;
import com.codereview.agent.dto.review.StartReviewRequest;
import com.codereview.agent.entity.*;
import com.codereview.agent.github.GithubApiClient;
import com.codereview.agent.integration.JavaStaticAnalyzer;
import com.codereview.agent.repository.CodeReviewRepository;
import com.codereview.agent.repository.PullRequestRepository;
import com.codereview.agent.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock private PullRequestRepository pullRequestRepository;
    @Mock private CodeReviewRepository codeReviewRepository;
    @Mock private UserRepository userRepository;
    @Mock private GithubService githubService;
    @Mock private GithubApiClient githubApiClient;
    @Mock private JavaStaticAnalyzer staticAnalyzer;
    @Mock private AiReviewClient aiReviewClient;
    @Mock private ReviewHistoryService reviewHistoryService;

    private ReviewService reviewService;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(
            pullRequestRepository, codeReviewRepository, userRepository,
            githubService, githubApiClient, staticAnalyzer,
            aiReviewClient, new AiOutputValidator(), reviewHistoryService
        );
    }

    @Test
    void startReviewShouldPersistValidatedIssuesAndCounts() {
        User user = new User();
        user.setId(1L);

        Repository repo = new Repository();
        repo.setId(10L);
        repo.setOwnerLogin("acme");
        repo.setName("service");
        repo.setFullName("acme/service");

        PullRequest pr = new PullRequest();
        pr.setId(20L);
        pr.setRepository(repo);
        pr.setPrNumber(7);
        pr.setTitle("Add user query");
        pr.setHeadSha("abc123");

        PrFileDto file = new PrFileDto();
        file.setFilename("src/UserDao.java");
        file.setPatch("@@ -1,2 +1,3 @@\n class UserDao {\n+ String q = \"SELECT * FROM users WHERE id=\" + id;\n }");

        AiIssuePayload issue = new AiIssuePayload();
        issue.setFileName("src/UserDao.java");
        issue.setLineNumber(2);
        issue.setTitle("SQL Injection");
        issue.setDescription("Unsanitized input concatenated into SQL query.");
        issue.setSeverity("CRITICAL");
        issue.setCategory("SQL_INJECTION");

        AiReviewResponse aiRes = new AiReviewResponse();
        aiRes.setModelUsed("claude-sonnet-4-5");
        aiRes.setDemoMode(false);
        aiRes.setOverallSummary("Found critical SQL injection.");
        aiRes.setIssues(List.of(issue));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(pullRequestRepository.findByIdAndRepositoryUserId(20L, 1L)).thenReturn(Optional.of(pr));
        when(codeReviewRepository.save(any(CodeReview.class))).thenAnswer(inv -> {
            CodeReview cr = inv.getArgument(0);
            if (cr.getId() == null) cr.setId(100L);
            return cr;
        });
        when(githubService.resolveToken(1L)).thenReturn("ghp_token");
        when(githubApiClient.getPullRequest("acme", "service", 7, "ghp_token")).thenReturn(mapper.createObjectNode());
        when(pullRequestRepository.save(any(PullRequest.class))).thenReturn(pr);
        when(githubApiClient.getPullRequestFiles("acme", "service", 7, "ghp_token")).thenReturn(List.of(file));
        when(staticAnalyzer.analyzeFiles(anyList())).thenReturn(List.of());
        when(aiReviewClient.runReview(any(), anyList(), anyList(), any(), eq(false))).thenReturn(aiRes);

        CodeReviewDto dto = reviewService.startReview(1L, 20L, new StartReviewRequest(), "MANUAL");
        assertEquals(ReviewStatus.COMPLETED, dto.getStatus());
        assertEquals(1, dto.getTotalIssues());
        assertEquals(1, dto.getCriticalCount());
        assertTrue(dto.getIssues().get(0).isLineVerified());
    }

    @Test
    void publishToGithubShouldPostReviewSummaryAndInlineComment() {
        User user = new User();
        user.setId(1L);

        Repository repo = new Repository();
        repo.setOwnerLogin("acme");
        repo.setName("service");
        repo.setFullName("acme/service");

        PullRequest pr = new PullRequest();
        pr.setRepository(repo);
        pr.setPrNumber(7);
        pr.setTitle("Add user query");
        pr.setHeadSha("abc123");

        ReviewIssue issue = new ReviewIssue();
        issue.setId(1L);
        issue.setFileName("src/UserDao.java");
        issue.setLineNumber(2);
        issue.setLineVerified(true);
        issue.setTitle("SQL Injection");
        issue.setDescription("Unsafe SQL concatenation");
        issue.setSeverity(IssueSeverity.CRITICAL);
        issue.setCategory(IssueCategory.SQL_INJECTION);
        issue.setWhyProblem("Allows data breach");
        issue.setRecommendedSolution("Use PreparedStatement");

        CodeReview review = new CodeReview();
        review.setId(100L);
        review.setUser(user);
        review.setPullRequest(pr);
        review.setStatus(ReviewStatus.COMPLETED);
        review.addIssue(issue);

        ObjectNode ghResponse = mapper.createObjectNode();
        ghResponse.put("id", 98765L);
        ghResponse.put("html_url", "https://github.com/acme/service/pull/7#pullrequestreview-98765");

        when(codeReviewRepository.findByIdAndUserId(100L, 1L)).thenReturn(Optional.of(review));
        when(githubService.resolveToken(1L)).thenReturn("ghp_token");
        when(githubApiClient.createPullRequestReview(eq("acme"), eq("service"), eq(7), eq("abc123"), anyString(), eq("COMMENT"), anyList(), eq("ghp_token")))
            .thenReturn(ghResponse);

        PublishReviewRequest req = new PublishReviewRequest();
        req.setIncludeInlineComments(true);
        PublishReviewResponse resp = reviewService.publishToGithub(1L, 100L, req);

        assertEquals(98765L, resp.getGithubReviewId());
        assertEquals(1, resp.getInlineCommentsPublished());
    }
}
