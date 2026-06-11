package com.example.evalforgecli.evaluator;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Evaluates the style quality of LLM-generated Java code.
 *
 * Scoring criteria (20 points each, total 100):
 *   1. camelCase method names present
 *   2. At least one comment (// or /*)
 *   3. No method body longer than 30 lines
 *   4. No single-letter variable names (except i, j, k, n)
 *   5. Meaningful variable names (length > 2 for non-loop vars)
 */
public class StyleEvaluator {

    // Matches a method signature: optional modifiers, return type, methodName(...)
    private static final Pattern METHOD_SIGNATURE = Pattern.compile(
        "(?:public|private|protected|static|final|synchronized|\\s)+\\s+\\w+\\s+(\\w+)\\s*\\("
    );

    // camelCase: starts lowercase, has at least one uppercase letter in the middle
    private static final Pattern CAMEL_CASE = Pattern.compile("^[a-z][a-zA-Z0-9]*[A-Z][a-zA-Z0-9]*$");

    // Single-letter variables that are disallowed (not i, j, k, n)
    private static final Pattern SINGLE_LETTER_VAR = Pattern.compile(
        "\\b([a-hm-z])\\s*[=,;(]"  // single letter followed by assignment/delimiter
    );

    // Variable declarations: type varName = ...
    private static final Pattern VAR_DECLARATION = Pattern.compile(
        "\\b(?:int|long|String|boolean|double|float|char|List|Map|Set|Object|var)\\s+(\\w+)"
    );

    // Loop variable keywords
    private static final java.util.Set<String> LOOP_VARS = java.util.Set.of("i", "j", "k", "n");

    /**
     * Evaluates code style and returns a score from 0 to 100.
     *
     * @param code the extracted Java code
     * @return EvaluationScore with score and detailed reasoning
     */
    public CorrectnessEvaluator.EvaluationScore evaluate(String code) {
        if (code == null || code.isBlank()) {
            return new CorrectnessEvaluator.EvaluationScore(0, "No code to evaluate style for.");
        }

        int score = 0;
        List<String> reasons = new ArrayList<>();

        // ── Criterion 1: camelCase method names ──────────────────────────────
        if (hasCamelCaseMethodNames(code)) {
            score += 20;
            reasons.add("✓ camelCase method names found (+20)");
        } else {
            reasons.add("✗ No camelCase method names detected (-20)");
        }

        // ── Criterion 2: At least one comment ────────────────────────────────
        if (code.contains("//") || code.contains("/*")) {
            score += 20;
            reasons.add("✓ Comments present (+20)");
        } else {
            reasons.add("✗ No comments found (-20)");
        }

        // ── Criterion 3: No method longer than 30 lines ──────────────────────
        if (!hasLongMethods(code)) {
            score += 20;
            reasons.add("✓ All methods are within 30 lines (+20)");
        } else {
            reasons.add("✗ One or more methods exceed 30 lines (-20)");
        }

        // ── Criterion 4: No disallowed single-letter variables ────────────────
        if (!hasBadSingleLetterVars(code)) {
            score += 20;
            reasons.add("✓ No disallowed single-letter variable names (+20)");
        } else {
            reasons.add("✗ Disallowed single-letter variable names found (-20)");
        }

        // ── Criterion 5: Meaningful variable names (length > 2) ───────────────
        if (hasMeaningfulVariableNames(code)) {
            score += 20;
            reasons.add("✓ Meaningful variable names (length > 2) found (+20)");
        } else {
            reasons.add("✗ Variable names are too short or absent (-20)");
        }

        return new CorrectnessEvaluator.EvaluationScore(score, String.join(" | ", reasons));
    }

    private boolean hasCamelCaseMethodNames(String code) {
        Matcher matcher = METHOD_SIGNATURE.matcher(code);
        while (matcher.find()) {
            String methodName = matcher.group(1);
            if (CAMEL_CASE.matcher(methodName).matches()) {
                return true;
            }
        }
        return false;
    }

    private boolean hasLongMethods(String code) {
        // Split by opening braces to approximate method bodies
        String[] lines = code.split("\\n");
        int braceDepth = 0;
        int methodStartLine = -1;
        int lineNumber = 0;

        for (String line : lines) {
            lineNumber++;
            for (char ch : line.toCharArray()) {
                if (ch == '{') {
                    braceDepth++;
                    if (braceDepth == 2) {
                        // Entering a method body (depth 2 = inside class, inside method)
                        methodStartLine = lineNumber;
                    }
                } else if (ch == '}') {
                    if (braceDepth == 2 && methodStartLine >= 0) {
                        int methodLength = lineNumber - methodStartLine;
                        if (methodLength > 30) {
                            return true; // Found a method longer than 30 lines
                        }
                        methodStartLine = -1;
                    }
                    braceDepth = Math.max(0, braceDepth - 1);
                }
            }
        }
        return false;
    }

    private boolean hasBadSingleLetterVars(String code) {
        // Remove string literals and comments to avoid false positives
        String sanitized = removeStringsAndComments(code);
        Matcher matcher = SINGLE_LETTER_VAR.matcher(sanitized);
        while (matcher.find()) {
            String varName = matcher.group(1);
            if (!LOOP_VARS.contains(varName)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasMeaningfulVariableNames(String code) {
        Matcher matcher = VAR_DECLARATION.matcher(code);
        while (matcher.find()) {
            String varName = matcher.group(1);
            if (!LOOP_VARS.contains(varName) && varName.length() > 2) {
                return true;
            }
        }
        return false;
    }

    /**
     * Strips string literals and line comments to avoid false positive matches.
     */
    private String removeStringsAndComments(String code) {
        // Remove string literals
        String noStrings = code.replaceAll("\"[^\"]*\"", "\"\"");
        // Remove line comments
        String noLineComments = noStrings.replaceAll("//[^\n]*", "");
        // Remove block comments
        return noLineComments.replaceAll("/\\*.*?\\*/", "");
    }
}
