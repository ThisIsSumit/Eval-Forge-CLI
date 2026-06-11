package com.example.evalforgecli.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/**
 * Holds the complete evaluation result for a single prompt.
 * Includes scores from all three evaluators plus a computed total and verdict.
 */
public class EvalResult {

    @JsonProperty("promptId")
    private String promptId;

    @JsonProperty("promptText")
    private String promptText;

    @JsonProperty("difficulty")
    private String difficulty;

    @JsonProperty("llmModel")
    private String llmModel;

    @JsonProperty("rawResponse")
    private String rawResponse;

    @JsonProperty("extractedCode")
    private String extractedCode;

    @JsonProperty("correctnessScore")
    private int correctnessScore;

    @JsonProperty("correctnessReason")
    private String correctnessReason;

    @JsonProperty("styleScore")
    private int styleScore;

    @JsonProperty("styleReason")
    private String styleReason;

    @JsonProperty("edgeCaseScore")
    private int edgeCaseScore;

    @JsonProperty("edgeCaseReason")
    private String edgeCaseReason;

    @JsonProperty("totalScore")
    private double totalScore;

    @JsonProperty("verdict")
    private String verdict;

    @JsonProperty("timestamp")
    private String timestamp;

    // Default constructor for Jackson
    public EvalResult() {}

    /**
     * Computes the weighted total score:
     * correctness = 50%, style = 25%, edgeCase = 25%
     * Sets verdict to PASS if totalScore >= 60, else FAIL.
     */
    public void computeTotalAndVerdict() {
        this.totalScore = (correctnessScore * 0.50) + (styleScore * 0.25) + (edgeCaseScore * 0.25);
        this.totalScore = Math.round(this.totalScore * 100.0) / 100.0;
        this.verdict = (this.totalScore >= 60.0) ? "PASS" : "FAIL";
        this.timestamp = Instant.now().toString();
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public String getPromptId() { return promptId; }
    public void setPromptId(String promptId) { this.promptId = promptId; }

    public String getPromptText() { return promptText; }
    public void setPromptText(String promptText) { this.promptText = promptText; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getLlmModel() { return llmModel; }
    public void setLlmModel(String llmModel) { this.llmModel = llmModel; }

    public String getRawResponse() { return rawResponse; }
    public void setRawResponse(String rawResponse) { this.rawResponse = rawResponse; }

    public String getExtractedCode() { return extractedCode; }
    public void setExtractedCode(String extractedCode) { this.extractedCode = extractedCode; }

    public int getCorrectnessScore() { return correctnessScore; }
    public void setCorrectnessScore(int correctnessScore) { this.correctnessScore = correctnessScore; }

    public String getCorrectnessReason() { return correctnessReason; }
    public void setCorrectnessReason(String correctnessReason) { this.correctnessReason = correctnessReason; }

    public int getStyleScore() { return styleScore; }
    public void setStyleScore(int styleScore) { this.styleScore = styleScore; }

    public String getStyleReason() { return styleReason; }
    public void setStyleReason(String styleReason) { this.styleReason = styleReason; }

    public int getEdgeCaseScore() { return edgeCaseScore; }
    public void setEdgeCaseScore(int edgeCaseScore) { this.edgeCaseScore = edgeCaseScore; }

    public String getEdgeCaseReason() { return edgeCaseReason; }
    public void setEdgeCaseReason(String edgeCaseReason) { this.edgeCaseReason = edgeCaseReason; }

    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) { this.totalScore = totalScore; }

    public String getVerdict() { return verdict; }
    public void setVerdict(String verdict) { this.verdict = verdict; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}
