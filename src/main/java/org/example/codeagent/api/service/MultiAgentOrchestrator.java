package org.example.codeagent.api.service;

import org.example.codeagent.api.client.LlmClient;
import org.example.codeagent.api.config.AgentPrompts;
import org.example.codeagent.api.models.ExecutionResult;
import org.example.codeagent.api.utils.CodeExtractor;
import org.example.codeagent.api.utils.Compiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class MultiAgentOrchestrator {
    private static final Logger log = LoggerFactory.getLogger(MultiAgentOrchestrator.class);

    private final LlmClient llm;
    private final CodeExtractor extractor;
    private final Compiler compiler;
    private final String workDir;
    private final int qaMaxRounds;

    public MultiAgentOrchestrator(LlmClient llm, String workDir) {
        this(llm, workDir, 5);
    }

    public MultiAgentOrchestrator(LlmClient llm, String workDir, int qaMaxRounds) {
        this.llm = llm;
        this.workDir = workDir;
        this.qaMaxRounds = qaMaxRounds;
        this.extractor = new CodeExtractor();
        this.compiler = new Compiler(workDir);
    }

    public void run(String requirement) throws Exception {
        log.info("Multi-agent orchestration started. workDir={}, qaMaxRounds={}", workDir, qaMaxRounds);

        String architectResponse = llm.ask(buildArchitectPrompt(requirement));
        Map<String, String> architectFiles = extractor.extract(architectResponse);
        if (architectFiles.isEmpty() || !architectFiles.containsKey("pom.xml")) {
            throw new IllegalStateException("ARCHITECT 阶段未产出有效文件或缺少 pom.xml");
        }
        writeFiles(architectFiles, true);
        log.info("ARCHITECT completed. files={}", architectFiles.size());

        String coderResponse = llm.ask(buildCoderPrompt(requirement, architectResponse));
        Map<String, String> coderFiles = extractor.extract(coderResponse);
        if (coderFiles.isEmpty()) {
            throw new IllegalStateException("CODER 阶段未产出有效文件");
        }
        writeFiles(coderFiles, false);
        log.info("CODER completed. files={}", coderFiles.size());

        ExecutionResult compileResult = compiler.run("clean", "compile");
        if (compileResult.success()) {
            log.info("Initial compile passed");
            return;
        }

        String latestLogs = compileResult.logs();
        for (int round = 1; round <= qaMaxRounds; round++) {
            log.warn("QA round {} started", round);
            String qaResponse = llm.ask(buildQaPrompt(requirement, latestLogs));
            Map<String, String> qaFiles = extractor.extract(qaResponse);
            if (qaFiles.isEmpty()) {
                log.warn("QA round {} returned no files", round);
                continue;
            }

            writeFiles(qaFiles, true);
            log.info("QA round {} wrote {} files", round, qaFiles.size());

            compileResult = compiler.run("clean", "compile");
            if (compileResult.success()) {
                log.info("QA round {} fixed compile errors", round);
                return;
            }
            latestLogs = compileResult.logs();
        }

        throw new IllegalStateException("QA 多轮修复后仍编译失败:\n" + latestLogs);
    }

    private void writeFiles(Map<String, String> files, boolean allowPom) throws Exception {
        for (Map.Entry<String, String> entry : files.entrySet()) {
            String relativePath = entry.getKey().trim();
            if (!allowPom && "pom.xml".equalsIgnoreCase(relativePath)) {
                log.warn("Skip pom.xml update in CODER stage");
                continue;
            }

            Path filePath = Paths.get(workDir, relativePath);
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            String newContent = entry.getValue();
            String oldContent = Files.exists(filePath) ? Files.readString(filePath) : "";
            LineDelta delta = calculateLineDelta(oldContent, newContent);

            Files.writeString(filePath, newContent);
            log.info("Write file {} (add={}, delete={})", relativePath, delta.added(), delta.deleted());
        }
    }

    private LineDelta calculateLineDelta(String oldContent, String newContent) {
        List<String> oldLines = toLines(oldContent);
        List<String> newLines = toLines(newContent);
        int lcs = lcsLength(oldLines, newLines);
        int deleted = oldLines.size() - lcs;
        int added = newLines.size() - lcs;
        return new LineDelta(added, deleted);
    }

    private List<String> toLines(String content) {
        if (content == null || content.isEmpty()) {
            return List.of();
        }
        return Arrays.asList(content.split("\\R"));
    }

    private int lcsLength(List<String> a, List<String> b) {
        int n = a.size();
        int m = b.size();
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (a.get(i - 1).equals(b.get(j - 1))) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        return dp[n][m];
    }

    private record LineDelta(int added, int deleted) {
    }

    private String buildArchitectPrompt(String requirement) {
        return AgentPrompts.Role.ARCHITECT.prompt()
                + "\n\n需求：\n"
                + requirement;
    }

    private String buildCoderPrompt(String requirement, String architectOutput) {
        return AgentPrompts.Role.CODER.prompt()
                + "\n\n需求：\n"
                + requirement
                + "\n\n架构师产出：\n"
                + architectOutput;
    }

    private String buildQaPrompt(String requirement, String buildLogs) {
        return AgentPrompts.Role.QA.prompt()
                + "\n\n需求：\n"
                + requirement
                + "\n\n最新编译日志：\n"
                + buildLogs;
    }
}
