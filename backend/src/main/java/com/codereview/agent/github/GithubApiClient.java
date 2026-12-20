package com.codereview.agent.github;

import com.codereview.agent.dto.github.BranchDto;
import com.codereview.agent.dto.github.PrFileDto;
import com.codereview.agent.exception.GithubIntegrationException;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.*;

@Component
public class GithubApiClient {

    private static final Logger log = LoggerFactory.getLogger(GithubApiClient.class);

    private final RestClient githubRestClient;

    public GithubApiClient(RestClient githubRestClient) {
        this.githubRestClient = githubRestClient;
    }

    public JsonNode getAuthenticatedUser(String token) {
        return getJson("/user", token);
    }

    public List<JsonNode> listRepositories(String token) {
        JsonNode root = getJson("/user/repos?per_page=100&sort=updated&affiliation=owner,collaborator,organization_member", token);
        List<JsonNode> repos = new ArrayList<>();
        if (root != null && root.isArray()) {
            root.forEach(repos::add);
        }
        return repos;
    }

    public List<BranchDto> listBranches(String owner, String repo, String token) {
        JsonNode root = getJson("/repos/" + owner + "/" + repo + "/branches?per_page=100", token);
        List<BranchDto> branches = new ArrayList<>();
        if (root != null && root.isArray()) {
            for (JsonNode node : root) {
                String name = node.path("name").asText();
                String sha = node.path("commit").path("sha").asText("");
                boolean isProtected = node.path("protected").asBoolean(false);
                branches.add(new BranchDto(name, sha, isProtected));
            }
        }
        return branches;
    }

    public List<JsonNode> listPullRequests(String owner, String repo, String state, String token) {
        String safeState = (state == null || state.isBlank()) ? "open" : state;
        JsonNode root = getJson("/repos/" + owner + "/" + repo + "/pulls?state=" + safeState + "&per_page=50", token);
        List<JsonNode> prs = new ArrayList<>();
        if (root != null && root.isArray()) {
            root.forEach(prs::add);
        }
        return prs;
    }

    public JsonNode getPullRequest(String owner, String repo, int prNumber, String token) {
        return getJson("/repos/" + owner + "/" + repo + "/pulls/" + prNumber, token);
    }

    public List<PrFileDto> getPullRequestFiles(String owner, String repo, int prNumber, String token) {
        JsonNode root = getJson("/repos/" + owner + "/" + repo + "/pulls/" + prNumber + "/files?per_page=100", token);
        List<PrFileDto> files = new ArrayList<>();
        if (root != null && root.isArray()) {
            for (JsonNode node : root) {
                PrFileDto dto = new PrFileDto();
                dto.setFilename(node.path("filename").asText());
                dto.setStatus(node.path("status").asText("modified"));
                dto.setAdditions(node.path("additions").asInt(0));
                dto.setDeletions(node.path("deletions").asInt(0));
                dto.setChanges(node.path("changes").asInt(0));
                dto.setPatch(node.hasNonNull("patch") ? node.get("patch").asText() : null);
                dto.setRawUrl(node.hasNonNull("raw_url") ? node.get("raw_url").asText() : null);
                files.add(dto);
            }
        }
        return files;
    }

    public JsonNode createPullRequestReview(String owner,
                                            String repo,
                                            int prNumber,
                                            String commitId,
                                            String body,
                                            String event,
                                            List<Map<String, Object>> comments,
                                            String token) {
        Map<String, Object> payload = new LinkedHashMap<>();
        if (commitId != null && !commitId.isBlank()) {
            payload.put("commit_id", commitId);
        }
        payload.put("body", body);
        payload.put("event", (event == null || event.isBlank()) ? "COMMENT" : event.toUpperCase());
        if (comments != null && !comments.isEmpty()) {
            payload.put("comments", comments);
        }

        try {
            return githubRestClient.post()
                .uri("/repos/{owner}/{repo}/pulls/{pr}/reviews", owner, repo, prNumber)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, res) -> {
                    int code = res.getStatusCode().value();
                    String msg = switch (code) {
                        case 401 -> "GitHub token is invalid or expired.";
                        case 403 -> "GitHub API forbidden: check token scopes (repo / pull_requests write permission required).";
                        case 404 -> "GitHub repository or Pull Request not found.";
                        case 422 -> "GitHub rejected inline review comment positions (diff may have changed). Try publishing summary only.";
                        default -> "GitHub API returned HTTP " + code;
                    };
                    throw new GithubIntegrationException(msg, code);
                })
                .body(JsonNode.class);
        } catch (GithubIntegrationException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Failed publishing PR review to {}/{} #{}", owner, repo, prNumber, ex);
            throw new GithubIntegrationException("Failed to publish review to GitHub: " + ex.getMessage(), ex);
        }
    }

    public List<Map<String, Object>> getRawCheck(String path, String token) {
        try {
            return githubRestClient.get()
                .uri(path)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        } catch (Exception ex) {
            throw new GithubIntegrationException("GitHub API call failed: " + ex.getMessage(), ex);
        }
    }

    private JsonNode getJson(String uri, String token) {
        try {
            return githubRestClient.get()
                .uri(uri)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (req, res) -> {
                    int code = res.getStatusCode().value();
                    String msg = switch (code) {
                        case 401 -> "GitHub token is invalid or expired.";
                        case 403 -> "GitHub API rate limit exceeded or insufficient token permissions.";
                        case 404 -> "Requested GitHub resource was not found.";
                        default -> "GitHub API returned HTTP " + code;
                    };
                    throw new GithubIntegrationException(msg, code);
                })
                .body(JsonNode.class);
        } catch (GithubIntegrationException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("GitHub GET {} failed", uri, ex);
            throw new GithubIntegrationException("Unable to communicate with GitHub API: " + ex.getMessage(), ex);
        }
    }
}
