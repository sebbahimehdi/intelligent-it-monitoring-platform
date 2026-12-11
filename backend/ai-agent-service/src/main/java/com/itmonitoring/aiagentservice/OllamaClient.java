package com.itmonitoring.aiagentservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class OllamaClient {

    private static final Logger log = LoggerFactory.getLogger(OllamaClient.class);

    private final ChatClient chat;

    public OllamaClient(ChatClient.Builder builder) {
        this.chat = builder.build();
    }

    public String ask(String prompt) {
        try {
            return chat.prompt().user(prompt).call().content();
        } catch (RuntimeException e) {
            log.warn("Ollama call failed: {}", e.toString());
            return null;
        }
    }
}