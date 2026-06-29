package com.bartcode.analyzer.model;

import java.util.ArrayList;
import java.util.List;

public class AnalysisResult {

    private String fileName;
    private int totalLines;
    private int totalMethods;
    private int totalClasses;
    private List<CodeSmell> codeSmells = new ArrayList<>();
    private List<MethodMetric> methodMetrics = new ArrayList<>();
    private String aiSuggestion;

    public AnalysisResult(String fileName) {
        this.fileName = fileName;
    }

    // Getters e Setters
    public String getFileName() { return fileName; }
    public int getTotalLines() { return totalLines; }
    public void setTotalLines(int totalLines) { this.totalLines = totalLines; }
    public int getTotalMethods() { return totalMethods; }
    public void setTotalMethods(int totalMethods) { this.totalMethods = totalMethods; }
    public int getTotalClasses() { return totalClasses; }
    public void setTotalClasses(int totalClasses) { this.totalClasses = totalClasses; }
    public List<CodeSmell> getCodeSmells() { return codeSmells; }
    public void addCodeSmell(CodeSmell smell) { this.codeSmells.add(smell); }
    public List<MethodMetric> getMethodMetrics() { return methodMetrics; }
    public void addMethodMetric(MethodMetric metric) { this.methodMetrics.add(metric); }
    public String getAiSuggestion() { return aiSuggestion; }
    public void setAiSuggestion(String aiSuggestion) { this.aiSuggestion = aiSuggestion; }

    public int getQualityScore() {
        int score = 100;
        score -= codeSmells.size() * 5;
        for (MethodMetric m : methodMetrics) {
            if (m.getCyclomaticComplexity() > 10) score -= 10;
            else if (m.getCyclomaticComplexity() > 5) score -= 3;
            if (m.getLineCount() > 50) score -= 5;
        }
        return Math.max(0, score);
    }

    public static class CodeSmell {
        private String type;
        private String description;
        private int line;
        private Severity severity;

        public CodeSmell(String type, String description, int line, Severity severity) {
            this.type = type;
            this.description = description;
            this.line = line;
            this.severity = severity;
        }

        public String getType() { return type; }
        public String getDescription() { return description; }
        public int getLine() { return line; }
        public Severity getSeverity() { return severity; }
    }

    public static class MethodMetric {
        private String methodName;
        private int lineCount;
        private int cyclomaticComplexity;
        private int lineStart;

        public MethodMetric(String methodName, int lineStart) {
            this.methodName = methodName;
            this.lineStart = lineStart;
        }

        public String getMethodName() { return methodName; }
        public int getLineCount() { return lineCount; }
        public void setLineCount(int lineCount) { this.lineCount = lineCount; }
        public int getCyclomaticComplexity() { return cyclomaticComplexity; }
        public void setCyclomaticComplexity(int cc) { this.cyclomaticComplexity = cc; }
        public int getLineStart() { return lineStart; }
    }

    public enum Severity {
        LOW, MEDIUM, HIGH
    }
}
