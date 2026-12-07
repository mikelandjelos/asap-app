# Session handoff

Last updated: 2026-12-07

## Start here

Read `AGENTS.md` and its startup files. The dated overview of what exists and what remains is `SNAPSHOT_2026-11-29.md`; earlier handoff text is archived (`ARCHIVE.md`).

## Current state (2026-12-07, before compaction)

- **T-014 (report):** Izveštaji 1–5 drafted and committed; the user is proofreading. `report/sadrzaj/` (izvestaj1, izvestaj2, izvestaj5, preambula) has the user's uncommitted proofreading edits (commit them when the user asks; do not overwrite). Yellow markers (`\cnnhl`, `\upitnohl`, `\upitnoblok`, `\rowcolor`) are removed in the final pass. The report is 36 pages incl. ≈ 2 pages of bibliography; the limit is ≤ 35 pages excluding the bibliography.
- **T-015 (CNN reader, D-054, plan in PLANS):**
  - C1 (notebook 09) and C2 (Android reader) are done.
  - The app scans with our reader: Zharkov ONNX → zxing-cpp + ZBar vote → full-frame fallback → confirmed in 2 of 5 frames. Google Code Scanner only if the model fails to load.
  - User's first scans: 11 of 13 confirmed, one product never read. The user says the catalog is "the one big problem", not discussed yet.
- **Backend:** HTML in live descriptions fixed (c2a3ac5); the jar running on :8080 includes it.
- **Git:** the local commits since ee17bde are not pushed. A push containing the wine scanner frame (`report/slike/t3-skener.png`, handwritten notebook in view) was blocked earlier; the user pushes it themselves (`! git push`) or replaces that frame. The C4 scanner screenshots will replace it anyway.
- **Scratchpad (not durable):** `logo-regen/` with Nano Banana prompts for the logo and title image (the user may bring back `asap-logo.png`, `asap-logo-symbol.png`, `naslovna-slika.png`).

## Next action

0. Notebook 09b done (0d8b1e2), measured and **not shipped** (user: only our CNN + current decoders); see PLANS T-015. The ML Kit reference mode was built and removed again at the user's request. Bibliography entries for C4 are in `report/literatura.bib` (barber-eaai, barber-icpr, zharkov, yolov8, rtdetr, zxingcpp, zbar), not yet cited.

1. **C3 done:** 18/18 scans confirmed by our reader, median 0.73 s (details in PLANS T-015). The user notes that scanned products resolve through live lookups instead of the catalog — the catalog-coverage problem, to discuss next (not started).
2. **C4 (in progress):** done: `sec:cnn` prose + `tab:cnn` (Izv 2), Izv 3 subsection (ONNX Runtime) + `tab:rezultati` row, Izv 5 (73 tests, reader limitation), component/deployment diagrams (ONNX, zxing-cpp + ZBar). Left: new scanner screenshots for Izv 5 (`app-skener.png`, `t3-skener.png`, user approval; the old t3 frame shows a handwritten notebook), caption "Čitač barkoda je za sada gotov Google Code Scanner modul" in Izv 5, remove `\cnnhl` (preambula + captions). The read-rate figure of notebook 09 is not used in the report (table instead). Report is 38 PDF pages, literature from p. 36.
   - Demo products: a background agent writes `presentation/demo_products.csv` (Serbian market products whose barcode is in the catalog; Pulmoll is the out-of-catalog example).
3. **T-014/S6:** final pass, compression to ≤ 35 pages, literature check.

## Environment notes

- Phone: Samsung SM-A566B over USB. Run with `adb reverse tcp:8080 tcp:8080`, and remove the forwarding afterwards.
- Backend with AI: `java -jar target/asap-backend-0.0.1-SNAPSHOT.jar --asap.bundle.dir=../data/processed/bundle` (from `backend/`).
- PlantUML must run with `env -u DISPLAY`. No emulator (no KVM).
