# Rowerowy Mistrz — Technical Specification (foundation v2.0)

**Status:** implementation foundation; curriculum, legal content, and full visual system require staged validation.  
**Platform:** Android phones and tablets.  
**Audience:** children aged 9–12 preparing for the Polish karta rowerowa.

## 1. Product goal
Teach bicycle road-safety rules with short lessons, visual scenarios, interactive practice, and a training test. Learning should be friendly to children while remaining legally accurate and transparent about what is practice versus official assessment.

## 2. MVP scope
1. Home dashboard with learning entry points and honest progress status.
2. Road-sign lessons and recognition practice.
3. Intersection and right-of-way scenarios.
4. Training quiz with answers and explanations.
5. Local progress and preferences.
6. Accessibility, responsive phone/tablet layouts, and basic privacy disclosures.

Not in the first vertical slice: online accounts, social features, ads, cloud sync, or claims of official certification.

## 3. Technical baseline
- Kotlin, Jetpack Compose, Material 3.
- minSdk = 26, compileSdk = 36, targetSdk = 36.
- UI state separated from domain rules and persistence.
- Room for structured lessons/questions/progress; DataStore for simple settings.
- Keep content definitions independent of composable UI so facts can be reviewed and tests can cover rule logic.
- Build and test through GitHub Actions; APK delivered as a workflow artifact.

## 4. Navigation and home screen
The home screen should provide:
- clear product identity and a short welcome message;
- the primary action to continue learning;
- learning entry points for signs, intersections, and a training test;
- a truthful progress display that distinguishes not-yet-started content from completed lessons;
- consistent back navigation from module screens;
- readable hierarchy, high contrast, sufficiently large touch targets, and layouts that scale to tablets.

Do not display invented completion percentages. Until progress persistence exists, label progress as a prototype or show zero without implying that a user profile has been stored.

## 5. Learning content and validation
- Use authoritative and current Polish legal sources for rules, and retain source URL plus last-checked date with each rule/question.
- The learning content must distinguish a statutory requirement from a safety recommendation.
- Explain why an answer is correct; avoid answer-only drills when explanations are useful.
- Sample screens are illustrative until legal review is complete.
- Any test must be called a training simulation and must not claim to reproduce an official exam's exact question set, structure, or scoring unless independently verified.

## 6. Legal accuracy / child safety
- Verify current Polish age-specific bicycle rules, equipment requirements, and signage from authoritative sources before shipping.
- The helmet requirement for cyclists under 16 is recorded in the project brief as effective from 3 June 2026; verify this and all related implementation details against the published legal act and current official guidance before making it a quiz rule.
- Do not collect personal information from children unless it is essential and an appropriate privacy/legal review is completed.
- No account, advertising SDK, analytics, or network transmission is required for the initial MVP.

## 7. UI and accessibility
- Use a predictable spacing and typography system.
- Design for both portrait phones and wider tablet layouts.
- Avoid conveying meaning through color alone.
- Ensure interactive controls have semantic labels and visible states.
- Keep animation lightweight, synchronized with Compose lifecycle, and avoid unnecessary per-frame recomposition.
- Respect system font scaling and insets.

## 8. Quality gates
A feature is ready only when:
1. Acceptance criteria are defined.
2. UI and domain logic are separated enough to test.
3. Relevant unit tests pass.
4. assembleDebug succeeds in GitHub Actions.
5. No unreviewed errors or warnings are hidden behind a claimed success.
6. Content sources, privacy implications, and accessibility have been reviewed.

## 9. Acceptance criteria for the first vertical slice
- A fresh checkout builds a debug APK in GitHub Actions.
- App launches into the home screen without a crash.
- Primary home actions open a coherent module introduction and return correctly.
- Home screen fits smaller phones with scrolling and does not depend on network access.
- Placeholder progress is not represented as persisted user progress.
- UI text is Polish, consistent, and child-friendly.
