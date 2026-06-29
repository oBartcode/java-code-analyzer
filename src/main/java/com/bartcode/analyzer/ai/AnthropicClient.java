package com.bartcode.analyzer.ai;

import com.bartcode.analyzer.model.AnalysisResult;
import com.google.gson.*;
import okhttp3.*;

import java.io.IOException;
import java.util.List;

public class AnthropicClient {

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String MODEL = "claude-sonnet-4-6";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final String apiKey;
    private final Gson gson;

    public AnthropicClient(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = new OkHttpClient();
        this.gson = new Gson();
    }

    public String getSuggestions(AnalysisResult result) throws IOException {
        String prompt = buildPrompt(result);

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", MODEL);
        requestBody.addProperty("max_tokens", 1024);

        JsonArray messages = new JsonArray();
        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty("content", prompt);
        messages.add(userMessage);
        requestBody.add("messages", messages);

        Request request = new Request.Builder()
            .url(API_URL)
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("Content-Type", "application/json")
            .post(RequestBody.create(gson.toJson(requestBody), JSON))
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Erro na API Anthropic: " + response.code() + " - " + response.body().string());
            }

            String responseBody = response.body().string();
            JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
            JsonArray content = json.getAsJsonArray("content");

            if (content != null && content.size() > 0) {
                return content.get(0).getAsJsonObject().get("text").getAsString();
            }

            return "Não foi possível obter sugestões da IA.";
        }
    }

    private String buildPrompt(AnalysisResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("Você é um especialista em qualidade de código Java. ");
        sb.append("Analise os seguintes problemas encontrados e forneça sugestões práticas e objetivas em português.\n\n");
        sb.append("Arquivo: ").append(result.getFileName()).append("\n");
        sb.append("Score de qualidade: ").append(result.getQualityScore()).append("/100\n\n");

        List<AnalysisResult.CodeSmell> smells = result.getCodeSmells();
        if (smells.isEmpty()) {
            sb.append("Nenhum code smell detectado estaticamente.\n");
        } else {
            sb.append("Code smells encontrados:\n");
            for (AnalysisResult.CodeSmell smell : smells) {
                sb.append("- [").append(smell.getSeverity()).append("] ")
                  .append(smell.getType()).append(": ").append(smell.getDescription()).append("\n");
            }
        }

        sb.append("\nForneça até 5 sugestões concretas de refatoração, com exemplos de código quando relevante. ");
        sb.append("Seja direto e prático.");

        return sb.toString();
    }
}
