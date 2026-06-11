package com.example.evalforgecli.evaluator;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates whether LLM-generated Java code handles common edge cases.
 *
 * Scoring:
 *   - null check present ("== null" or "!= null"):   +34 points
 *   - empty check (".isEmpty()" or ".length() == 0"): +33 points
 *   - negative/zero input ("< 0" or "== 0"):          +33 points
 *   Total: 0–100 points
 */
public class EdgeCaseEvaluator {

    /**
     * Evaluates edge case handling in the given Java code.
     *
     * @param code the extracted Java source code
     * @return EvaluationScore with score (0-100) and detailed reasoning
     */
    public CorrectnessEvaluator.EvaluationScore evaluate(String code) {
        if (code == null || code.isBlank()) {
            return new CorrectnessEvaluator.EvaluationScore(0, "No code to evaluate edge cases for.");
        }

        int score = 0;
        List<String> reasons = new ArrayList<>();

        // ── Check 1: null guard ───────────────────────────────────────────────
        if (code.contains("== null") || code.contains("!= null")) {
            score += 34;
            reasons.add("✓ null check present (+34)");
        } else {
            reasons.add("✗ No null check found (-34)");
        }

        // ── Check 2: empty string/collection guard ────────────────────────────
        if (code.contains(".isEmpty()") || code.contains(".length() == 0")) {
            score += 33;
            reasons.add("✓ empty check present (+33)");
        } else {
            reasons.add("✗ No empty check found (-33)");
        }

        // ── Check 3: negative/zero input guard ────────────────────────────────
        if (code.contains("< 0") || code.contains("== 0")) {
            score += 33;
            reasons.add("✓ negative/zero input check present (+33)");
        } else {
            reasons.add("✗ No negative/zero input check found (-33)");
        }

        return new CorrectnessEvaluator.EvaluationScore(score, String.join(" | ", reasons));
    }
}
