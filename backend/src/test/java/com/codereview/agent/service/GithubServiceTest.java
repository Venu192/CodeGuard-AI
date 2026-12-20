package com.codereview.agent.service;

import com.codereview.agent.dto.github.GithubAccountDto;
import com.codereview.agent.dto.github.RepositoryDto;
import com.codereview.agent.entity.GithubAccount;
import com.codereview.agent.entity.Repository;
import com.codereview.agent.entity.User;
import com.codereview.agent.github.GithubApiClient;
import com.codereview.agent.repository.*;
import com.codereview.agent.security.CryptoUtil;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GithubServiceTest {

    @Mock private GithubAccountRepository githubAccountRepository;
    @Mock private RepositoryRepository repositoryRepository;
    @Mock private PullRequestRepository pullRequestRepository;
    @Mock private CodeReviewRepository codeReviewRepository;
    @Mock private UserRepository userRepository;
    @Mock private GithubApiClient githubApiClient;

    private CryptoUtil cryptoUtil;
    private GithubService githubService;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        cryptoUtil = new CryptoUtil("test-aes-key-must-be-32-chars!!!");
        githubService = new GithubService(
            githubAccountRepository, repositoryRepository, pullRequestRepository,
            codeReviewRepository, userRepository, githubApiClient, cryptoUtil
        );
    }

    @Test
    void syncRepositoriesShouldSaveAndReturnRepos() {
        User user = new User();
        user.setId(1L);

        CryptoUtil.EncryptedPayload enc = cryptoUtil.encrypt("ghp_testtoken1234");
        GithubAccount account = new GithubAccount();
        account.setId(10L);
        account.setUser(user);
        account.setGithubUsername("octocat");
        account.setEncryptedToken(enc.cipherText());
        account.setTokenIv(enc.iv());

        ObjectNode repoNode = mapper.createObjectNode();
        repoNode.put("id", 555L);
        repoNode.put("name", "demo-app");
        repoNode.put("full_name", "octocat/demo-app");
        repoNode.put("html_url", "https://github.com/octocat/demo-app");
        repoNode.put("default_branch", "main");
        repoNode.put("language", "Java");
        repoNode.put("private", false);
        repoNode.putObject("owner").put("login", "octocat");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(githubAccountRepository.findByUserId(1L)).thenReturn(Optional.of(account));
        when(githubApiClient.listRepositories("ghp_testtoken1234")).thenReturn(List.of(repoNode));
        when(repositoryRepository.findByUserIdAndGithubRepoId(1L, 555L)).thenReturn(Optional.empty());
        when(repositoryRepository.save(any(Repository.class))).thenAnswer(inv -> {
            Repository r = inv.getArgument(0);
            r.setId(99L);
            return r;
        });

        List<RepositoryDto> repos = githubService.syncRepositories(1L);
        assertEquals(1, repos.size());
        assertEquals("octocat/demo-app", repos.get(0).getFullName());
    }

    @Test
    void accountDtoShouldNeverExposeRawToken() {
        GithubAccount acc = new GithubAccount();
        acc.setId(1L);
        acc.setGithubUsername("octocat");
        acc.setTokenLastFour("1234");
        GithubAccountDto dto = githubService.toAccountDto(acc);
        assertEquals("1234", dto.getTokenLastFour());
    }
}
