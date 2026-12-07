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

1. **C3 (the user scans):**
   - build `./gradlew installDebug -Pasap.cnnOnly=true` (and `adb reverse tcp:8080 tcp:8080`);
   - scan about 15–20 products with our reader only (no Google comparison, user decision);
   - from `adb logcat | grep ASAP_CNN`, report the success rate and time to value (median, p95).
2. **C4:**
   - rewrite `sec:cnn` (Izveštaj 2) as prose: the localize→decode split, Zharkov's architecture, cascade and vote, protocol, results table (notebook 09 summary.json), phone results, BarBeR attribution and licence, ONNX instead of TFLite;
   - add a CNN row to `tab:rezultati` (Izv 3) and fix the read-rate figure (vote baseline, references on the same subset);
   - new scanner screenshots with the user's approval; Izv 5 wording ("gotov modul"); cite the bibliography entries already added; mention notebook 09b (more decoders: +4 points but 1.16 % wrong reads, not shipped); remove `\cnnhl`.
3. **T-014/S6:** final pass, compression to ≤ 35 pages, literature check.

## Environment notes

- Phone: Samsung SM-A566B over USB. Run with `adb reverse tcp:8080 tcp:8080`, and remove the forwarding afterwards.
- Backend with AI: `java -jar target/asap-backend-0.0.1-SNAPSHOT.jar --asap.bundle.dir=../data/processed/bundle` (from `backend/`).
- PlantUML must run with `env -u DISPLAY`. No emulator (no KVM).
