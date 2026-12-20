package com.codereview.agent.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@Configuration
public class WebClientConfig {

    @Value("${app.github.api-base-url:https://api.github.com}")
    private String githubApiBaseUrl;

    @Bean
    public RestClient githubRestClient() {
        return RestClient.builder()
            .baseUrl(githubApiBaseUrl)
            .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
            .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
            .defaultHeader(HttpHeaders.USER_AGENT, "AI-Code-Review-Agent/1.0")
            .build();
    }
}
