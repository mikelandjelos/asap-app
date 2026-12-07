# Session handoff

Last updated: 2026-12-07

## Start here

Read `AGENTS.md` and its startup files. The dated overview of what exists and what remains is `SNAPSHOT_2026-11-29.md`; earlier handoff text is archived (`ARCHIVE.md`).

## Current state

- T-012 is closed. T-013 (lean vector DB + larger catalog, D-048 item 2) is in progress; T-014 (new report) was started in parallel by the user's choice.
- T-013/S1 (`12a73a0`) and S2 accepted: 40k catalog with Open Products Facts (D-050), k = 150 with approved names, recency weighting (D-052); bundle `20261205-65f6b0dd`.
- T-013/S3 accepted: pgvector first stage (D-051), notebook 07, database loaded with bundle `20261205-65f6b0dd`. Android builds need `ANDROID_HOME=/home/mih/Android/Sdk` (no local.properties).
- T-014/S1 draft: `report/` (two versions from shared `sadrzaj/`), Izveštaji 1–3 written; 4–5 are stubs. Terminology rule: italic *pipeline*, never "cevovod".

## Working rules confirmed by the user

- One approved subtask at a time; stop after each for the user's review, then commit.
- Report and presentation stay deferred; the old draft is archived, and a new report will be written from scratch on the user's instructions.
- Diagrams show the planned final state, with no `[...]` status tags.

## Next action

T-015 (CNN reader, plan in PLANS): C1 committed. Notebook 09 chose Zharkov 480 (184 KB) → full-frame fallback with zxing-cpp + ZBar voting: test read 87.3 %, wrong 0.47 %, 66 ms. BarBeR data and models are in `data/raw/barber/` and `models/barber/` (gitignored). Next: C2 (ONNX export, Android CameraX reader, zxing-cpp 3.2.1 + ZBar or ZXing Java as the second voter, GCS only on model-load failure) after the user approves.

Earlier: 
T-014/S3: Izveštaj 3 revised with the user's terms (*export*, *online* servisi, TF-IDF na nivou slogova), equations (attention, mean pooling, TF-IDF weight, spherical k-means, silhouette) and figures (transformer block, k selection); ≈ 8 pages, report 30 pages incl. old stubs of 4–5. CNN headings carry a yellow `\cnnhl` marker (remove in the final pass). Waiting for the user's review. Title page done (user-chosen teal "barcode → meaning" picture and a new ASAP logo, `ml/report_title.py`). Later (user): use the logo as the Android launcher icon. T-014/S4: Izveštaj 4 drafted and revised (TikZ figures: phases, first AI MVP, development cycle; search-threshold example; three app screenshots; 4.2 kept). Personalization-result passages in 3.4.2 and 4.1.5 are highlighted yellow for the user to decide on (remove markers in the final pass). T-014/S5: Izveštaj 5 drafted (demo flows, four screenshots incl. the Google Code Scanner marked for the CNN, usability and value of the app, verification and limitations). Report 35 pages incl. bibliography; the 35-page limit excludes the bibliography (user). Waiting for the user's review; next: S6 (literature check, final pass, remove yellow markers, figure placement). Waiting for the user's review; next after approval: S5 (Izveštaj 5, ≈ 4 pages, so the total stays ≤ 35).

## Environment notes

- Phone: Samsung SM-A566B over USB. Run with `adb reverse tcp:8080 tcp:8080`, and remove the forwarding afterwards.
- Backend with AI: `java -jar target/asap-backend-0.0.1-SNAPSHOT.jar --asap.bundle.dir=../data/processed/bundle` (from `backend/`).
- PlantUML must run with `env -u DISPLAY`. No emulator (no KVM).
