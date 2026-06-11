package com.example.evalforgecli.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents a single evaluation prompt loaded from java_prompts.json.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Prompt {

    @JsonProperty("id")
    private String id;

    @JsonProperty("prompt")
    private String prompt;

    @JsonProperty("expected_concepts")
    private List<String> expectedConcepts;

    @JsonProperty("test_cases")
    private List<TestCase> testCases;

    @JsonProperty("difficulty")
    private String difficulty;

    // Default constructor for Jackson
    public Prompt() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public List<String> getExpectedConcepts() {
        return expectedConcepts;
    }

    public void setExpectedConcepts(List<String> expectedConcepts) {
        this.expectedConcepts = expectedConcepts;
    }

    public List<TestCase> getTestCases() {
        return testCases;
    }

    public void setTestCases(List<TestCase> testCases) {
        this.testCases = testCases;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    @Override
    public String toString() {
        return "Prompt{id='" + id + "', difficulty='" + difficulty + "', prompt='" +
               (prompt != null && prompt.length() > 50 ? prompt.substring(0, 50) + "..." : prompt) + "'}";
    }
}
