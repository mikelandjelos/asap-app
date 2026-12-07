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

0. **In flight (background agent, started 20:55):** decoder experiment, notebook 09b (`ml/build_nb09b.py`, `notebooks/09b_decoders.ipynb`, results `notebooks/results/09b_decoders/`).
   - It adds OpenCV's barcode reader, zxing-cpp `tryDenoise` / GlobalHistogram, and crop scales 1.5/2.0 to the chosen pipeline.
   - Same rule as notebook 09: val choice within 100 ms, simpler if within 1 point, test once.
   - Adopt on the phone only if it clearly wins and the change is small (zxing settings/scales). OpenCV on the phone only for a large gain.
   - **Agreed for C3 (user):** add an ML Kit Barcode Scanning *reference* mode to the scanner screen (e.g. `-Pasap.reader=mlkit`, logged `source=MLKIT`). Same products, same screen and confirmation rule; ML Kit never feeds our numbers. ML Kit is not used as our decoder (it would make Google's model do the reading).

1. **C3 (the user scans):**
   - build `./gradlew installDebug -Pasap.cnnOnly=true` (and `adb reverse tcp:8080 tcp:8080`);
   - scan about 15–20 products with our reader, then the same products with Google Code Scanner. The GCS comparison needs a normal build where the CNN path is bypassed; the simplest option is a temporary debug flag or ML Kit directly. Decide with the user.
   - from `adb logcat | grep ASAP_CNN`, report the success rate and time to value (median, p95) for each.
2. **C4:**
   - rewrite `sec:cnn` (Izveštaj 2) as prose: the localize→decode split, Zharkov's architecture, cascade and vote, protocol, results table (notebook 09 summary.json), phone results, BarBeR attribution and licence, ONNX instead of TFLite;
   - add a CNN row to `tab:rezultati` (Izv 3) and fix the read-rate figure (vote baseline, references on the same subset);
   - new scanner screenshots with the user's approval; Izv 5 wording ("gotov modul"); bibliography (BarBeR ICPR 2024 and EAAI 2025, Zharkov 2019, YOLOv8, RT-DETR); remove `\cnnhl`.
3. **T-014/S6:** final pass, compression to ≤ 35 pages, literature check.

## Environment notes

- Phone: Samsung SM-A566B over USB. Run with `adb reverse tcp:8080 tcp:8080`, and remove the forwarding afterwards.
- Backend with AI: `java -jar target/asap-backend-0.0.1-SNAPSHOT.jar --asap.bundle.dir=../data/processed/bundle` (from `backend/`).
- PlantUML must run with `env -u DISPLAY`. No emulator (no KVM).
