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
- [x] Confirm initial debug APK install and smoke test on device (minor UI polish and large-font/tablet verification remain tracked in Stage 7).
- [x] Add unit tests for the learning-module catalog.
- [x] Confirm the first debug APK artifact was produced by a successful CI run.

## Stage 2 — Lesson/domain model
- [x] Define stable IDs and data models for signs, rules, lessons, sections, sources, and questions.
- [x] Separate educational content models from Compose UI.
- [x] Model source title, publisher, HTTPS URL, and last-checked date for sourced content.
- [x] Validate unique IDs, references, and question answer integrity.
- [x] Define official sign families, learning priorities, and the bicycle-learning scope in `docs/ROAD_SIGN_CATALOG.md`.
- [x] Verify core cyclist-relevant sign meanings against the consolidated regulation and the 2026 amendment; correct obsolete E/F codes.
- [x] Verify the 2026 helmet mandate for cyclists under 16 (`Dz.U. 2025 poz. 1676`, Art. 33 ust. 1b PoRD, effective 3 June 2026) and encode it in rules, lessons, and questions.
- [x] Add a source-linked text-only starter sign catalog, two lessons, and training questions.
- [ ] Transcribe and verify every remaining official sign variant and plate from the current legal annex before claiming a complete national inventory.
- [ ] Compare all sign illustrations against the current technical annex and confirm permitted asset use.
- [ ] Verify the exact current karta rowerowa exam scope from official education materials.
- [x] Populate the app with an initial Polish-language, source-linked sign curriculum (102 signs, 7 auxiliary elements, 5 lessons); keep records in `LEGAL_TEXT_REVIEWED` status until full graphic and legal review are complete.
- [ ] Complete graphic assets, full legal inventory, and final editorial review before marking content READY.

## Stage 3 — Road-sign learning
- [x] Prepare a source-linked starter catalog with 40+ sign records, two lesson sequences, and ten recognition questions.
- [x] Build reusable sign cards, lesson navigation, sign detail views, and category filters in Compose.
- [x] Add a single-choice recognition quiz with answer feedback, explanations, score, and retry.
- [x] Add initial SVG sign illustrations (109 mapped assets), content search, and TalkBack accessibility labels (final legal-artwork reuse review still tracked in Stage 2).
- [ ] Complete per-asset legal-artwork and reuse-rights sign-off for all 109 illustrations.
- [x] Test scoring and question randomization deterministically.

## Stage 4 — Intersection scenarios
- [x] Implement intersection scenarios end-to-end (`IntersectionCatalog`, 2D top-down `IntersectionDiagram`, turn-by-turn `IntersectionLearningScreen`, 10 scenarios).
- [x] Model participants, signs/signals, paths, and right-of-way rules explicitly.
- [x] Validate answers against current official sources.
- [ ] Check drawing performance and touch interaction across small phones and tablets.

## Stage 5 — Training test
- [x] Add a clearly labelled training simulation (`PracticeTestEngine`, `PracticeTestScreen`, 10/20/mistakes-review modes).
- [x] Define score calculation, feedback, retry, and review answers.
- [x] Do not claim official equivalence without authoritative verification.

## Stage 6 — Local persistence and progress
- [x] Implement on-device progress persistence (`SharedPreferencesProgressRepository` + `LearningProgressCodec` with unit tests) for v1.0 MVP.
- [x] Distinguish locally stored progress from session-only prototype state (plus reset option in `AppInfoScreen`).
- [ ] Introduce Room and DataStore (with migration from `progress_v1`) when structured relational analytics or preferences grow in v1.1+.

## Stage 7 — Polish, accessibility, and release readiness
- [ ] Review dynamic text size, TalkBack labels, contrast, touch targets, and tablet layouts on target devices.
- [ ] Review privacy/data minimization and all dependencies.
- [x] Remove unreferenced SVG assets from `app/src/main/assets/road_signs/` to keep the APK lean.
- [ ] Verify release build (`assembleRelease` with R8/ProGuard) and CI tests for each release candidate.
- [ ] Prepare release signing and Play Console requirements only when the user explicitly chooses to publish.

## Definition of done
A stage is complete only when the acceptance criteria are met, changed files are reviewed, CI results are inspected, and the report clearly separates verified facts from unresolved work.
