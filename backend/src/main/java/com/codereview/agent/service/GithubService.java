package com.codereview.agent.service;

import com.codereview.agent.dto.github.*;
import com.codereview.agent.entity.*;
import com.codereview.agent.exception.BadRequestException;
import com.codereview.agent.exception.ResourceNotFoundException;
import com.codereview.agent.github.GithubApiClient;
import com.codereview.agent.repository.*;
import com.codereview.agent.security.CryptoUtil;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class GithubService {

    private final GithubAccountRepository githubAccountRepository;
    private final RepositoryRepository repositoryRepository;
    private final PullRequestRepository pullRequestRepository;
    private final CodeReviewRepository codeReviewRepository;
    private final UserRepository userRepository;
    private final GithubApiClient githubApiClient;
    private final CryptoUtil cryptoUtil;

    @Value("${app.github.default-token:}")
    private String defaultGithubToken;

    public GithubService(GithubAccountRepository githubAccountRepository,
                         RepositoryRepository repositoryRepository,
                         PullRequestRepository pullRequestRepository,
                         CodeReviewRepository codeReviewRepository,
                         UserRepository userRepository,
                         GithubApiClient githubApiClient,
                         CryptoUtil cryptoUtil) {
        this.githubAccountRepository = githubAccountRepository;
        this.repositoryRepository = repositoryRepository;
        this.pullRequestRepository = pullRequestRepository;
        this.codeReviewRepository = codeReviewRepository;
        this.userRepository = userRepository;
        this.githubApiClient = githubApiClient;
        this.cryptoUtil = cryptoUtil;
    }

    @Transactional
    public GithubAccountDto connectAccount(Long userId, ConnectGithubRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        String token = request.getAccessToken().trim();
        JsonNode ghUser = githubApiClient.getAuthenticatedUser(token);

        CryptoUtil.EncryptedPayload encrypted = cryptoUtil.encrypt(token);

        GithubAccount account = githubAccountRepository.findByUserId(userId)
            .orElseGet(GithubAccount::new);
        account.setUser(user);
        account.setGithubUserId(ghUser.path("id").asLong());
        account.setGithubUsername(ghUser.path("login").asText());
        account.setDisplayName(ghUser.path("name").asText(ghUser.path("login").asText()));
        account.setAvatarUrl(ghUser.path("avatar_url").asText(null));
        account.setEncryptedToken(encrypted.cipherText());
        account.setTokenIv(encrypted.iv());
        account.setTokenLastFour(CryptoUtil.maskLastFour(token));
        if (request.getWebhookSecret() != null && !request.getWebhookSecret().isBlank()) {
            CryptoUtil.EncryptedPayload secretEnc = cryptoUtil.encrypt(request.getWebhookSecret().trim());
            account.setWebhookSecretEnc(secretEnc.iv() + ":" + secretEnc.cipherText());
        }
        account.setConnectedAt(Instant.now());

        GithubAccount saved = githubAccountRepository.save(account);
        return toAccountDto(saved);
    }

    @Transactional(readOnly = true)
    public Optional<GithubAccountDto> getAccount(Long userId) {
        return githubAccountRepository.findByUserId(userId).map(this::toAccountDto);
    }

    @Transactional
    public void disconnectAccount(Long userId) {
        githubAccountRepository.deleteByUserId(userId);
    }

    public String resolveToken(Long userId) {
        Optional<GithubAccount> accOpt = githubAccountRepository.findByUserId(userId);
        if (accOpt.isPresent()) {
            GithubAccount acc = accOpt.get();
            return cryptoUtil.decrypt(acc.getEncryptedToken(), acc.getTokenIv());
        }
        if (defaultGithubToken != null && !defaultGithubToken.isBlank()) {
            return defaultGithubToken;
        }
        throw new BadRequestException("No GitHub account connected. Please connect your GitHub token first.");
    }

    @Transactional
    public List<RepositoryDto> syncRepositories(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        GithubAccount account = githubAccountRepository.findByUserId(userId).orElse(null);
        String token = resolveToken(userId);

        List<JsonNode> remoteRepos = githubApiClient.listRepositories(token);
        List<RepositoryDto> results = new ArrayList<>();
        for (JsonNode node : remoteRepos) {
            Long githubRepoId = node.path("id").asLong();
            Repository repo = repositoryRepository.findByUserIdAndGithubRepoId(userId, githubRepoId)
                .orElseGet(Repository::new);
            repo.setUser(user);
            repo.setGithubAccount(account);
            repo.setGithubRepoId(githubRepoId);
            repo.setName(node.path("name").asText());
            repo.setFullName(node.path("full_name").asText());
            repo.setOwnerLogin(node.path("owner").path("login").asText());
            repo.setDescription(node.hasNonNull("description") ? node.get("description").asText() : null);
            repo.setHtmlUrl(node.path("html_url").asText());
            repo.setDefaultBranch(node.path("default_branch").asText("main"));
            repo.setPrimaryLanguage(node.hasNonNull("language") ? node.get("language").asText() : null);
            repo.setPrivate(node.path("private").asBoolean(false));
            repo.setStarsCount(node.path("stargazers_count").asInt(0));
            repo.setOpenIssuesCount(node.path("open_issues_count").asInt(0));
            repo.setLastSyncedAt(Instant.now());

            results.add(toRepositoryDto(repositoryRepository.save(repo)));
        }
        return results;
    }

    @Transactional(readOnly = true)
    public List<RepositoryDto> listUserRepositories(Long userId) {
        return repositoryRepository.findByUserIdOrderByUpdatedAtDesc(userId)
            .stream()
            .map(this::toRepositoryDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public RepositoryDto getRepository(Long userId, Long repoId) {
        Repository repo = repositoryRepository.findByIdAndUserId(repoId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Repository not found."));
        return toRepositoryDto(repo);
    }

    @Transactional(readOnly = true)
    public List<BranchDto> getBranches(Long userId, Long repoId) {
        Repository repo = repositoryRepository.findByIdAndUserId(repoId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Repository not found."));
        String token = resolveToken(userId);
        return githubApiClient.listBranches(repo.getOwnerLogin(), repo.getName(), token);
    }

    @Transactional
    public List<PullRequestDto> syncPullRequests(Long userId, Long repoId, String state) {
        Repository repo = repositoryRepository.findByIdAndUserId(repoId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Repository not found."));
        String token = resolveToken(userId);

        List<JsonNode> remotePrs = githubApiClient.listPullRequests(repo.getOwnerLogin(), repo.getName(), state, token);
        List<PullRequestDto> results = new ArrayList<>();
        for (JsonNode node : remotePrs) {
            int prNumber = node.path("number").asInt();
            PullRequest pr = pullRequestRepository.findByRepositoryIdAndPrNumber(repo.getId(), prNumber)
                .orElseGet(PullRequest::new);
            populatePrFromJson(pr, repo, node);
            PullRequest saved = pullRequestRepository.save(pr);
            results.add(toPullRequestDto(saved, userId));
        }
        return results;
    }

    @Transactional(readOnly = true)
    public List<PullRequestDto> listPullRequestsForUser(Long userId) {
        return pullRequestRepository.findByRepositoryUserIdOrderByUpdatedAtDesc(userId)
            .stream()
            .map(pr -> toPullRequestDto(pr, userId))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PullRequestDto> listPullRequestsForRepo(Long userId, Long repoId) {
        repositoryRepository.findByIdAndUserId(repoId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Repository not found."));
        return pullRequestRepository.findByRepositoryIdOrderByUpdatedAtDesc(repoId)
            .stream()
            .map(pr -> toPullRequestDto(pr, userId))
            .toList();
    }

    @Transactional
    public PullRequestDto getPullRequestDetails(Long userId, Long prId) {
        PullRequest pr = pullRequestRepository.findByIdAndRepositoryUserId(prId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Pull Request not found."));
        // Refresh PR metadata from GitHub if token available
        try {
            String token = resolveToken(userId);
            JsonNode remote = githubApiClient.getPullRequest(
                pr.getRepository().getOwnerLogin(),
                pr.getRepository().getName(),
                pr.getPrNumber(),
                token
            );
            populatePrFromJson(pr, pr.getRepository(), remote);
            pr = pullRequestRepository.save(pr);
        } catch (Exception ignored) {
            // Retain cached DB snapshot if offline or rate-limited
        }
        return toPullRequestDto(pr, userId);
    }

    @Transactional(readOnly = true)
    public List<PrFileDto> getPullRequestFiles(Long userId, Long prId) {
        PullRequest pr = pullRequestRepository.findByIdAndRepositoryUserId(prId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Pull Request not found."));
        String token = resolveToken(userId);
        return githubApiClient.getPullRequestFiles(
            pr.getRepository().getOwnerLogin(),
            pr.getRepository().getName(),
            pr.getPrNumber(),
            token
        );
    }

    public void populatePrFromJson(PullRequest pr, Repository repo, JsonNode node) {
        pr.setRepository(repo);
        pr.setPrNumber(node.path("number").asInt());
        pr.setGithubPrId(node.path("id").asLong());
        pr.setTitle(node.path("title").asText());
        pr.setBody(node.hasNonNull("body") ? node.get("body").asText() : null);
        pr.setState(node.path("state").asText("open"));
        pr.setAuthorLogin(node.path("user").path("login").asText(null));
        pr.setAuthorAvatar(node.path("user").path("avatar_url").asText(null));
        pr.setHeadBranch(node.path("head").path("ref").asText(null));
        pr.setHeadSha(node.path("head").path("sha").asText(null));
        pr.setBaseBranch(node.path("base").path("ref").asText(null));
        pr.setHtmlUrl(node.path("html_url").asText(null));
        pr.setAdditions(node.path("additions").asInt(pr.getAdditions()));
        pr.setDeletions(node.path("deletions").asInt(pr.getDeletions()));
        pr.setChangedFiles(node.path("changed_files").asInt(pr.getChangedFiles()));
        pr.setLastSyncedAt(Instant.now());
    }

    public GithubAccountDto toAccountDto(GithubAccount acc) {
        GithubAccountDto dto = new GithubAccountDto();
        dto.setId(acc.getId());
        dto.setGithubUserId(acc.getGithubUserId());
        dto.setGithubUsername(acc.getGithubUsername());
        dto.setDisplayName(acc.getDisplayName());
        dto.setAvatarUrl(acc.getAvatarUrl());
        dto.setTokenLastFour(acc.getTokenLastFour());
        dto.setWebhookSecretConfigured(acc.getWebhookSecretEnc() != null && !acc.getWebhookSecretEnc().isBlank());
        dto.setConnectedAt(acc.getConnectedAt());
        return dto;
    }

    public RepositoryDto toRepositoryDto(Repository r) {
        RepositoryDto dto = new RepositoryDto();
        dto.setId(r.getId());
        dto.setGithubRepoId(r.getGithubRepoId());
        dto.setName(r.getName());
        dto.setFullName(r.getFullName());
        dto.setOwnerLogin(r.getOwnerLogin());
        dto.setDescription(r.getDescription());
        dto.setHtmlUrl(r.getHtmlUrl());
        dto.setDefaultBranch(r.getDefaultBranch());
        dto.setPrimaryLanguage(r.getPrimaryLanguage());
        dto.setPrivate(r.isPrivate());
        dto.setWebhookEnabled(r.isWebhookEnabled());
        dto.setStarsCount(r.getStarsCount());
        dto.setOpenIssuesCount(r.getOpenIssuesCount());
        dto.setLastSyncedAt(r.getLastSyncedAt());
        return dto;
    }

    public PullRequestDto toPullRequestDto(PullRequest pr, Long userId) {
        PullRequestDto dto = new PullRequestDto();
        dto.setId(pr.getId());
        dto.setRepositoryId(pr.getRepository().getId());
        dto.setRepositoryFullName(pr.getRepository().getFullName());
        dto.setPrNumber(pr.getPrNumber());
        dto.setGithubPrId(pr.getGithubPrId());
        dto.setTitle(pr.getTitle());
        dto.setBody(pr.getBody());
        dto.setState(pr.getState());
        dto.setAuthorLogin(pr.getAuthorLogin());
        dto.setAuthorAvatar(pr.getAuthorAvatar());
        dto.setHeadBranch(pr.getHeadBranch());
        dto.setHeadSha(pr.getHeadSha());
        dto.setBaseBranch(pr.getBaseBranch());
        dto.setHtmlUrl(pr.getHtmlUrl());
        dto.setAdditions(pr.getAdditions());
        dto.setDeletions(pr.getDeletions());
        dto.setChangedFiles(pr.getChangedFiles());
        dto.setLastSyncedAt(pr.getLastSyncedAt());
        dto.setUpdatedAt(pr.getUpdatedAt());

        List<CodeReview> reviews = codeReviewRepository.findByPullRequestIdAndUserIdOrderByCreatedAtDesc(pr.getId(), userId);
        if (!reviews.isEmpty()) {
            dto.setLatestReviewId(reviews.get(0).getId());
            dto.setLatestReviewStatus(reviews.get(0).getStatus().name());
        }
        return dto;
    }
}
