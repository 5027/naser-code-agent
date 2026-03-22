package org.example.codeagent.infra.utils;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import org.example.codeagent.infra.models.CodeChunk;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class JavaCodeSplitter {

    public static List<CodeChunk> split(Long projectId, Long fileId, String filePath, String code) {
        List<CodeChunk> chunks = new ArrayList<>();
        CompilationUnit cu = StaticJavaParser.parse(code);

        // 查找文件中的类
        cu.findAll(ClassOrInterfaceDeclaration.class).forEach(cls -> {
            String className = cls.getNameAsString();

            // A. 类级别摘要 (Summary Chunk)
            String methodsSummary = cls.getMethods().stream()
                    .map(m -> m.getSignature().asString())
                    .collect(Collectors.joining(", "));

            String classContent = String.format("Class: %s\nJavadoc: %s\nMethods: [%s]",
                    className, cls.getJavadocComment().map(Object::toString).orElse("None"), methodsSummary);

            chunks.add(new CodeChunk(classContent, createMeta(projectId, fileId, filePath, className, "class_summary")));

            // B. 方法级别 (Method Chunk)
            cls.getMethods().forEach(method -> {
                String methodContent = String.format("Method in %s:\n%s\nBody:\n%s",
                        className, method.getDeclarationAsString(), method.toString());

                chunks.add(new CodeChunk(methodContent, createMeta(projectId, fileId, filePath, className, "method")));
            });

            // C. 字段级别 (Field Chunk)
            cls.getFields().forEach(field -> {
                String fieldContent = String.format("Field in %s: %s", className, field.toString());
                chunks.add(new CodeChunk(fieldContent, createMeta(projectId, fileId, filePath, className, "field")));
            });
        });

        return chunks;
    }

    private static Map<String, Object> createMeta(Long pid, Long fid, String path, String clazz, String type) {
        Map<String, Object> meta = new HashMap<>();
        meta.put("project_id", pid);
        meta.put("file_id", fid);
        meta.put("file_path", path);
        meta.put("class_name", clazz);
        meta.put("chunk_type", type);
        return meta;
    }
}
