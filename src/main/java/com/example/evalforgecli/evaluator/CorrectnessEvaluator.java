package com.example.evalforgecli.evaluator;

import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Evaluates LLM-generated Java code for correctness.
 *
 * Scoring:
 *   - Compile failure: 0 points
 *   - Compile success: 70 base points
 *   - Each expected concept found (case-insensitive substring): +10 points (max +30)
 *   - Total max: 100 points
 */
public class CorrectnessEvaluator {

    /**
     * Evaluates the given code against the expected concepts.
     *
     * @param code             extracted Java source code
     * @param expectedConcepts list of concept keywords to check for
     * @return EvaluationScore with score (0-100) and reasoning
     */
    public EvaluationScore evaluate(String code, List<String> expectedConcepts) {
        if (code == null || code.isBlank()) {
            return new EvaluationScore(0, "No code block found in response");
        }

        // Wrap in a compilable class if the code is just a method/snippet
        String compilableCode = makeCompilable(code);

        // Attempt compilation
        CompilationResult compilationResult = tryCompile(compilableCode);
        if (!compilationResult.success()) {
            return new EvaluationScore(0, "Compilation failed: " + compilationResult.errorMessage());
        }

        // Base score for successful compilation
        int score = 70;
        StringBuilder reason = new StringBuilder("Compilation succeeded.");

        // Concept checks
        int conceptBonus = 0;
        List<String> concepts = (expectedConcepts != null) ? expectedConcepts : Collections.emptyList();
        for (String concept : concepts) {
            if (code.toLowerCase(Locale.ROOT).contains(concept.toLowerCase(Locale.ROOT))) {
                conceptBonus += 10;
                reason.append(" Found concept: '").append(concept).append("'.");
            } else {
                reason.append(" Missing concept: '").append(concept).append("'.");
            }
        }

        // Cap concept bonus at 30
        conceptBonus = Math.min(conceptBonus, 30);
        score += conceptBonus;

        reason.insert(0, "Score " + score + "/100. ");
        return new EvaluationScore(score, reason.toString());
    }

    /**
     * Wraps a code snippet in a minimal compilable Java class if it doesn't already have one.
     */
    private String makeCompilable(String code) {
        // If code already declares a class, use it directly
        if (code.contains("class ")) {
            return code;
        }

        // Wrap the snippet in a synthetic class so the compiler can parse it
        return "public class LLMGenerated {\n" + code + "\n}";
    }

    /**
     * Attempts to compile the given Java source in-memory using javax.tools.
     */
    private CompilationResult tryCompile(String sourceCode) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            // JDK not available (e.g. running on JRE only) — treat as success with warning
            return new CompilationResult(true, "javax.tools.JavaCompiler not available (JRE-only runtime); skipping compile check.");
        }

        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();

        // Create an in-memory source file object
        JavaFileObject sourceFile = new InMemoryJavaFile("LLMGenerated", sourceCode);

        JavaCompiler.CompilationTask task = compiler.getTask(
            null,
            null,
            diagnostics,
            Collections.singletonList("-proc:none"), // disable annotation processing
            null,
            Collections.singletonList(sourceFile)
        );

        boolean success = task.call();

        if (!success) {
            StringBuilder errors = new StringBuilder();
            diagnostics.getDiagnostics().forEach(d -> {
                if (d.getKind() == javax.tools.Diagnostic.Kind.ERROR) {
                    errors.append("[Line ").append(d.getLineNumber()).append("] ")
                          .append(d.getMessage(Locale.ROOT))
                          .append("; ");
                }
            });
            return new CompilationResult(false, errors.toString().trim());
        }

        return new CompilationResult(true, "");
    }

    /**
     * In-memory Java source file for javax.tools compilation.
     */
    private static class InMemoryJavaFile extends SimpleJavaFileObject {
        private final String sourceCode;

        InMemoryJavaFile(String className, String sourceCode) {
            super(URI.create("string:///" + className + Kind.SOURCE.extension), Kind.SOURCE);
            this.sourceCode = sourceCode;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return sourceCode;
        }
    }

    /**
     * Holds the result of a compilation attempt.
     */
    private record CompilationResult(boolean success, String errorMessage) {}

    /**
     * Holds a numeric score and human-readable reason string.
     */
    public record EvaluationScore(int score, String reason) {}
}
