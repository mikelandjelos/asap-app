# Session handoff

Last updated: 2026-12-05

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

D-053 committed (category fix, re-run, notebook 08, bundle `20261205-b3438028`). Next: agree on the writing style with the user (Izveštaj 2 review notes), then T-014 S3 (Izveštaj 3). Known report fact to fix when allowed: Izveštaj 2 "Ocene" says products similar to a disliked one are pushed down — with γ = 0 they no longer are (only the disliked product is hidden).

## Environment notes

- Phone: Samsung SM-A566B over USB. Run with `adb reverse tcp:8080 tcp:8080`, and remove the forwarding afterwards.
- Backend with AI: `java -jar target/asap-backend-0.0.1-SNAPSHOT.jar --asap.bundle.dir=../data/processed/bundle` (from `backend/`).
- PlantUML must run with `env -u DISPLAY`. No emulator (no KVM).
