---
name: verify
description: Run the same checks as the PR checks CI workflow (ktlint, detekt, Android Lint, XML format, SQLDelight migrations, Compose stability, debug builds, unit, Konsist and build-logic tests) and report each result. Use before pushing or opening a pull request.
---

# Verify

Run the checks from `.github/workflows/pr_checks.yml` locally and report each result. Only check: don't edit files,
regenerate lint or stability baselines, or run `ktlintFormat`.

## Run

Run these commands from the repository root, one after another, exactly as written: `.claude/settings.json` allows only
these forms, so don't add flags, pipes or redirects. Run all three even if an earlier one fails. They can take several
minutes, so use a 10-minute timeout or run them in the background and wait for each to finish.

1. Static analysis (CI job `static-analysis`):

   ```bash
   ./gradlew ktlintCheck detekt lint xmlFormatCheck verifySqlDelightMigration devFreeDebugStabilityCheck debugStabilityCheck --continue
   ```

2. Builds (CI jobs `build-free` and `build-paid`, as debug variants because release builds need signing passwords):

   ```bash
   ./gradlew assembleProdFreeDebug assembleProdPaidDebug --continue
   ```

3. Tests (CI job `unit-test`):

   ```bash
   ./gradlew test :build-logic:convention:test --continue
   ```

## Report

`--continue` runs every check that doesn't depend on a failed one, so use the failed task names to decide each result.
If a task did not run because something it depends on failed, report its check as "not run", never as passed.

| Check                 | Tasks                                                       | Reports                                       |
|-----------------------|-------------------------------------------------------------|-----------------------------------------------|
| ktlint                | `ktlintCheck`                                               | `<module>/build/reports/ktlint.html`          |
| detekt                | `detekt`                                                    | `<module>/build/reports/detekt/`              |
| Android Lint          | `lint*`                                                     | `<module>/build/reports/lint-results*`        |
| XML format            | `xmlFormatCheck`                                            | `<module>/build/reports/xml-format.txt`       |
| SQLDelight migrations | `verify*Migration`                                          | none, see the console output                  |
| Compose stability     | `*StabilityCheck`                                           | none, see the console output                  |
| Free debug build      | `:app:assembleProdFreeDebug`                                |                                               |
| Paid debug build      | `:app:assembleProdPaidDebug`                                |                                               |
| Unit tests            | `test*` in all modules except `:konsist` and `:build-logic` | `<module>/build/reports/tests/`               |
| Konsist tests         | `:konsist:test`                                             | `konsist/build/reports/tests/`                |
| build-logic tests     | `:build-logic:convention:test`                              | `build-logic/convention/build/reports/tests/` |

Reply with one table row per check: passed, failed or not run. Below the table, for each failure, give the module, the
file and line or the test name, and the message. Read the report when the console output isn't enough.

Finish with whether the change is ready to push, and note that the R8 release builds run only in CI.
