package org.example.codeagent.infra.models;

import java.util.Map;

public record CodeChunk(
        String content,            // 文本内容（类摘要或方法体）
        Map<String, Object> metadata // 元数据（用于 MySQL 关联和过滤）
) {}