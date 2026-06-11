package com.example.evalforgecli.client;

import com.example.evalforgecli.config.EnvConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * HTTP client for communicating with the OpenRouter API.
 * Uses java.net.http.HttpClient — no external HTTP dependency required.
 */
public class OpenRouterClient {

    private static final String CHAT_COMPLETIONS_PATH = "/chat/completions";
    private static final double TEMPERATURE = 0.2;

    private final EnvConfig config;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenRouterClient(EnvConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Sends a user prompt to the OpenRouter API and returns the raw content string.
     *
     * @param userPrompt the prompt text to send
     * @return the LLM response content string
     * @throws OpenRouterException if the API returns a non-200 status or parsing fails
     */
    public String sendPrompt(String userPrompt) throws OpenRouterException {
        String requestBody = buildRequestBody(userPrompt);
        String endpoint = config.getBaseUrl() + CHAT_COMPLETIONS_PATH;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + config.getApiKey())
                .header("HTTP-Referer", "http://localhost")
                .header("X-Title", "llm-eval-harness")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new OpenRouterException("Network error while calling OpenRouter API: " + e.getMessage(), e);
        }

        if (response.statusCode() != 200) {
            throw new OpenRouterException(
                    "OpenRouter API HTTP " + response.statusCode() + ": " +
                            extractErrorMessage(response.body())
            );
        }

        return parseContent(response.body());
    }

    private String buildRequestBody(String userPrompt) {
        try {
            ObjectNode root = objectMapper.createObjectNode();
            root.put("model", config.getModel());
            root.put("temperature", TEMPERATURE);

            ArrayNode messages = objectMapper.createArrayNode();
            ObjectNode userMessage = objectMapper.createObjectNode();
            userMessage.put("role", "user");
            userMessage.put("content", userPrompt);
            messages.add(userMessage);

            root.set("messages", messages);
            return objectMapper.writeValueAsString(root);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize request body: " + e.getMessage(), e);
        }
    }

    private String extractErrorMessage(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode message = root.path("error").path("message");
            if (!message.isMissingNode() && !message.isNull()) {
                return message.asText();
            }
        } catch (Exception ignored) {}
        return responseBody; // fallback to raw body if not parseable
    }

    private String parseContent(String responseBody) throws OpenRouterException {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.isEmpty()) {
                throw new OpenRouterException("No choices in API response: " + responseBody);
            }
            JsonNode content = choices.get(0).path("message").path("content");
            if (content.isMissingNode() || content.isNull()) {
                throw new OpenRouterException("Missing content field in API response: " + responseBody);
            }
            return content.asText();
        } catch (OpenRouterException e) {
            throw e;
        } catch (Exception e) {
            throw new OpenRouterException("Failed to parse OpenRouter API response: " + e.getMessage(), e);
        }
    }

    /**
     * Checked exception for OpenRouter API errors.
     */
    public static class OpenRouterException extends Exception {
        public OpenRouterException(String message) {
            super(message);
        }
        public OpenRouterException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}