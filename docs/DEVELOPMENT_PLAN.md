# Rowerowy Mistrz — Development Plan

This plan starts from an empty repository. Estimates are planning assumptions, not delivery promises.

## Stage 0 — Foundation and audit
- [x] Create isolated project-foundation branch.
- [x] Add Android project scaffold and GitHub Actions debug build.
- [x] Establish coding instructions, specification, and quality gates.
- [ ] Confirm the first build in CI before expanding features.

## Stage 1 — First vertical slice
- [x] Implement the Polish home dashboard.
- [x] Add lightweight navigation into module introductions and back.
- [ ] Verify layout on small screens and large font settings.
- [x] Add unit tests for the learning-module catalog.
- [ ] Confirm the debug APK artifact is produced by a successful CI run.

## Stage 2 — Lesson/domain model
- [ ] Define stable IDs and data models for signs, rules, lessons, and questions.
- [ ] Separate educational content from Compose UI.
- [ ] Attach authoritative source URL and last-checked date to rule-based content.
- [ ] Review Polish legal claims before showing them as facts to learners.

## Stage 3 — Road-sign learning
- [ ] Build reusable sign cards and short lessons.
- [ ] Add recognition exercises and answer explanations.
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
