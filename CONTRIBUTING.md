# Contributing

Thanks for helping improve GitHub App. This page covers the workflow; project details live in
[README.md](README.md), and the architecture, code and testing rules in [AGENTS.md](AGENTS.md) apply to every
contributor, not only to AI agents.

## Issues

- Report bugs with the **Bug report** template ([`bug_report.md`](.github/ISSUE_TEMPLATE/bug_report.md)), and propose
  features or tasks with the **Feature / Task** template ([`template.md`](.github/ISSUE_TEMPLATE/template.md)). GitHub
  offers both under **New issue**.
- Report security problems privately, as described in [SECURITY.md](SECURITY.md), never in a public issue.
- For larger changes, open an issue before you start, so the scope can be agreed on first.

## Setup

Check the [requirements](README.md#requirements), then follow [Build and Run](README.md#build-and-run). Debug variants
need no extra setup. Release variants need signing passwords that only the maintainer has.

## Branches and pull requests

1. Create a branch from `develop` (in your fork, if you don't have write access).
2. Keep the change focused on one issue, and add or update tests for changed behavior.
3. Update `README.md` and `AGENTS.md` when the change affects what they describe.
4. [Run the checks](#checks-before-pushing).
5. Open a pull request into `develop`, fill in the template and link the issue.

The [PR checks](README.md#github-actions) must pass before merging. Pull requests from forks don't get the signing
secrets, so their `build-free` and `build-paid` jobs fail; the maintainer checks those builds instead.

## Checks before pushing

In [Claude Code](https://claude.com/claude-code), `/verify` runs all of the checks below and reports each result.
Without it, run the same commands yourself:

```bash
# ktlint, detekt, Android Lint, XML format, SQLDelight migrations and Compose stability
./gradlew ktlintCheck detekt lint xmlFormatCheck verifySqlDelightMigration \
  devFreeDebugStabilityCheck debugStabilityCheck --continue

# Debug builds of the two variants CI builds as release
./gradlew assembleProdFreeDebug assembleProdPaidDebug --continue

# Unit, Konsist and build-logic tests
./gradlew test :build-logic:convention:test --continue
```

`./gradlew ktlintFormat` fixes most ktlint findings. If the Compose stability check fails, see
[Compose stability check](README.md#compose-stability-check). CI builds release variants with R8, which the debug
builds above don't cover.
