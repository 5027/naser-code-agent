package org.example.codeagent.demos.service;

import org.example.codeagent.demos.client.LlmClient;
import org.example.codeagent.demos.models.ExecutionResult;
import org.example.codeagent.demos.utils.CodeExtractor;
import org.example.codeagent.demos.utils.Compiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.*;
import java.util.Map;

public class AgentLoop {
    private static final Logger log = LoggerFactory.getLogger(AgentLoop.class);

    private final LlmClient llm;
    private final CodeExtractor extractor;
    private final Compiler compiler;
    private final String workDir;

    public AgentLoop(LlmClient llm, String workDir) {
        this.llm = llm;
        this.extractor = new CodeExtractor();
        this.compiler = new Compiler(workDir);
        this.workDir = workDir;
    }

    public void run(String requirement) throws Exception {
        String currentPrompt = "请按格式生成 SpringBoot 项目：" + requirement +
                "\n格式要求：每个文件以 ---FILE: 相对路径--- 开头。" +
                "\n不要使用 Markdown 代码块，不要输出 ```java 或 ```。";

        for (int i = 1; i <= 10; i++) {
            log.info("第 {} 次迭代开始", i);

            // 1. 问 AI
            String response = llm.ask(currentPrompt);

            // 2. 解析代码
            Map<String, String> files = extractor.extract(response);
            if (files.isEmpty()) {
                currentPrompt = "错误：你没有按格式输出 ---FILE: 路径---。请重新生成，且不要使用 Markdown 代码块。";
                continue;
            }

            // 3. 写盘
            for (var entry : files.entrySet()) {
                Path path = Paths.get(workDir, entry.getKey());
                Files.createDirectories(path.getParent());
                Files.writeString(path, entry.getValue());
            }

            // 4. 编译检查 (审判)
            log.info("正在编译...");
            ExecutionResult compileRes = compiler.run("clean", "compile");

            if (compileRes.success()) {
                // 5. 运行检查 (进阶审判)
                log.info("编译通过，正在测试运行...");
                ExecutionResult runRes = checkRuntime(); // 简化逻辑：检查能否启动成功

                if (runRes.success()) {
                    log.info("成功，项目已就绪。");
                    return;
                } else {
                    currentPrompt = "代码编译通过，但启动/运行报错：\n" + runRes.logs();
                }
            } else {
                log.warn("编译失败，正在反馈给 AI...");
                currentPrompt = "编译报错，请修复代码：\n" + compileRes.logs();
            }
        }
        log.error("5次尝试后失败。");
    }

    // 简单的启动健康检查
    private ExecutionResult checkRuntime() {
        // 实际开发中这里调用 mvn spring-boot:run 并捕获日志输出
        return new ExecutionResult(true, "Mock Success");
    }
}
