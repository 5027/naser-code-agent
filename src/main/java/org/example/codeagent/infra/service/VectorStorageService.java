package org.example.codeagent.infra.service;

import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.example.codeagent.infra.models.CodeChunk;
import org.example.codeagent.infra.utils.JavaCodeSplitter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VectorStorageService {

    @Autowired
    private EmbeddingModel embeddingModel; // 注入 OpenAI/DeepSeek Embedding 模型

    @Autowired
    private EmbeddingStore<TextSegment> embeddingStore; // 注入 Chroma/Milvus 存储

    /**
     * 当 Agent 产生新文件并存入 MySQL 后，调用此方法更新向量库
     */
    public void indexFile(Long projectId, Long fileId, String filePath, String content) {
        // 1. 调用切分器，获取多级 Chunks
        List<CodeChunk> chunks = JavaCodeSplitter.split(projectId, fileId, filePath, content);

        for (CodeChunk chunk : chunks) {
            // 2. 将元数据转化为 LangChain4j 的 Metadata
            Metadata metadata = new Metadata();
            chunk.metadata().forEach((k, v) -> metadata.add(k, v.toString()));
            // 3. 构建文本片段
            TextSegment segment = TextSegment.from(chunk.content(), metadata);
            // 4. 向量化并存入库
            // 这里的 embed() 会自动调用大模型接口
            embeddingStore.add(embeddingModel.embed(segment).content(), segment);
        }
    }
}