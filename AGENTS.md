# ASAP agent instructions

These instructions apply to the entire repository. They exist so a new human or agent session can resume work without reconstructing project state from chat history.

## Start every session

Read these files in order before changing the project:

1. `README.md` — project purpose and entry points.
2. `docs/PROJECT_STATUS.md` — what actually exists now.
3. `TODO.md` — ordered work still to do.
4. `docs/DECISIONS.md` — accepted technical and process decisions.
5. `docs/SESSION_HANDOFF.md` — the latest context, verification, and suggested next action.

Inspect the working tree before editing. Existing changes belong to the user unless clearly produced by the current task; preserve unrelated work.

## Sources of truth

- `TODO.md` is the task and milestone source of truth.
- `docs/PROJECT_STATUS.md` describes implemented reality, not intent.
- `docs/DECISIONS.md` records accepted decisions and their rationale.
- `docs/PLANS.md` records proposed and approved task/subtask plans.
- `docs/SESSION_HANDOFF.md` is short-lived operational context for the next session.
- The formal Serbian report and presentation will be written from scratch at the end (D-040); the earlier draft is archived (`docs/ARCHIVE.md`), and the Beamer theme remains in `presentation/theme/`.
- `docs/ARCHIVE.md` lists material moved to the local, gitignored `.archive/`.

When these disagree, do not silently choose one. Verify the repository, correct stale documentation, and record any real decision that resolves the discrepancy.

## Documentation consistency invariant

- Documentation must never knowingly lag behind implementation.
- Treat implementation, verification, and all affected documentation updates as one atomic subtask. Do not report the subtask complete while any affected TODO, status, plan, decision, architecture, handoff, report, or presentation content is stale.
- Update documentation during the active subtask, not as deferred cleanup and not only at the end of the parent task.
- Before editing implementation, identify which documentation surfaces the subtask can affect. Include them in the approved subtask scope and acceptance evidence.
- If a session is interrupted or stale documentation is discovered, reconcile documented state with repository evidence before any new implementation work.
- When implementation evidence and documentation conflict, implemented reality wins provisionally; immediately correct the documentation and record any resulting decision or follow-up task.

## Mandatory approval gates

- Every non-trivial task must have a written plan with reasonable subtasks, acceptance evidence, and verification before implementation begins.
- Planning and plan revision do not authorize implementation. The user must explicitly approve the plan.
- Execute at most one explicitly approved subtask at a time.
- Approval of the overall task plan does not implicitly approve every subtask. Obtain explicit approval before starting each subtask.
- After completing a subtask, report its changes and verification, then stop. Do not begin the next subtask until the user explicitly approves it.
- After completing the final subtask, present task-level evidence and ask the user to accept/close the task. Do not select, plan, or execute the next task without explicit user approval.
- Necessary verification and documentation synchronization are inseparable parts of the active subtask. A material scope change or newly discovered task requires a revised plan and approval.
- If approval is ambiguous, treat it as no approval and ask one concise clarifying question.

## Working rules

- Respect `docs/CURRENT_REQUIREMENTS.md` (D-024/D-025): clustering, personalization, PCA, MMR and polished UI are mandatory. Every AI/statistical component requires reproducible notebook verification under `docs/NOTEBOOK_VALIDATION.md`. The CNN/TFLite scanner is done only if time remains after the report and presentation (D-048). Historical scope exclusions are not current authority.
- Keep work token-efficient: concise plans/updates, targeted inspection output, no repeated full-file dumps once read, and checks proportional to the active change. This does not waive approval gates or documentation consistency.

- Select work from `TODO.md`, or add an explicitly requested task there during planning. Record the plan and approval state in `docs/PLANS.md`.
- Mark a checkbox complete only when the repository contains evidence and relevant verification has passed.
- Do not mark recurring documentation work permanently complete.
- Keep planning claims separate from implemented functionality. The repository contains a working Android/backend deterministic I1 slice; consult `docs/PROJECT_STATUS.md` for verified capabilities. Live data and AI recommendations remain planned.
- Prefer small, reviewable changes. Do not introduce a framework, service, API, data source, or model without documenting the decision.
- Use PlantUML for canonical software diagrams. Mermaid is acceptable for small Markdown-native diagrams.
- Keep formal report and presentation content in Serbian Latin. Operational developer documentation may remain in English.
- Preserve source files; generated LaTeX auxiliaries are ignored. Commit PDFs only when they are intentional deliverables.

## Finish every approved subtask

Before reporting the subtask complete, in the same change as the implementation:

1. Update completed or newly discovered tasks in `TODO.md`.
2. Update `docs/PROJECT_STATUS.md` if repository capabilities changed.
3. Append accepted decisions to `docs/DECISIONS.md` when applicable.
4. Refresh `docs/SESSION_HANDOFF.md` with what changed, verification performed, blockers, and the next concrete action.
5. Update the report and presentation when the work changes project requirements, architecture, technology selection, implementation results, or evaluation results.

## Verification

Run checks proportional to the change. Documentation changes must at least validate links/paths manually and compile affected LaTeX documents when their sources or assets change. Build commands are documented in `docs/WORKFLOW.md`.
- App UI text, fixture data and code are English (D-028).
- Report and presentation follow the order in `docs/CURRENT_REQUIREMENTS.md` (D-048): written after T-012 and the vector database/larger catalog, before the CNN scanner. Until then, log report-relevant facts in PLANS/handoff instead of editing them.
