package com.bartcode.analyzer.analyzer;

import com.bartcode.analyzer.model.AnalysisResult;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CodeAnalyzerTest {

    private CodeAnalyzer analyzer;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        analyzer = new CodeAnalyzer();
    }

    @Test
    @DisplayName("Deve detectar método longo")
    void shouldDetectLongMethod() throws IOException {
        StringBuilder code = new StringBuilder();
        code.append("public class Example {\n");
        code.append("    public void longMethod() {\n");
        for (int i = 0; i < 60; i++) {
            code.append("        System.out.println(\"linha ").append(i).append("\");\n");
        }
        code.append("    }\n}\n");

        Path file = tempDir.resolve("Example.java");
        Files.writeString(file, code.toString());

        AnalysisResult result = analyzer.analyze(file);

        assertTrue(result.getCodeSmells().stream()
            .anyMatch(s -> s.getType().equals("LONG METHOD")),
            "Deve detectar LONG METHOD"
        );
    }

    @Test
    @DisplayName("Deve calcular score máximo para código limpo")
    void shouldGiveHighScoreForCleanCode() throws IOException {
        String code = """
            public class Clean {
                public int soma(int a, int b) {
                    return a + b;
                }
                public String saudacao(String nome) {
                    return "Olá, " + nome;
                }
            }
            """;

        Path file = tempDir.resolve("Clean.java");
        Files.writeString(file, code);

        AnalysisResult result = analyzer.analyze(file);
        assertTrue(result.getQualityScore() >= 90, "Código limpo deve ter score alto");
    }

    @Test
    @DisplayName("Deve detectar TODO/FIXME")
    void shouldDetectTodoComments() throws IOException {
        String code = """
            public class Pending {
                public void doSomething() {
                    // TODO: implementar isso depois
                    System.out.println("placeholder");
                }
            }
            """;

        Path file = tempDir.resolve("Pending.java");
        Files.writeString(file, code);

        AnalysisResult result = analyzer.analyze(file);
        assertTrue(result.getCodeSmells().stream()
            .anyMatch(s -> s.getType().equals("TODO/FIXME")),
            "Deve detectar comentários TODO"
        );
    }

    @Test
    @DisplayName("Deve detectar God Class")
    void shouldDetectGodClass() throws IOException {
        StringBuilder code = new StringBuilder("public class GodClass {\n");
        for (int i = 0; i < 310; i++) {
            code.append("    // linha ").append(i).append("\n");
        }
        code.append("}\n");

        Path file = tempDir.resolve("GodClass.java");
        Files.writeString(file, code.toString());

        AnalysisResult result = analyzer.analyze(file);
        assertTrue(result.getCodeSmells().stream()
            .anyMatch(s -> s.getType().equals("GOD CLASS")),
            "Deve detectar GOD CLASS"
        );
    }

    @Test
    @DisplayName("Deve contar linhas corretamente")
    void shouldCountLinesCorrectly() throws IOException {
        String code = "public class A {\n    // linha 2\n    // linha 3\n}\n";
        Path file = tempDir.resolve("A.java");
        Files.writeString(file, code);

        AnalysisResult result = analyzer.analyze(file);
        assertEquals(4, result.getTotalLines());
    }
}
