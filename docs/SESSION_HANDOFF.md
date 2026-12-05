# Session handoff

Last updated: 2026-12-05

## Start here

Read `AGENTS.md` and its startup files. The dated overview of what exists and what remains is `SNAPSHOT_2026-11-29.md`; earlier handoff text is archived (`ARCHIVE.md`).

## Current state

- T-012 is closed. T-013 (lean vector DB + larger catalog, D-048 item 2) is in progress; T-014 (new report) was started in parallel by the user's choice.
- T-013/S1 done, awaiting user review: 40k catalog with Open Products Facts (D-050); notebooks re-run, k = 150, recency weighting (D-052); bundle `20261205-ed566a4c`; backend 71 tests green.
- T-013/S3 code exists ahead of approval-by-subtask (user said "do 1 and 2"): pgvector container (`docker-compose.yml`, port 5433), `ml/load_pgvector.py`, `VectorIndex`/`PgVectorIndex`, notebook 07 generator. The database still holds the 10k bundle; reload before notebook 07.
- T-014/S1 draft: `report/` (two versions from shared `sadrzaj/`), Izveštaji 1–3 written; 4–5 are stubs. Terminology rule: italic *pipeline*, never "cevovod".

## Working rules confirmed by the user

- One approved subtask at a time; stop after each for the user's review, then commit.
- Report and presentation stay deferred; the old draft is archived, and a new report will be written from scratch on the user's instructions.
- Diagrams show the planned final state, with no `[...]` status tags.

## Next action

User reviews T-013/S1 (then commit), the 150 theme names (`ml/theme_labels_review.md`, T-013/S2) and Izveštaj 1. Then: S3 — reload pgvector with the 40k bundle, run notebook 07, time the Java backend, phone smoke test, D-051.

## Environment notes

- Phone: Samsung SM-A566B over USB. Run with `adb reverse tcp:8080 tcp:8080`, and remove the forwarding afterwards.
- Backend with AI: `java -jar target/asap-backend-0.0.1-SNAPSHOT.jar --asap.bundle.dir=../data/processed/bundle` (from `backend/`).
- PlantUML must run with `env -u DISPLAY`. No emulator (no KVM).
