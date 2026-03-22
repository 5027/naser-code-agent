package org.example.codeagent.demos.models;

/**
 * 封装执行结果的简单载体
 * @param success 是否执行成功（ExitCode 为 0）
 * @param logs    执行过程中的控制台输出（stdout + stderr），这是喂给 AI 纠错的关键
 */
public record ExecutionResult(boolean success, String logs) {
    // 你可以在这里加一个辅助方法，方便判断
    public boolean isFailed() {
        return !success;
    }
}