# SVG to Android VectorDrawable conversion

This workflow converts a ZIP of source road-sign SVGs into Android VectorDrawable
XML. It is separate from Android APK builds and never modifies application code
or commits generated XML assets.

## Source archive setup

The repository is private, so the recommended route keeps the source ZIP private:

1. Open the repository's Releases page and create a release with tag
   road-sign-svg-source-v1.
2. Attach the ZIP using the exact asset name pl_road_signs_svg.zip.
3. Publish the release.
4. Add assets/road-signs/source-url.txt on branch project-foundation.
   Its first line must be: release:road-sign-svg-source-v1
5. Optionally add a second line: pilot or full. If omitted, pilot is used.
6. Commit and push only that text file to project-foundation.

The push starts the conversion workflow automatically. The ZIP remains attached
to the private release; it is not committed to the repository. The workflow
downloads it using the repository-scoped GitHub token.

A public HTTPS ZIP URL is also accepted through workflow_dispatch, but is not
recommended for this private source archive. Never put credentials in a URL.

## Workflow modes

- pilot (default): converts five representative SVGs: simple, transform,
  style, single-path clipPath, and use.
- full: converts every unique, well-formed SVG accepted by the converter.

The manual workflow_dispatch trigger can select either mode after the workflow
is available on the repository's default branch. The push trigger on
project-foundation works immediately and reads the mode from the second line
of source-url.txt.

## Conversion rules

- Converter: vdtoolkit v0.5.0, pinned to the Linux x86_64 release and verified
  against its published SHA-256 digest.
- Only files accepted by vdt check are converted. Approximate conversion is
  disabled.
- Unsupported features and malformed SVGs are recorded in
  reports/conversion_report.csv; they are never approximated silently.
- Exact-byte duplicates are identified by SHA-256 and converted once.
- ZIP path traversal, symbolic links, archives with over 5000 entries, and
  archives expanding beyond 200 MiB are rejected.
- Android resource names are normalized and made unique.
- Every generated XML is parsed and checked for a vector root, Android
  width/height/viewport attributes, and at least one path.

## Known converter boundaries

vdtoolkit supports basic SVG shapes, nested affine transforms, defs/use,
inherited CSS styles, solid fills and strokes, and single-path clips.
It rejects patterns, text, images, filters, animation, external references,
strokes under non-uniform scale or skew, and complex/even-odd/multi-path clips.
Dashed strokes are not representable by VectorDrawable and are rejected.

For this corpus, the six SVGs with stroke-dasharray should be expected in the
unsupported report during full mode. The pilot selects one single-path clipPath
and one use example; it does not attempt every file using those features.

## Important: conversion is not artwork approval

Successful conversion proves only that an SVG can be represented by
VectorDrawable under the converter's compatibility rules. It does not prove
that a sign matches the current Polish legal drawing or that reuse rights are
verified. Do not mark entries READY or wire the entire output into the app
without the separate legal-artwork and reuse-rights review documented in
docs/ROAD_SIGN_GRAPHIC_LIBRARY.md.

## Artifact contents

- android_xml/: generated VectorDrawable XML files.
- source_svg/: original SVGs selected for pilot comparison only.
- reports/conversion_report.csv: one row per source, duplicate, error, or result.
- reports/conversion_summary.json: machine-readable counts.
- README.txt: conversion summary and review notes.
