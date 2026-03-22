package org.example.codeagent.demos.client;

import dev.langchain4j.model.chat.ChatLanguageModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LlmClient {
    private static final Logger log = LoggerFactory.getLogger(LlmClient.class);

    private final ChatLanguageModel model;

    public LlmClient(ChatLanguageModel model) { this.model = model; }

    public String ask(String prompt) {
        long start = System.currentTimeMillis();
        int promptLength = prompt == null ? 0 : prompt.length();
        log.info("Sending prompt to LLM. promptLength={}", promptLength);
        String response = model.generate(prompt);
        int responseLength = response == null ? 0 : response.length();
        log.info("LLM responded in {} ms. responseLength={}", System.currentTimeMillis() - start, responseLength);
        return response;
    }
}
