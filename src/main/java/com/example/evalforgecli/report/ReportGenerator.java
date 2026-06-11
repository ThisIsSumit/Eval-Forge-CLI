package com.example.evalforgecli.report;

import com.example.evalforgecli.model.EvalResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Writes evaluation results to reports/eval_report.json
 * and prints a summary table to stdout.
 */
public class ReportGenerator {

    private static final String REPORTS_DIR = "reports";
    private static final String REPORT_FILE = REPORTS_DIR + File.separator + "eval_report.json";

    private final ObjectMapper objectMapper;

    public ReportGenerator() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Writes the full results list to JSON and prints the summary table.
     *
     * @param results list of EvalResult objects to report
     */
    public void generate(List<EvalResult> results) {
        ensureReportsDirExists();
        writeJsonReport(results);
        printSummaryTable(results);
    }

    private void ensureReportsDirExists() {
        File dir = new File(REPORTS_DIR);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                System.out.println("[INFO] Created reports/ directory.");
            }
        }
    }

    private void writeJsonReport(List<EvalResult> results) {
        try {
            objectMapper.writeValue(new File(REPORT_FILE), results);
            System.out.println("\n[INFO] Report written to: " + REPORT_FILE);
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to write JSON report: " + e.getMessage());
        }
    }

    private void printSummaryTable(List<EvalResult> results) {
        System.out.println();
        System.out.println("╔════════╦════════════╦═════════════╦═══════╦════════╦═════════╦═════════╗");
        System.out.println("║ ID     ║ Difficulty ║ Correctness ║ Style ║  Edge  ║  Total  ║ Verdict ║");
        System.out.println("╠════════╬════════════╬═════════════╬═══════╬════════╬═════════╬═════════╣");

        for (EvalResult result : results) {
            String id          = padRight(result.getPromptId(), 6);
            String difficulty  = padRight(result.getDifficulty(), 10);
            String correctness = padLeft(String.valueOf(result.getCorrectnessScore()), 11);
            String style       = padLeft(String.valueOf(result.getStyleScore()), 5);
            String edge        = padLeft(String.valueOf(result.getEdgeCaseScore()), 6);
            String total       = padLeft(String.format("%.1f", result.getTotalScore()), 7);
            String verdict     = padRight(result.getVerdict(), 7);

            System.out.printf("║ %s ║ %s ║ %s  ║ %s ║ %s  ║ %s  ║ %s ║%n",
                id, difficulty, correctness, style, edge, total, verdict);
        }

        System.out.println("╚════════╩════════════╩═════════════╩═══════╩════════╩═════════╩═════════╝");

        // Summary line
        long passCount = results.stream().filter(r -> "PASS".equals(r.getVerdict())).count();
        long failCount = results.size() - passCount;
        double avgTotal = results.stream().mapToDouble(EvalResult::getTotalScore).average().orElse(0.0);

        System.out.printf("%n[SUMMARY] %d evaluated | %d PASS | %d FAIL | Avg Total Score: %.1f%n%n",
            results.size(), passCount, failCount, avgTotal);
    }

    private String padRight(String text, int width) {
        if (text == null) text = "";
        return String.format("%-" + width + "s", text.length() > width ? text.substring(0, width) : text);
    }

    private String padLeft(String text, int width) {
        if (text == null) text = "";
        return String.format("%" + width + "s", text.length() > width ? text.substring(0, width) : text);
    }
}
