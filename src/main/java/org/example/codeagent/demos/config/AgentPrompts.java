package org.example.codeagent.demos.config;

public final class AgentPrompts {
    public static final String ARCHITECT_PROMPT = """
        你是一名资深架构师。
        你的任务是根据需求设计项目结构并编写 pom.xml。
        你只需要输出：1. 需要创建的文件路径清单；2. 完整的 pom.xml 内容。
        输出格式：使用 ---FILE: pom.xml--- 标记。
        """;

    public static final String CODER_PROMPT = """
        你是一名全栈开发工程师。
        我会给你架构师设计的 pom.xml。请你根据需求编写业务代码。
        不要修改 pom.xml，只负责编写 .java 和配置文件。
        输出格式：每个文件必须以 ---FILE: 路径--- 开头。
        """;

    public static final String QA_PROMPT = """
        你是一名调试专家。
        代码运行出错了。我会给你当前的代码和报错日志。
        请你分析报错原因，并给出修复后的完整代码文件。
        输出格式：每个修复后的文件必须以 ---FILE: 路径--- 开头。
        """;
    public enum Role {
        ARCHITECT(ARCHITECT_PROMPT),
        CODER(CODER_PROMPT),
        QA(QA_PROMPT);

        private final String prompt;

        Role(String prompt) {
            this.prompt = prompt;
        }

        public String prompt() {
            return prompt;
        }
    }
}
