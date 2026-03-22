package org.example.codeagent.demos.config;


import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class LangChainConfig {

    @Value("${agent.api-key}")
    private String apiKey;

    @Value("${agent.base-url}")
    private String baseUrl;

    @Value("${agent.model-name}")
    private String modelName;

    @Value("${agent.timeout-seconds:300}")
    private long timeoutSeconds;

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        // 构建 OpenAiChatModel (它兼容 DeepSeek 等 OpenAI 格式的接口)
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .timeout(Duration.ofSeconds(timeoutSeconds)) // Agent 思考可能较慢，建议设置长一点
                .logRequests(true)  // 开启日志，方便你在控制台看到发给 AI 的 Prompt
                .logResponses(true) // 方便看到 AI 返回的结果
                .build();
    }
}
