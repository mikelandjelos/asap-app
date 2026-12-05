# Session handoff

Last updated: 2026-11-29

## Start here

Read `AGENTS.md` and its startup files. The dated overview of what exists and what remains is `SNAPSHOT_2026-11-29.md`; earlier handoff text is archived (`ARCHIVE.md`).

## Current state

- The AI MVP (T-011 S1–S8) is complete and verified on the phone (`MVP_VERIFICATION.md`, commit `24925fc`).
- On 2026-11-29 the user re-ran the app on the phone and agreed the T-012 plan (`PLANS.md`):
  - S0 repository cleanup into the gitignored `.archive/`;
  - S1 docs and diagrams in their planned final state;
  - S2 success criteria;
  - S3 on-device UI tests;
  - S4–S8 features: manual barcode entry, text search, "why this recommendation", like/dislike feedback, "Add to Open Food Facts".
- Then the D-040/D-041 order: vector DB + bigger catalog, CNN/TFLite scanner, new report, testing/demo/deployment.

## Working rules confirmed by the user

- One approved subtask at a time; stop after each for the user's review, then commit.
- Report and presentation stay deferred; the old draft is archived, and a new report will be written from scratch on the user's instructions.
- Diagrams show the planned final state, with no `[...]` status tags.

## Next action

T-012/S7a (notebook 06, D-047) accepted and committed. Remaining order recorded as D-048 (item 2 lean). T-012 is complete and closed (2026-12-05). Next: plan item 2 of D-048 (lean: pgvector in Docker, 30–50k products, re-run notebooks, re-review theme labels with the user) and ask for approval.

## Environment notes

- Phone: Samsung SM-A566B over USB. Run with `adb reverse tcp:8080 tcp:8080`, and remove the forwarding afterwards.
- Backend with AI: `java -jar target/asap-backend-0.0.1-SNAPSHOT.jar --asap.bundle.dir=../data/processed/bundle` (from `backend/`).
- PlantUML must run with `env -u DISPLAY`. No emulator (no KVM).
