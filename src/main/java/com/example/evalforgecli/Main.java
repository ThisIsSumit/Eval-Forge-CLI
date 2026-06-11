package com.example.evalforgecli;

import com.example.evalforgecli.client.OpenRouterClient;
import com.example.evalforgecli.client.OpenRouterClient.OpenRouterException;
import com.example.evalforgecli.config.EnvConfig;
import com.example.evalforgecli.evaluator.CorrectnessEvaluator;
import com.example.evalforgecli.evaluator.EdgeCaseEvaluator;
import com.example.evalforgecli.evaluator.StyleEvaluator;
import com.example.evalforgecli.extractor.CodeExtractor;
import com.example.evalforgecli.model.EvalResult;
import com.example.evalforgecli.model.Prompt;
import com.example.evalforgecli.report.ReportGenerator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Entry point for the EVAL FORGE CLI  tool.
 *
 * Orchestrates: env loading → prompt reading → LLM calls → evaluation → reporting.
 */
public class Main {

    private static final String PROMPTS_FILE = "prompts/java_prompts.json";

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║       EVAL FORGE CLI  v1.0         ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println();

        // ── Step 1: Load environment configuration ────────────────────────────
        EnvConfig config;
        try {
            config = new EnvConfig();
            System.out.println("[INFO] Loaded config. Model: " + config.getModel());
        } catch (RuntimeException e) {
            System.err.println("[FATAL] " + e.getMessage());
            System.exit(1);
            return;
        }

        // ── Step 2: Load prompts from JSON ────────────────────────────────────
        List<Prompt> prompts;
        try {
            prompts = loadPrompts();
            System.out.println("[INFO] Loaded " + prompts.size() + " prompt(s) from " + PROMPTS_FILE);
        } catch (IOException e) {
            System.err.println("[FATAL] Could not load prompts file: " + e.getMessage());
            System.exit(1);
            return;
        }

        // ── Step 3: Initialize components ─────────────────────────────────────
        OpenRouterClient llmClient      = new OpenRouterClient(config);
        CodeExtractor    extractor      = new CodeExtractor();
        CorrectnessEvaluator correctnessEval = new CorrectnessEvaluator();
        StyleEvaluator   styleEval      = new StyleEvaluator();
        EdgeCaseEvaluator edgeEval      = new EdgeCaseEvaluator();
        ReportGenerator  reporter       = new ReportGenerator();

        List<EvalResult> results = new ArrayList<>();

        // ── Step 4: Evaluate each prompt ──────────────────────────────────────
        for (int i = 0; i < prompts.size(); i++) {
            Prompt prompt = prompts.get(i);
            System.out.printf("%n[%d/%d] Evaluating prompt: %s (%s)%n",
                    i + 1, prompts.size(), prompt.getId(), prompt.getDifficulty());
            System.out.println("       " + truncate(prompt.getPrompt()));

            // ── 4a: Call LLM ─────────────────────────────────────────────────
            String rawResponse;
            try {
                rawResponse = llmClient.sendPrompt(prompt.getPrompt());
                System.out.println("[INFO]  LLM response received (" + rawResponse.length() + " chars)");
            } catch (OpenRouterException e) {
                System.err.println("[ERROR] OpenRouter API error for prompt " + prompt.getId() + ": " + e.getMessage());
                System.err.println("[INFO]  Skipping prompt " + prompt.getId() + " and continuing...");
                continue;
            }

            // ── 4b: Extract Java code block ───────────────────────────────────
            String extractedCode = extractor.extractOrEmpty(rawResponse);
            if (extractedCode.isBlank()) {
                System.out.println("[WARN]  No code block found in response for prompt " + prompt.getId());
            } else {
                System.out.println("[INFO]  Extracted " + extractedCode.split("\n").length + " lines of code");
            }

            // ── 4c: Run evaluators ────────────────────────────────────────────
            CorrectnessEvaluator.EvaluationScore correctness =
                    correctnessEval.evaluate(extractedCode, prompt.getExpectedConcepts());

            CorrectnessEvaluator.EvaluationScore style =
                    styleEval.evaluate(extractedCode);

            CorrectnessEvaluator.EvaluationScore edge =
                    edgeEval.evaluate(extractedCode);

            System.out.printf("[INFO]  Scores → Correctness: %d | Style: %d | EdgeCase: %d%n",
                    correctness.score(), style.score(), edge.score());

            // ── 4d: Build EvalResult ─────────────────────────────────────────
            EvalResult result = new EvalResult();
            result.setPromptId(prompt.getId());
            result.setPromptText(prompt.getPrompt());
            result.setDifficulty(prompt.getDifficulty());
            result.setLlmModel(config.getModel());
            result.setRawResponse(rawResponse);
            result.setExtractedCode(extractedCode.isBlank() ? null : extractedCode);
            result.setCorrectnessScore(correctness.score());
            result.setCorrectnessReason(correctness.reason());
            result.setStyleScore(style.score());
            result.setStyleReason(style.reason());
            result.setEdgeCaseScore(edge.score());
            result.setEdgeCaseReason(edge.reason());
            result.computeTotalAndVerdict();

            results.add(result);
        }

        // ── Step 5: Generate report ────────────────────────────────────────────
        if (results.isEmpty()) {
            System.out.println("\n[WARN] No results to report. All prompts may have been skipped due to API errors.");
        } else {
            reporter.generate(results);
        }
    }

    private static List<Prompt> loadPrompts() throws IOException {
        File promptsFile = new File(PROMPTS_FILE);
        if (!promptsFile.exists()) {
            throw new IOException("Prompts file not found: " + PROMPTS_FILE +
                    ". Expected at project root under prompts/java_prompts.json");
        }
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(promptsFile, new TypeReference<List<Prompt>>() {});
    }

    private static String truncate(String text) {
        if (text == null) return "";
        return text.length() <= 80 ? text : text.substring(0, 80) + "...";
    }
}
