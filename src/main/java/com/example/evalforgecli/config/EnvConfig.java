package com.example.evalforgecli.config;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvException;

/**
 * Loads and validates environment configuration from the .env file.
 */
public class EnvConfig {

    private final String apiKey;
    private final String model;
    private final String baseUrl;

    public EnvConfig() {
        Dotenv dotenv;
        try {
            dotenv = Dotenv.configure()
                    .directory(".")
                    .ignoreIfMissing()
                    .load();
        } catch (DotenvException e) {
            throw new RuntimeException("Failed to load .env file: " + e.getMessage(), e);
        }

        this.apiKey = requireEnv(dotenv, "OPENROUTER_API_KEY");
        this.model = requireEnv(dotenv, "OPENROUTER_MODEL");
        this.baseUrl = requireEnv(dotenv, "OPENROUTER_BASE_URL");
    }

    private String requireEnv(Dotenv dotenv, String key) {
        String value = dotenv.get(key);
        if (value == null || value.isBlank()) {
            throw new RuntimeException(
                "Missing required environment variable: " + key +
                ". Please copy .env.example to .env and fill in all values."
            );
        }
        return value;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getModel() {
        return model;
    }

    public String getBaseUrl() {
        return baseUrl;
    }
}
