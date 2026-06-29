package com.bartcode.analyzer.cli;

import com.bartcode.analyzer.ai.AnthropicClient;
import com.bartcode.analyzer.analyzer.CodeAnalyzer;
import com.bartcode.analyzer.model.AnalysisResult;
import com.bartcode.analyzer.report.ReportGenerator;
import picocli.CommandLine;
import picocli.CommandLine.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.stream.Stream;

@Command(
    name = "analyzer",
    mixinStandardHelpOptions = true,
    version = "Java Code Analyzer 1.0.0 — bart.code",
    description = "Analisa qualidade de código Java e sugere melhorias com IA."
)
public class Main implements Callable<Integer> {

    @Parameters(index = "0", description = "Arquivo .java ou diretório para analisar")
    private Path target;

    @Option(names = {"-o", "--output"}, description = "Salvar relatório em arquivo Markdown (.md)")
    private Path outputFile;

    @Option(names = {"-k", "--api-key"}, description = "Chave da API Anthropic (ou use variável ANTHROPIC_API_KEY)")
    private String apiKey;

    @Option(names = {"--no-ai"}, description = "Pular sugestões da IA")
    private boolean noAi = false;

    @Option(names = {"-r", "--recursive"}, description = "Analisar diretório recursivamente")
    private boolean recursive = false;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Main()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() {
        // Resolve chave da API
        String resolvedApiKey = apiKey != null ? apiKey : System.getenv("ANTHROPIC_API_KEY");
        if (!noAi && resolvedApiKey == null) {
            System.err.println("⚠️  API key não encontrada. Use --api-key ou exporte ANTHROPIC_API_KEY.");
            System.err.println("   Para análise sem IA, use a flag --no-ai");
            return 1;
        }

        // Coleta arquivos para analisar
        List<Path> javaFiles = collectJavaFiles();
        if (javaFiles.isEmpty()) {
            System.err.println("❌ Nenhum arquivo .java encontrado em: " + target);
            return 1;
        }

        CodeAnalyzer analyzer = new CodeAnalyzer();
        ReportGenerator reporter = new ReportGenerator();
        AnthropicClient aiClient = noAi ? null : new AnthropicClient(resolvedApiKey);

        System.out.println("🔍 Analisando " + javaFiles.size() + " arquivo(s)...");

        int totalSmells = 0;
        for (Path javaFile : javaFiles) {
            try {
                AnalysisResult result = analyzer.analyze(javaFile);

                // Chama IA se habilitada
                if (aiClient != null) {
                    System.out.println("🤖 Consultando IA para: " + javaFile.getFileName() + "...");
                    try {
                        String suggestion = aiClient.getSuggestions(result);
                        result.setAiSuggestion(suggestion);
                    } catch (IOException e) {
                        System.err.println("⚠️  Erro ao consultar IA: " + e.getMessage());
                    }
                }

                reporter.printToConsole(result);
                totalSmells += result.getCodeSmells().size();

                // Salva markdown se solicitado
                if (outputFile != null) {
                    Path mdPath = javaFiles.size() > 1
                        ? outputFile.getParent().resolve(javaFile.getFileName().toString().replace(".java", ".md"))
                        : outputFile;
                    reporter.saveToMarkdown(result, mdPath);
                }

            } catch (IOException e) {
                System.err.println("❌ Erro ao analisar " + javaFile + ": " + e.getMessage());
            }
        }

        if (javaFiles.size() > 1) {
            System.out.println("✅ Análise concluída. " + javaFiles.size() + " arquivos, " + totalSmells + " code smells encontrados.");
        }

        return 0;
    }

    private List<Path> collectJavaFiles() {
        List<Path> files = new ArrayList<>();
        try {
            if (Files.isRegularFile(target)) {
                if (target.toString().endsWith(".java")) files.add(target);
            } else if (Files.isDirectory(target)) {
                int depth = recursive ? Integer.MAX_VALUE : 1;
                try (Stream<Path> stream = Files.walk(target, depth)) {
                    stream.filter(p -> p.toString().endsWith(".java"))
                          .forEach(files::add);
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao listar arquivos: " + e.getMessage());
        }
        return files;
    }
}
