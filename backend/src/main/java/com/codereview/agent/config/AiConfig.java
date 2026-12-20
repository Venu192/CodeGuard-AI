package com.codereview.agent.config;

import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(AnthropicChatModel anthropicChatModel) {
        return ChatClient.builder(anthropicChatModel)
            .defaultSystem(
                "You are a senior staff software engineer and security auditor performing strict pull request code reviews. " +
                "Only report real, evidence-backed issues found directly in the provided diffs or source snippets. " +
                "Never invent line numbers or fabricate code that is not present."
            )
            .build();
    }
}
