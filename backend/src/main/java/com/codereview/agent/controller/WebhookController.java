package com.codereview.agent.controller;

import com.codereview.agent.dto.common.ApiResponse;
import com.codereview.agent.github.GithubWebhookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    private final GithubWebhookService webhookService;

    public WebhookController(GithubWebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping("/github")
    public ResponseEntity<ApiResponse<String>> handleGithubWebhook(
            @RequestHeader(value = "X-GitHub-Event", defaultValue = "") String eventType,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
            @RequestBody String rawPayload) {
        String message = webhookService.handleWebhookEvent(eventType, signature, rawPayload);
        return ResponseEntity.ok(ApiResponse.ok(message, message));
    }
}
