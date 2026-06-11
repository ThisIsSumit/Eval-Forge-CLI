package com.example.evalforgecli.extractor;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts Java code blocks from LLM markdown responses.
 *
 * Supports both fenced code blocks (```java ... ```) and plain (``` ... ```).
 * Falls back to returning the entire response if no fenced block is found
 * but the text appears to contain Java source code.
 */
public class CodeExtractor {

    // Matches ```java ... ``` or ``` ... ``` blocks (non-greedy, dotall mode)
    private static final Pattern FENCED_JAVA_BLOCK = Pattern.compile(
        "```(?:java)?\\s*\\n?(.*?)```",
        Pattern.DOTALL | Pattern.CASE_INSENSITIVE
    );

    // Heuristic: response likely contains Java code if it has common Java tokens
    private static final Pattern JAVA_HEURISTIC = Pattern.compile(
        "(public|private|protected|class|void|return|import|static)",
        Pattern.CASE_INSENSITIVE
    );

    /**
     * Attempts to extract a Java code block from the given LLM response.
     *
     * @param llmResponse the raw response text from the LLM
     * @return an Optional containing the extracted code, or empty if none found
     */
    public Optional<String> extract(String llmResponse) {
        if (llmResponse == null || llmResponse.isBlank()) {
            return Optional.empty();
        }

        // First: try to find a fenced code block
        Matcher fencedMatcher = FENCED_JAVA_BLOCK.matcher(llmResponse);
        if (fencedMatcher.find()) {
            String extracted = fencedMatcher.group(1).strip();
            if (!extracted.isBlank()) {
                return Optional.of(extracted);
            }
        }

        // Second: if no fenced block but response looks like Java, return the full response
        if (JAVA_HEURISTIC.matcher(llmResponse).find()) {
            return Optional.of(llmResponse.strip());
        }

        return Optional.empty();
    }

    /**
     * Convenience method that returns the extracted code or an empty string.
     *
     * @param llmResponse the raw LLM response
     * @return extracted code string, or empty string if not found
     */
    public String extractOrEmpty(String llmResponse) {
        return extract(llmResponse).orElse("");
    }
}
