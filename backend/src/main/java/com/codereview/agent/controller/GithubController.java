package com.codereview.agent.controller;

import com.codereview.agent.dto.common.ApiResponse;
import com.codereview.agent.dto.github.*;
import com.codereview.agent.security.UserPrincipal;
import com.codereview.agent.service.GithubService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/github")
public class GithubController {

    private final GithubService githubService;

    public GithubController(GithubService githubService) {
        this.githubService = githubService;
    }

    @PostMapping("/connect")
    public ResponseEntity<ApiResponse<GithubAccountDto>> connect(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ConnectGithubRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("GitHub account connected", githubService.connectAccount(principal.getId(), request)));
    }

    @GetMapping("/account")
    public ResponseEntity<ApiResponse<GithubAccountDto>> getAccount(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(githubService.getAccount(principal.getId()).orElse(null)));
    }

    @DeleteMapping("/account")
    public ResponseEntity<ApiResponse<Void>> disconnect(@AuthenticationPrincipal UserPrincipal principal) {
        githubService.disconnectAccount(principal.getId());
        return ResponseEntity.ok(ApiResponse.message("GitHub account disconnected"));
    }

    @PostMapping("/repositories/sync")
    public ResponseEntity<ApiResponse<List<RepositoryDto>>> syncRepositories(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok("Repositories synced", githubService.syncRepositories(principal.getId())));
    }

    @GetMapping("/repositories")
    public ResponseEntity<ApiResponse<List<RepositoryDto>>> listRepositories(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(githubService.listUserRepositories(principal.getId())));
    }

    @GetMapping("/repositories/{repoId}")
    public ResponseEntity<ApiResponse<RepositoryDto>> getRepository(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long repoId) {
        return ResponseEntity.ok(ApiResponse.ok(githubService.getRepository(principal.getId(), repoId)));
    }

    @GetMapping("/repositories/{repoId}/branches")
    public ResponseEntity<ApiResponse<List<BranchDto>>> getBranches(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long repoId) {
        return ResponseEntity.ok(ApiResponse.ok(githubService.getBranches(principal.getId(), repoId)));
    }

    @PostMapping("/repositories/{repoId}/pulls/sync")
    public ResponseEntity<ApiResponse<List<PullRequestDto>>> syncPullRequests(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long repoId,
            @RequestParam(defaultValue = "open") String state) {
        return ResponseEntity.ok(ApiResponse.ok("Pull requests synced", githubService.syncPullRequests(principal.getId(), repoId, state)));
    }

    @GetMapping("/repositories/{repoId}/pulls")
    public ResponseEntity<ApiResponse<List<PullRequestDto>>> listRepoPullRequests(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long repoId) {
        return ResponseEntity.ok(ApiResponse.ok(githubService.listPullRequestsForRepo(principal.getId(), repoId)));
    }

    @GetMapping("/pulls")
    public ResponseEntity<ApiResponse<List<PullRequestDto>>> listAllPullRequests(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(githubService.listPullRequestsForUser(principal.getId())));
    }

    @GetMapping("/pulls/{prId}")
    public ResponseEntity<ApiResponse<PullRequestDto>> getPullRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long prId) {
        return ResponseEntity.ok(ApiResponse.ok(githubService.getPullRequestDetails(principal.getId(), prId)));
    }

    @GetMapping("/pulls/{prId}/files")
    public ResponseEntity<ApiResponse<List<PrFileDto>>> getPullRequestFiles(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long prId) {
        return ResponseEntity.ok(ApiResponse.ok(githubService.getPullRequestFiles(principal.getId(), prId)));
    }
}
