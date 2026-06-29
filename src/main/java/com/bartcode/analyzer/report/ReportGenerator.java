package com.bartcode.analyzer.report;

import com.bartcode.analyzer.model.AnalysisResult;
import com.bartcode.analyzer.model.AnalysisResult.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportGenerator {

    // Cores ANSI
    private static final String RESET  = "\u001B[0m";
    private static final String RED    = "\u001B[31m";
    private static final String GREEN  = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE   = "\u001B[34m";
    private static final String CYAN   = "\u001B[36m";
    private static final String BOLD   = "\u001B[1m";

    public void printToConsole(AnalysisResult result) {
        System.out.println();
        System.out.println(BOLD + CYAN + "╔══════════════════════════════════════════════════╗" + RESET);
        System.out.println(BOLD + CYAN + "║        JAVA CODE ANALYZER — bart.code            ║" + RESET);
        System.out.println(BOLD + CYAN + "╚══════════════════════════════════════════════════╝" + RESET);
        System.out.println();

        // Info geral
        System.out.println(BOLD + "📄 Arquivo: " + RESET + result.getFileName());
        System.out.println(BOLD + "📏 Total de linhas: " + RESET + result.getTotalLines());
        System.out.println(BOLD + "🏛️  Classes: " + RESET + result.getTotalClasses());
        System.out.println(BOLD + "🔧 Métodos: " + RESET + result.getTotalMethods());
        System.out.println();

        // Score
        int score = result.getQualityScore();
        String scoreColor = score >= 80 ? GREEN : score >= 50 ? YELLOW : RED;
        String scoreLabel = score >= 80 ? "Bom" : score >= 50 ? "Atenção" : "Crítico";
        System.out.println(BOLD + "⭐ Score de Qualidade: " + scoreColor + score + "/100 (" + scoreLabel + ")" + RESET);
        System.out.println();

        // Métricas de métodos
        List<MethodMetric> metrics = result.getMethodMetrics();
        if (!metrics.isEmpty()) {
            System.out.println(BOLD + BLUE + "── Complexidade dos Métodos ──────────────────────" + RESET);
            for (MethodMetric m : metrics) {
                String ccColor = m.getCyclomaticComplexity() > 10 ? RED :
                                 m.getCyclomaticComplexity() > 5 ? YELLOW : GREEN;
                System.out.printf("  %-30s CC: %s%-3d%s  Linhas: %d%n",
                    m.getMethodName(),
                    ccColor, m.getCyclomaticComplexity(), RESET,
                    m.getLineCount()
                );
            }
            System.out.println();
        }

        // Code smells
        List<CodeSmell> smells = result.getCodeSmells();
        if (smells.isEmpty()) {
            System.out.println(GREEN + "✅ Nenhum code smell detectado!" + RESET);
        } else {
            System.out.println(BOLD + BLUE + "── Code Smells Encontrados ───────────────────────" + RESET);
            for (CodeSmell smell : smells) {
                String icon = smell.getSeverity() == Severity.HIGH ? "🔴" :
                              smell.getSeverity() == Severity.MEDIUM ? "🟡" : "🟢";
                String lineInfo = smell.getLine() > 0 ? " (linha " + smell.getLine() + ")" : "";
                System.out.println(icon + " " + BOLD + smell.getType() + RESET + lineInfo);
                System.out.println("   " + smell.getDescription());
            }
            System.out.println();
        }

        // Sugestão da IA
        String aiSuggestion = result.getAiSuggestion();
        if (aiSuggestion != null && !aiSuggestion.isEmpty()) {
            System.out.println(BOLD + BLUE + "── Sugestões da IA (Claude) ──────────────────────" + RESET);
            System.out.println(aiSuggestion);
            System.out.println();
        }

        System.out.println(CYAN + "══════════════════════════════════════════════════" + RESET);
        System.out.println();
    }

    public void saveToMarkdown(AnalysisResult result, Path outputPath) throws IOException {
        StringBuilder md = new StringBuilder();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        md.append("# 📊 Relatório de Qualidade — ").append(result.getFileName()).append("\n\n");
        md.append("_Gerado por **Java Code Analyzer** (bart.code) em ").append(timestamp).append("_\n\n");
        md.append("---\n\n");

        // Resumo
        md.append("## Resumo\n\n");
        md.append("| Métrica | Valor |\n");
        md.append("|---------|-------|\n");
        md.append("| Total de Linhas | ").append(result.getTotalLines()).append(" |\n");
        md.append("| Classes | ").append(result.getTotalClasses()).append(" |\n");
        md.append("| Métodos | ").append(result.getTotalMethods()).append(" |\n");
        md.append("| Code Smells | ").append(result.getCodeSmells().size()).append(" |\n");
        md.append("| **Score de Qualidade** | **").append(result.getQualityScore()).append("/100** |\n\n");

        // Métodos
        if (!result.getMethodMetrics().isEmpty()) {
            md.append("## Complexidade dos Métodos\n\n");
            md.append("| Método | Complexidade Ciclomática | Linhas |\n");
            md.append("|--------|--------------------------|--------|\n");
            for (MethodMetric m : result.getMethodMetrics()) {
                md.append("| ").append(m.getMethodName())
                  .append(" | ").append(m.getCyclomaticComplexity())
                  .append(" | ").append(m.getLineCount()).append(" |\n");
            }
            md.append("\n");
        }

        // Smells
        if (!result.getCodeSmells().isEmpty()) {
            md.append("## Code Smells\n\n");
            for (CodeSmell smell : result.getCodeSmells()) {
                String emoji = smell.getSeverity() == Severity.HIGH ? "🔴" :
                               smell.getSeverity() == Severity.MEDIUM ? "🟡" : "🟢";
                md.append("### ").append(emoji).append(" ").append(smell.getType()).append("\n");
                if (smell.getLine() > 0) md.append("**Linha:** ").append(smell.getLine()).append("  \n");
                md.append("**Descrição:** ").append(smell.getDescription()).append("\n\n");
            }
        }

        // IA
        if (result.getAiSuggestion() != null) {
            md.append("## 🤖 Sugestões da IA\n\n");
            md.append(result.getAiSuggestion()).append("\n\n");
        }

        md.append("---\n_Java Code Analyzer — github.com/oBartcode_\n");

        Files.writeString(outputPath, md.toString());
        System.out.println("📝 Relatório salvo em: " + outputPath.toAbsolutePath());
    }
}
