# Road-sign graphic library

## Purpose

This library supplies the Polish road-sign learning catalogue with consistent, scalable artwork. The app uses Kotlin + Jetpack Compose; the preferred production format is Android VectorDrawable XML in:

`app/src/main/res/drawable-nodpi/`

Resource names are listed in `RoadSignGraphicLibrary.kt`. The manifest is an inventory, not an image collection: an entry is not considered illustrated until the matching drawable exists and has passed review.

## Current scope

- 55 graphic entries corresponding exactly to the current `RoadSignLearningCatalog` starter set.
- Stable resource naming convention: `road_sign_<normalized-code>`.
- Two combined C-13/C-16 layouts are kept as separate artworks.
- Each entry tracks artwork review and reuse-rights verification independently.
- No generic pictogram or code-only badge may be presented as the official sign artwork.

## Source hierarchy

1. Current technical annex to the Polish regulation on detailed technical conditions for road signs and signals (Dz.U. 2019 poz. 2311, with amendments), especially the sign design drawings.
2. Current regulation on road signs and signals (Dz.U. 2019 poz. 2310, with amendments) for official code, designation and legal meaning.
3. A secondary image repository may be used only as a tracing/reference lead. It must not override the current legal drawing.

Known official legal entry points:
- https://eli.gov.pl/api/acts/DU/2019/2311/text.html
- https://eli.gov.pl/api/acts/DU/2019/2310/text.html
- https://eli.gov.pl/api/acts/DU/2026/132/text.pdf
- https://eli.gov.pl/api/acts/DU/2026/133/text.pdf
- https://www.gov.pl/web/infrastruktura/znaki-i-sygnaly-drogowe

## Asset acceptance rules

Every final asset must satisfy all of the following:

1. Match the current legal drawing, including border, proportions, symbol orientation, arrows, internal separators and supplementary text.
2. Preserve the distinct variants; do not merge letter variants or composite layouts.
3. Use a viewBox/canvas with consistent padding and no accidental clipping.
4. Remain legible at the smallest intended card size and at enlarged detail size.
5. Have a transparent background outside the sign plate.
6. Include source document, annex/table/figure reference, date checked and an individual reuse-rights decision in the review record.
7. Be reviewed against the current 2026 amendments before status becomes `LEGAL_ARTWORK_REVIEWED`; `READY` additionally requires app rendering review.

## Legal and licensing guardrail

Public availability of a regulation PDF does not by itself establish that every embedded illustration can be redistributed in a commercial app. Until the reuse basis is verified, artwork must not be copied wholesale from third-party catalogues or Wikimedia files. Where appropriate, create original vector redrawings that accurately reproduce legally prescribed geometry, and record the basis for that decision. Keep attribution and source metadata with the asset.

## Current status (2026-11-01)

| Metric | Count |
|---|---:|
| Starter-catalog entries inventoried | 55 |
| VectorDrawable files added | 0 |
| Artwork reviewed against current technical annex | 0 |
| Reuse rights individually verified | 0 |
| Assets ready for production UI | 0 |

The 55-entry manifest is the first integration step. It is not a claim that the complete Polish national sign inventory has been illustrated. The present source PDFs were available as indexed documents in the conversation, but their complete binary/vector extraction and per-image reuse review have not been established in this repository workflow.

## Implementation sequence

1. Extract the current legal drawings and build a code-to-drawing inventory.
2. Compare each drawing against the 55 manifest entries; flag missing, changed and obsolete variants.
3. Resolve reuse rights; redraw from the normative specifications where needed.
4. Add VectorDrawable XML resources with exact manifest names.
5. Add preview/gallery tooling and automated resource-presence checks.
6. Review each image at list-card and detail sizes; only then mark it `READY`.
7. Expand the manifest to the full national sign inventory separately from the 55-record cyclist-learning starter set.
