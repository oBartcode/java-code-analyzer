package com.bartcode.analyzer.analyzer;

import com.bartcode.analyzer.model.AnalysisResult;
import com.bartcode.analyzer.model.AnalysisResult.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CodeAnalyzer {

    private static final int MAX_METHOD_LINES = 50;
    private static final int MAX_CLASS_LINES = 300;
    private static final int MAX_PARAMS = 5;

    private static final Pattern METHOD_PATTERN = Pattern.compile(
        "\\s*(public|private|protected|static|\\s)+[\\w<>\\[\\]]+\\s+(\\w+)\\s*\\([^)]*\\)\\s*(\\{|throws)"
    );
    private static final Pattern CLASS_PATTERN = Pattern.compile(
        "\\s*(public|abstract|final)?\\s*(class|interface|enum)\\s+(\\w+)"
    );
    private static final Pattern IF_FOR_WHILE = Pattern.compile(
        "\\b(if|for|while|case|catch|\\?\\s*:)\\b"
    );
    private static final Pattern LONG_PARAM = Pattern.compile(
        "\\(([^)]{80,})\\)"
    );
    private static final Pattern MAGIC_NUMBER = Pattern.compile(
        "(?<![\\w.])(?<!final\\s)(?<!static\\s)(?<!int\\s)\\b([2-9]\\d{2,}|[1-9]\\d{3,})\\b"
    );
    private static final Pattern EMPTY_CATCH = Pattern.compile(
        "catch\\s*\\([^)]+\\)\\s*\\{\\s*\\}"
    );
    private static final Pattern TODO_FIXME = Pattern.compile(
        "//.*\\b(TODO|FIXME|HACK|XXX)\\b"
    );

    public AnalysisResult analyze(Path filePath) throws IOException {
        List<String> lines = Files.readAllLines(filePath);
        AnalysisResult result = new AnalysisResult(filePath.getFileName().toString());

        result.setTotalLines(lines.size());

        String fullContent = String.join("\n", lines);

        // Conta classes
        Matcher classMatcher = CLASS_PATTERN.matcher(fullContent);
        int classCount = 0;
        while (classMatcher.find()) classCount++;
        result.setTotalClasses(classCount);

        // Detecta classe muito grande
        if (lines.size() > MAX_CLASS_LINES) {
            result.addCodeSmell(new CodeSmell(
                "GOD CLASS",
                "Arquivo com " + lines.size() + " linhas. Considere dividir em classes menores.",
                1,
                Severity.HIGH
            ));
        }

        // Analisa métodos
        analyzeMethodsInLines(lines, result);

        // Detecta code smells globais
        detectGlobalSmells(lines, fullContent, result);

        return result;
    }

    private void analyzeMethodsInLines(List<String> lines, AnalysisResult result) {
        int methodCount = 0;
        int braceDepth = 0;
        MethodMetric currentMethod = null;
        int methodStartDepth = 0;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String trimmed = line.trim();

            // Detecta abertura de método
            Matcher methodMatcher = METHOD_PATTERN.matcher(line);
            if (methodMatcher.find() && !trimmed.startsWith("//") && !trimmed.startsWith("*")) {
                if (currentMethod != null) {
                    finalizeMethod(currentMethod, i, lines, result);
                }
                String methodName = methodMatcher.group(2);
                currentMethod = new MethodMetric(methodName, i + 1);
                methodStartDepth = braceDepth;
                methodCount++;
            }

            // Conta chaves
            for (char c : line.toCharArray()) {
                if (c == '{') braceDepth++;
                if (c == '}') braceDepth--;
            }

            // Fecha método quando volta ao nível original
            if (currentMethod != null && braceDepth <= methodStartDepth && i > currentMethod.getLineStart()) {
                finalizeMethod(currentMethod, i + 1, lines, result);
                currentMethod = null;
            }

            // Detecta parâmetros demais
            Matcher paramMatcher = LONG_PARAM.matcher(line);
            if (paramMatcher.find() && METHOD_PATTERN.matcher(line).find()) {
                long paramCount = line.chars().filter(c -> c == ',').count() + 1;
                if (paramCount > MAX_PARAMS) {
                    result.addCodeSmell(new CodeSmell(
                        "LONG PARAMETER LIST",
                        "Método com " + paramCount + " parâmetros na linha " + (i + 1) + ". Use um objeto de configuração.",
                        i + 1,
                        Severity.MEDIUM
                    ));
                }
            }
        }

        result.setTotalMethods(methodCount);
    }

    private void finalizeMethod(MethodMetric method, int endLine, List<String> lines, AnalysisResult result) {
        int lineCount = endLine - method.getLineStart();
        method.setLineCount(lineCount);

        // Calcula complexidade ciclomática
        int cc = 1;
        for (int i = method.getLineStart() - 1; i < Math.min(endLine, lines.size()); i++) {
            Matcher m = IF_FOR_WHILE.matcher(lines.get(i));
            while (m.find()) cc++;
        }
        method.setCyclomaticComplexity(cc);
        result.addMethodMetric(method);

        // Code smells do método
        if (lineCount > MAX_METHOD_LINES) {
            result.addCodeSmell(new CodeSmell(
                "LONG METHOD",
                "Método '" + method.getMethodName() + "' tem " + lineCount + " linhas (max: " + MAX_METHOD_LINES + ").",
                method.getLineStart(),
                Severity.HIGH
            ));
        }

        if (cc > 10) {
            result.addCodeSmell(new CodeSmell(
                "HIGH COMPLEXITY",
                "Método '" + method.getMethodName() + "' tem complexidade ciclomática " + cc + ". Muito difícil de testar.",
                method.getLineStart(),
                Severity.HIGH
            ));
        } else if (cc > 5) {
            result.addCodeSmell(new CodeSmell(
                "MODERATE COMPLEXITY",
                "Método '" + method.getMethodName() + "' tem complexidade ciclomática " + cc + ".",
                method.getLineStart(),
                Severity.MEDIUM
            ));
        }
    }

    private void detectGlobalSmells(List<String> lines, String fullContent, AnalysisResult result) {
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);

            // Magic numbers
            Matcher magicMatcher = MAGIC_NUMBER.matcher(line);
            if (magicMatcher.find() && !line.trim().startsWith("//") && !line.trim().startsWith("*")) {
                result.addCodeSmell(new CodeSmell(
                    "MAGIC NUMBER",
                    "Número mágico '" + magicMatcher.group(1) + "' encontrado. Use uma constante nomeada.",
                    i + 1,
                    Severity.LOW
                ));
            }

            // TODO/FIXME
            Matcher todoMatcher = TODO_FIXME.matcher(line);
            if (todoMatcher.find()) {
                result.addCodeSmell(new CodeSmell(
                    "TODO/FIXME",
                    "Comentário pendente: " + line.trim(),
                    i + 1,
                    Severity.LOW
                ));
            }
        }

        // Empty catch blocks
        Matcher catchMatcher = EMPTY_CATCH.matcher(fullContent);
        if (catchMatcher.find()) {
            result.addCodeSmell(new CodeSmell(
                "EMPTY CATCH BLOCK",
                "Catch vazio encontrado — exceção sendo engolida silenciosamente.",
                0,
                Severity.HIGH
            ));
        }
    }
}
