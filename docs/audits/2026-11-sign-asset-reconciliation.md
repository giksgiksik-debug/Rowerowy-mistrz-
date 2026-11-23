# Reconciliation of the Rowerowy Mistrz sign catalog with SP 32 Gliwice

**Checked:** 2026-11-23  
**Branch:** `project-foundation`

## Source basis

The current SP 32 Gliwice Karta rowerowa page links directly to a seven-page sign list, described as an extract from the 2015 WSiP textbook *Bądź bezpieczny na drodze*, pages 85–91. This is the school's local teaching list, not a national closed statutory list.

- School exam scope: https://www.sp32.zsp9.gliwice.pl/images/dokumenty/karta_rowerowa/zakres_zagadnien_do_egzaminu_na_karte_rowerowa.pdf
- School sign list, pages 85–91: https://sp32.zsp9.gliwice.pl/images/dokumenty/karta_rowerowa/wykaz_znakow_do_egzaminu_na_karte_rowerowa_wyciag_z_podrecznika.pdf
- School page linking both documents and the e-scooter/UTO/UWR summary: https://sp32.zsp9.gliwice.pl/index.php/dla-uczniow/karta-rowerowa
- Police Małopolska educational curriculum (9 themes): https://malopolska.policja.gov.pl/krk/dziala/ruch-drogowy/karta-rowero/2330,Karta-Rowerowa-materialy-edukacyjne.html

## Current repository inventory

- 228 unique active sign/marking/signalling cards in `RoadSignLearningCatalog`.
- The school extract contains 214 listed sign codes; 212 are represented in the active catalog. R-2 and R-2a are the only two school-extract codes deliberately excluded from the active set pending confirmation of current legal status.
- The app includes 14 additional educational cards beyond that school code list (for example, dedicated traffic signal and combined pedestrian/cyclist infrastructure cards).
- 171 cards have a mapped SVG asset path that exists in the repository.
- 57 cards currently have no mapped image asset and therefore need artwork or manual variant selection before the visual catalog can be considered complete.
- 23 authored topic questions, plus one generated recognition question for every sign card.
- 18 structured lessons, ordered by curriculum order in the UI.
- The app's exam simulation remains 25 questions / 35 minutes / 20 correct; a repeat attempt also uses 25 questions.

## Content handling decisions

1. The school's 2015 sign extract is used as a teaching-scope reference, not as proof that every pictured variant is still current.
2. The source lists R-2 and R-2a, but these are excluded from the active catalog pending current legal status; obsolete sign codes must not be presented as currently applicable.
3. Every sign card is currently marked `DRAFT` for editorial/legal review. Having a source and a statutory paragraph reference is not the same as a completed individual review.
4. SVG presence means only that a file path exists. It does not prove that the exact graphic variant, proportions, colors, or statutory design are correct.
5. The 55 cards without mapped SVGs remain usable as text learning entries but are not visually complete. Do not substitute a different sign variant just to fill the image slot.

## Remaining 57-image work

The following 57 school-list entries currently lack a mapped SVG:
- C-14, C-15
- E-2a, E-2b, E-3, E-4, E-5, E-6b, E-7, E-8, E-9, E-10, E-11, E-12a, E-13, E-14, E-15a, E-21, E-22a, E-22b, E-22c
- F-1, F-2, F-3, F-4, F-6, F-7, F-8, F-9, F-15, F-16, F-18, F-19
- G-1d, G-1e, G-1f, G-2
- P-1, P-2, P-3, P-4, P-5, P-6, P-7a, P-7b, P-8a, P-8b, P-8c, P-9, P-12, P-15, P-16, P-17, P-21, P-22, P-24, P-25

## Next work

1. Acquire or create legally accurate SVGs for the 55 missing entries using current official technical patterns, then review every graphic.
2. Cross-check every sign code, Polish name, meaning and cyclist action against the current consolidated sign regulation and amendments.
3. Replace generic descriptions with precise cyclist-specific explanations and common mistakes.
4. Add explicit questions for traffic-controller signals, signal hierarchy, group riding, baggage, braking distance, manoeuvres and first aid.
5. Only mark individual records `READY` after the graphic and legal description have both been reviewed.


<!-- Wikimedia importer retry trigger; source verification remains pending. -->
