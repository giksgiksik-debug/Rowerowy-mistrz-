# Preliminary road-sign graphic inventory

**Branch inspected:** `project-foundation`  
**Conversion artifact:** `road-sign-vector-drawables-full`  
**Application manifest:** `RoadSignGraphicLibrary.kt`  
**Review status:** preliminary filename-based inventory; no artwork is approved for production.

## Results

| Metric | Count |
|---|---:|
| Converted VectorDrawable XML files | 305 |
| Starter manifest records | 55 |
| Files whose source filename suggests a starter-code match | 44 |
| Distinct starter codes found by filename candidate | 37 |
| Compound C-13/C-16 files needing manual orientation review | 2 |
| Other / extended / unmatched files | 259 |
| Starter records with no candidate in this artifact | 16 |

The 44 candidate files are not 44 unique approved starter signs. Several source variants map to the same code (for example, alternate D-6 and B-1 drawings). The two compound C-13/C-16 files are deliberately not assigned to horizontal or vertical layouts automatically.

## Starter records not found by filename matching

G-3, G-4, R-1, R-1a, R-1b, R-3, R-4, R-4a, R-4b, R-4c, R-4d, R-4e, T-7, E-1c, F-23, F-24.

This is a statement about the current conversion artifact only. It does not establish that the signs are absent from the official national inventory.

## Required next review

1. Obtain the source SVGs alongside the converted XMLs; the full conversion artifact's `source_svg/` directory is empty.
2. Compare each candidate with the current official technical annex, including the 2026 amendment.
3. Resolve alternate drawings and compound C-13/C-16 orientation manually.
4. Verify reuse rights individually.
5. Rename accepted resources to the manifest's exact `road_sign_<normalized-code>` convention and place them in `app/src/main/res/drawable-nodpi/`.
6. Render the selected assets in Compose at card and detail sizes.
7. Only then update each manifest record's review status. No record may be marked `READY` on the basis of conversion or filename matching alone.

## Status interpretation

- `STARTER_CODE_CANDIDATE`: filename contains a plausible code matching a starter record; not a verified match.
- `POSSIBLE_COMPOSITE_REVIEW`: compound artwork could correspond to either C-13/C-16 layout; manual review required.
- `EXTENDED_OR_UNMATCHED`: no starter record was inferred from the filename; may belong to the extended atlas or have a non-standard source name.
- Legal annex review, source-SVG comparison, reuse-rights review and app rendering review remain **NOT_CHECKED**.

A downloadable row-level CSV inventory was generated for this audit. It is an audit deliverable, not yet committed as a repository data file.

## Additional source SVGs imported (2026-11-02)

The two uploaded archives were inspected and compared. The `complete_11` archive contains 11 SVG files; the `wikimedia_ok` archive contains the same 10 files except P-14. The 10 shared files are byte-identical. All 11 files passed XML parsing and SVG-root validation.

| Family | Codes | Repository path |
|---|---|---|
| Railway-crossing signs | G-1a, G-1b, G-1c | `app/src/main/assets/road_signs/source/railway/` |
| Road markings | P-10, P-11, P-13, P-14, P-23 | `app/src/main/assets/road_signs/source/road_markings/` |
| Traffic signals | S-1, S-2, S-6 | `app/src/main/assets/road_signs/source/signals/` |

These are source-archive additions. They have not been added to the 55-entry cyclist-learning starter catalog, mapped to production VectorDrawable resources, or marked legally/artwork reviewed. See [ROAD_SIGN_GPS_IMPORT_REPORT.md](ROAD_SIGN_GPS_IMPORT_REPORT.md) for file-level SHA-256 values and the archive comparison.
