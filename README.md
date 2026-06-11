# Eval Forge CLI

A CLI tool that automatically evaluates LLM-generated responses to Java coding prompts across three dimensions: correctness (compilation + concept coverage), code style, and edge case handling. Results are written to a JSON report and printed as a formatted summary table.

## Setup

```bash
# 1. Clone and enter the project
git clone <repo-url>
cd eval-forge-cli

# 2. Copy the example env file and fill in your OpenRouter key
cp .env.example .env
# Edit .env — set OPENROUTER_API_KEY to your key from https://openrouter.com/keys

# 3. Compile
mvn compile

# 4. Run
mvn exec:java
```

### .env values

| Variable              | Description                                      | Example                                 |
|-----------------------|--------------------------------------------------|-----------------------------------------|
| `OPENROUTER_API_KEY`  | Your OpenRouter API key                          | `sk-or-v1-...`                          |
| `OPENROUTER_MODEL`    | Model identifier on OpenRouter                   | `mistralai/mistral-7b-instruct`         |
| `OPENROUTER_BASE_URL` | OpenRouter base URL (rarely needs changing)      | `https://openrouter.ai/api/v1`          |

Other free/cheap models to try: `google/gemma-3-12b-it:free`, `meta-llama/llama-3.1-8b-instruct:free`

## Running Tests

```bash
mvn test
```

## Sample Console Output

```
╔══════════════════════════════════════╗
║       LLM Eval Harness  v1.0         ║
╚══════════════════════════════════════╝

[INFO] Loaded config. Model: mistralai/mistral-7b-instruct
[INFO] Loaded 3 prompt(s) from prompts/java_prompts.json

[1/3] Evaluating prompt: p001 (medium)
       Write a Java method to reverse a linked list iteratively.
[INFO]  LLM response received (842 chars)
[INFO]  Extracted 18 lines of code
[INFO]  Scores → Correctness: 80 | Style: 60 | EdgeCase: 67

[2/3] Evaluating prompt: p002 (easy)
       Write a Java method to check if a string is a palindrome. Handle null and empty...
[INFO]  LLM response received (721 chars)
[INFO]  Extracted 14 lines of code
[INFO]  Scores → Correctness: 90 | Style: 80 | EdgeCase: 100

[3/3] Evaluating prompt: p003 (easy)
       Write a Java method that returns the nth Fibonacci number using dynamic programm...
[INFO]  LLM response received (634 chars)
[INFO]  Extracted 12 lines of code
[INFO]  Scores → Correctness: 80 | Style: 60 | EdgeCase: 33

[INFO] Report written to: reports/eval_report.json

╔════════╦════════════╦═════════════╦═══════╦════════╦═════════╦═════════╗
║ ID     ║ Difficulty ║ Correctness ║ Style ║  Edge  ║  Total  ║ Verdict ║
╠════════╬════════════╬═════════════╬═══════╬════════╬═════════╬═════════╣
║ p001   ║ medium     ║          80 ║    60 ║     67 ║    71.8 ║ PASS    ║
║ p002   ║ easy       ║          90 ║    80 ║    100 ║    90.0 ║ PASS    ║
║ p003   ║ easy       ║          80 ║    60 ║     33 ║    63.3 ║ PASS    ║
╚════════╩════════════╩═════════════╩═══════╩════════╩═════════╩═════════╝

[SUMMARY] 3 evaluated | 3 PASS | 0 FAIL | Avg Total Score: 75.0
```

## Sample `reports/eval_report.json` Snippet

```json
[
  {
    "promptId" : "p001",
    "promptText" : "Write a Java method to reverse a linked list iteratively.",
    "difficulty" : "medium",
    "llmModel" : "mistralai/mistral-7b-instruct",
    "extractedCode" : "public ListNode reverseList(ListNode head) {\n    ListNode prev = null;\n    ...\n}",
    "correctnessScore" : 80,
    "correctnessReason" : "Score 80/100. Compilation succeeded. Found concept: 'iterative'. Found concept: 'null check'. Missing concept: 'prev pointer'.",
    "styleScore" : 60,
    "styleReason" : "✓ camelCase method names found (+20) | ✓ Comments present (+20) | ✓ All methods are within 30 lines (+20) | ✗ Disallowed single-letter variable names found (-20) | ✓ Meaningful variable names (length > 2) found (+20)",
    "edgeCaseScore" : 67,
    "edgeCaseReason" : "✓ null check present (+34) | ✗ No empty check found (-33) | ✓ negative/zero input check present (+33)",
    "totalScore" : 71.75,
    "verdict" : "PASS",
    "timestamp" : "2025-01-15T10:30:00.123Z"
  }
]
```

## Scoring Weights

| Dimension   | Weight | Max  | Description                                    |
|-------------|--------|------|------------------------------------------------|
| Correctness | 50%    | 100  | Compilation success (70) + concept matches (30)|
| Style       | 25%    | 100  | camelCase, comments, line count, naming         |
| Edge Cases  | 25%    | 100  | null, empty, negative/zero guards               |
| **Total**   |        | 100  | Weighted average — PASS if ≥ 60                |

## Adding More Prompts

Edit `prompts/java_prompts.json` and add entries following the existing schema. The tool picks them all up automatically on next run.
