package com.codereview.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class AiCodeReviewAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiCodeReviewAgentApplication.class, args);
    }
}
