package org.example.codeagent.demos.utils;


import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CodeExtractor {
    // 匹配格式：---FILE: path/to/file--- [内容]
    private static final Pattern PATTERN = Pattern.compile("---FILE: (.*?)---\\n([\\s\\S]*?)(?=---FILE:|$)");
    private static final Pattern FENCED_BLOCK = Pattern.compile("^```[a-zA-Z0-9_-]*\\s*\\R([\\s\\S]*?)\\R```\\s*$");

    public Map<String, String> extract(String aiText) {
        Map<String, String> files = new HashMap<>();
        Matcher matcher = PATTERN.matcher(aiText);
        while (matcher.find()) {
            String path = matcher.group(1).trim();
            String content = stripMarkdownFence(matcher.group(2).trim());
            files.put(path, content);
        }
        return files;
    }

    private String stripMarkdownFence(String content) {
        Matcher fenced = FENCED_BLOCK.matcher(content);
        if (fenced.matches()) {
            return fenced.group(1).trim();
        }
        return content;
    }
}
