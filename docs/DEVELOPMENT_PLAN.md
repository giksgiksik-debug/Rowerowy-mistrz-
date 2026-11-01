# Rowerowy Mistrz — Development Plan

This plan starts from an empty repository. Estimates are planning assumptions, not delivery promises.

## Stage 0 — Foundation and audit
- [x] Create isolated project-foundation branch.
- [x] Add Android project scaffold and GitHub Actions debug build.
- [x] Establish coding instructions, specification, and quality gates.
- [x] Confirm the first build in CI and verify the debug APK artifact.

## Stage 1 — First vertical slice
- [x] Implement the Polish home dashboard.
- [x] Add module introductions and consistent in-app/system Back navigation.
- [ ] Verify layout on a small phone and with large system font settings (device check still required).
- [x] Add unit tests for the learning-module catalog.
- [x] Confirm the first debug APK artifact was produced by a successful CI run.

## Stage 2 — Lesson/domain model
- [x] Define stable IDs and data models for signs, rules, lessons, sections, sources, and questions.
- [x] Separate educational content models from Compose UI.
- [x] Model source title, publisher, HTTPS URL, and last-checked date for sourced content.
- [x] Validate unique IDs, references, and question answer integrity.
- [x] Define official sign families, learning priorities, and the bicycle-learning scope in `docs/ROAD_SIGN_CATALOG.md`.
- [x] Verify core cyclist-relevant sign meanings against the consolidated regulation and the 2026 amendment; correct obsolete E/F codes.
- [x] Add a source-linked text-only starter sign catalog, two lessons, and training questions.
- [ ] Transcribe and verify every remaining official sign variant and plate from the current legal annex before claiming a complete national inventory.
- [ ] Compare all sign illustrations against the current technical annex and confirm permitted asset use.
- [ ] Verify the exact current karta rowerowa exam scope from official education materials.
- [x] Populate the app with an initial Polish-language, source-linked sign curriculum; keep records in text-review status until graphic and curriculum review are complete.
- [ ] Complete graphic assets, full legal inventory, and final editorial review before marking content READY.

## Stage 3 — Road-sign learning
- [x] Prepare a source-linked starter catalog with 40+ sign records, two lesson sequences, and ten recognition questions.
- [x] Build reusable sign cards, lesson navigation, sign detail views, and category filters in Compose.
- [x] Add a single-choice recognition quiz with answer feedback, explanations, score, and retry.
- [ ] Add reviewed official sign illustrations and improve accessibility/content search.
- [ ] Add sign illustrations after legal-artwork and reuse review.
- [ ] Test scoring and question randomization deterministically.

## Stage 4 — Intersection scenarios
- [ ] Implement one complete intersection scenario end-to-end before producing a large catalog.
- [ ] Model participants, signs/signals, paths, and right-of-way rules explicitly.
- [ ] Validate answers against current official sources.
- [ ] Check drawing performance and touch interaction on phones and tablets.

## Stage 5 — Training test
- [ ] Add a clearly labelled training simulation.
- [ ] Define score calculation, feedback, retry, and review answers.
- [ ] Do not claim official equivalence without authoritative verification.

## Stage 6 — Local persistence and progress
- [ ] Introduce Room for structured lesson/question/progress data.
- [ ] Introduce DataStore for preferences.
- [ ] Add migration strategy and tests.
- [ ] Distinguish locally stored progress from session-only prototype state.

## Stage 7 — Polish, accessibility, and release readiness
- [ ] Review dynamic text size, TalkBack labels, contrast, touch targets, and tablet layouts.
- [ ] Review privacy/data minimization and all dependencies.
- [ ] Run CI tests and debug build for each release candidate.
- [ ] Prepare release signing and Play Console requirements only when the user explicitly chooses to publish.

## Definition of done
A stage is complete only when the acceptance criteria are met, changed files are reviewed, CI results are inspected, and the report clearly separates verified facts from unresolved work.
