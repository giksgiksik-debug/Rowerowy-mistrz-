# SVG to Android VectorDrawable conversion

This workflow converts a ZIP of source SVG road-sign drawings into Android
VectorDrawable XML. It is independent of the Android APK build and never
modifies application source files or commits generated assets.

## Workflow

Run **Actions → Convert road-sign SVG to Android VectorDrawable → Run workflow**.

Inputs:

- source_url: HTTPS URL to a ZIP hosted on github.com, raw.githubusercontent.com,
  or a githubusercontent.com host. The URL must be publicly downloadable.
- mode: pilot (default) converts five representative files; full converts
  every unique, well-formed SVG.

The workflow is manual-only. It does not run on push or pull request.

## Getting the ZIP online

The ZIP currently stored in Termux is not accessible to GitHub Actions. Upload
it as a GitHub Release asset or place it in a repository and use its public
download URL. Do not put access tokens or private credentials in the URL.

## Conversion rules

- Converter: vdtoolkit v0.5.0, pinned to the Linux x86_64 release and verified
  against the published SHA-256 digest.
- Only vdt check exit code 0 is converted. Approximate conversion is disabled.
- Unsupported features and malformed inputs are recorded in
  reports/conversion_report.csv; they are not approximated.
- Exact-byte duplicates are identified by SHA-256 and converted once.
- ZIP path traversal and symbolic-link entries are rejected.
- Android resource names are normalized and made unique.
- Every emitted XML is parsed and checked for a vector root, the required
  Android size/viewport attributes, and at least one path.
- The pilot artifact includes original SVGs alongside converted XML for
  visual comparison. The full artifact includes converted XML and reports.

## Known converter boundaries

vdtoolkit supports basic SVG shapes, nested affine transforms, defs/use,
inherited CSS styles, solid fills and strokes, and single-path clips.
It rejects patterns, text, images, filters, animation, external references,
strokes under non-uniform scale or skew, and complex/even-odd/multi-path clips.
Dashed strokes are not representable by VectorDrawable and are rejected.

For this corpus, the six SVGs with stroke-dasharray should be expected in the
unsupported report during full mode unless their dash styling is semantically
irrelevant and removed from the source by a separate, reviewed edit. The pilot
selects one representative circular clipPath and one use example; it does
not attempt to include every file using those features.

## Important: conversion is not artwork approval

Successful conversion proves only that the SVG can be represented by
VectorDrawable under the converter's compatibility rules. It does not prove
that a sign matches the current Polish legal drawing or that reuse rights are
verified. Do not mark entries READY or wire the entire output into the app
without the separate legal-artwork and reuse-rights review documented in
docs/ROAD_SIGN_GRAPHIC_LIBRARY.md.

## Artifact contents

- android_xml/: generated VectorDrawable XML files.
- source_svg/: source SVGs selected for conversion (pilot package only).
- reports/conversion_report.csv: one row per source/duplicate/error/status.
- reports/conversion_summary.json: machine-readable counts.
- README.txt: summary and review notes.
