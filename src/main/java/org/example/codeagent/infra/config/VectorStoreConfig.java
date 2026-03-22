package org.example.codeagent.infra.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel; // FIX: 必须是 EmbeddingModel 而不是 ChatModel
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore; // FIX: 确保导入了这个类
import org.springframework.beans.factory.annotation.Value; // FIX: 必须用 Spring 的 Value，不要用 Lombok 的
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class VectorStoreConfig {

    private static final String STORE_FILE = "agent_memory.json";

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        Path filePath = Paths.get(STORE_FILE);
        // 如果文件存在且不为空，从文件加载
        if (Files.exists(filePath) && filePath.toFile().length() > 0) {
            return InMemoryEmbeddingStore.fromFile(filePath);
        } else {
            return new InMemoryEmbeddingStore<>();
        }
    }

    @Bean
    public EmbeddingModel embeddingModel() {
        return new AllMiniLmL6V2EmbeddingModel(); // 纯本地计算，不需要 API Key
    }
}
