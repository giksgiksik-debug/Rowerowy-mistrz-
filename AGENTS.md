# Development instructions — Rowerowy Mistrz

These instructions apply to this repository and should be followed for every coding task.

## 1. Before changing code
1. Inspect the relevant source files, current branch, recent commits, and workflow configuration.
2. State the audit findings before proposing broad changes. Do not assume that a file or feature exists without checking it.
3. Make a backup before editing existing files. In GitHub-only workflows, keep changes isolated on a feature branch so the previous commit remains recoverable.
4. Identify the smallest coherent change that solves the problem. Avoid unrelated rewrites.

## 2. Architecture and stack
- Android app: Kotlin, Jetpack Compose, Material 3.
- Prefer a clear separation between UI, domain models, data sources, and persistence.
- Keep composables small, reusable, and state-aware. Hoist state when it has more than one consumer.
- Use Room for structured local data and DataStore for small preferences when persistence is introduced.
- Use stable IDs for lessons, questions, achievements, and progress. Do not persist translated UI labels as primary identifiers.
- Keep Polish learner-facing copy clear and age-appropriate for children aged 9–12.
- Add accessibility semantics, adequate touch targets, contrast, and layouts that adapt to small phones and tablets.
- Treat every quiz as educational content requiring verification. Clearly label practice simulations as non-official.

## 3. Legal and educational accuracy
- Verify current Polish road-safety rules against authoritative sources before encoding rules or test answers.
- Record source URLs and the date checked for legal claims in the content source/metadata.
- Distinguish legal requirements from recommendations and pedagogical simplifications.
- Never invent an official exam format, passing threshold, or legal requirement.
- Re-check rules that may change, including child helmet requirements and age-specific bicycle rules.

## 4. Build and verification
- Do not claim the project builds unless a real CI result supports that claim.
- Build APKs through GitHub Actions. Do not ask for local Gradle/Java builds as a prerequisite.
- For each change, review the complete diff and check whitespace/errors (git diff --check or equivalent).
- Run unit tests and assemble the debug APK in CI. If CI fails, inspect the failing task/log and fix the cause before declaring completion.
- Preserve the APK as a downloadable workflow artifact; never claim an APK exists before the workflow produces it.

## 5. Git discipline
- Do not commit directly to main during development.
- Work on a named feature branch; keep commits focused and messages descriptive.
- Do not overwrite/delete existing work without inspecting it first.
- Do not commit generated build output, local SDK paths, credentials, signing keys, or user data.
- Before opening a pull request, inspect changed paths and verify that only intended files are included.

## 6. Workflow for each task
1. Audit current state and restate scope.
2. Plan the smallest safe implementation.
3. Make a backup / preserve a recoverable commit.
4. Implement.
5. Review changed files, imports, nullability, state handling, accessibility, and edge cases.
6. Run static checks/tests/build in GitHub Actions.
7. Inspect CI results and artifact.
8. Report exactly what changed, what was verified, any unresolved issue, and the branch/PR links.

## 7. First-screen scope
The initial home screen is a foundation, not the complete app. Keep learning modules clearly marked by readiness. Do not fake progress, store user data without a persistence design, or present placeholder material as verified curriculum.
