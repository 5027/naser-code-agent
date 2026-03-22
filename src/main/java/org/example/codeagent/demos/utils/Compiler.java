package org.example.codeagent.demos.utils;

import org.example.codeagent.demos.models.ExecutionResult;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class Compiler {
    private final String workDir;

    public Compiler(String workDir) { this.workDir = workDir; }

    public ExecutionResult run(String... args) {
        try {
            // 处理 Windows 的 mvn.cmd
            String cmd = System.getProperty("os.name").toLowerCase().contains("win") ? "mvn.cmd" : "mvn";
            String[] fullCmd = new String[args.length + 1];
            fullCmd[0] = cmd;
            System.arraycopy(args, 0, fullCmd, 1, args.length);

            Process process = new ProcessBuilder(fullCmd).directory(new File(workDir)).start();

            String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String err = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
            int exitCode = process.waitFor();

            return new ExecutionResult(exitCode == 0, out + "\n" + err);
        } catch (Exception e) {
            return new ExecutionResult(false, "执行异常: " + e.getMessage());
        }
    }
}