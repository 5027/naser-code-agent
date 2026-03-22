package org.example.codeagent.api.controller;

import dev.langchain4j.model.chat.ChatLanguageModel;
import org.example.codeagent.api.client.LlmClient;
import org.example.codeagent.api.service.MultiAgentOrchestrator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.InterruptedIOException;

@RestController
public class AgentController {
    private static final Logger log = LoggerFactory.getLogger(AgentController.class);

    @Autowired
    private ChatLanguageModel model; // LangChain4j 注入

    @Value("${agent.work-dir:./my-project}")
    private String workDir;

    @PostMapping("/api/agent/task")
    public ResponseEntity<String> handleTask(@RequestBody String requirement) throws Exception {
        long start = System.currentTimeMillis();
        log.info("Received task request. requirementLength={}, workDir={}", requirement == null ? 0 : requirement.length(), workDir);
        MultiAgentOrchestrator loop = new MultiAgentOrchestrator(new LlmClient(model), workDir);
        try {
            loop.run(requirement);
            log.info("Task completed successfully in {} ms", System.currentTimeMillis() - start);
            return ResponseEntity.ok("Task Completed!");
        } catch (RuntimeException e) {
            Throwable timeout = findCause(e, InterruptedIOException.class);
            if (timeout != null) {
                log.error("LLM call timeout after {} ms", System.currentTimeMillis() - start, e);
                return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                        .body("LLM request timeout. Increase agent.timeout-seconds or reduce prompt size.");
            }
            log.error("Task failed after {} ms", System.currentTimeMillis() - start, e);
            throw e;
        }
    }

    private static Throwable findCause(Throwable e, Class<? extends Throwable> target) {
        Throwable current = e;
        while (current != null) {
            if (target.isInstance(current)) {
                return current;
            }
            current = current.getCause();
        }
        return null;
    }
}
