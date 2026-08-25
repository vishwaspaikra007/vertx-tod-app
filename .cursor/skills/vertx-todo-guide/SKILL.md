---
name: vertx-todo-guide
description: >-
  Use for ANY work on this vertx-todo-app repo — questions about progress,
  "what's next", "next step", "phase N", reviewing whether a phase/step was
  implemented correctly, or making changes to the app. This is a guided learning
  project tracked entirely in step-by-step-guide.md at the repo root; that file
  is the source of truth for what's been taught, what's been built, and what
  phase/step comes next.
---

# Vert.x Todo learning guide

This repo is a guided Vert.x/Java learning exercise built as a Todo REST API,
using Node.js/React concepts as the teaching analogy. All progress — phases,
sub-steps, snippets, rationale, bugs found — is recorded in
`step-by-step-guide.md` at the project root. Treat it as the log and spec.

## Before doing anything

1. **Read `step-by-step-guide.md`** (paginate with offset/limit — do not stop
   after the first page). It holds authoritative phase/sub-step numbering, the
   exact snippets already given, and the reasoning behind each one.
2. **Cross-check the guide against current `src/` files.** The guide records
   what was *taught*; the user applies snippets by hand, so drift happens.
   When asked "did I implement X properly," diff real files against the guide
   snippet — never answer from the guide alone.
3. **Consult the roadmap** in [phase-roadmap.md](phase-roadmap.md) for done vs
   remaining sub-steps and what each unfinished phase must cover.
4. **Match the step format** in [step-format.md](step-format.md) when appending
   anything to the guide.

## Hard rules (from prior sessions)

- **Never edit application source/build files** (`.java`, `pom.xml`, HTML under
  `webroot/`, etc.) or run build/run commands (`mvn`, `./mvnw`, `java -jar`) on
  your own initiative. Give code snippets with the target file/handler and the
  *why*; the user applies and runs them. Only touch source directly if the user
  **explicitly** asks you to apply the change.
- **CLI commands are for the user to run.** Present them in fenced bash blocks;
  do not execute them unless asked.
- **`step-by-step-guide.md` is the one exception** — append new phases/sub-steps
  to it directly, matching the established format. Add **one sub-step at a
  time**, not a whole phase. Wait for the user to confirm the step works before
  appending the next.
- Teaching style: explain the *why* before the *what*. Lean on Node.js/React
  analogies (Express router, `npm` scripts, Promises, `express.static`,
  `dotenv`, etc.).

## When the user asks "what's next" / "next step" / "phase N"

1. Find the **last `## Phase X.Y` heading** in `step-by-step-guide.md`.
2. Check [phase-roadmap.md](phase-roadmap.md) for the next planned sub-step.
3. Cross-check disk: has the user finished applying the last written step?
   - If **not done / broken** → help them finish or fix that step (snippets +
     verification). Do **not** invent the next step yet.
   - If **done** → append exactly one new `## Phase X.Y` section to the guide
     using [step-format.md](step-format.md), then point them at it.
4. Never skip ahead inside a phase. Never dump an entire phase's worth of
   sub-steps in one reply.

## When reviewing implementation

1. Locate the relevant `## Phase X.Y` section in the guide.
2. Diff each touched file against the guide's snippet (full-replace vs partial).
3. Report: matches / drift / missing pieces, then give the smallest corrective
   snippet if needed.
4. Run through the section's **Task** / curl checks mentally (or ask the user
   to paste output) before declaring the step complete.

## When appending a new step to the guide

Follow [step-format.md](step-format.md) exactly:

1. Heading: `## Phase X.Y — Short title`
2. `**Why now:**` / `**Why first:**` paragraph (motivation + Node analogy)
3. Numbered subsections with complete, paste-ready snippets
4. Explanatory asides (gotchas, design decisions, tables) as needed
5. `### Task` (or `**Task:**`) with verification commands — usually `curl`
6. Closing sentence that names the **next** sub-step topic (tease only — do
   not write that next step yet)

Write the new section at the **end** of `step-by-step-guide.md`. Keep voice and
density consistent with recent phases (especially 2.x and 3.x): precise, why-
led, analogies, full file replaces when a file changes shape.

## Phase numbering (authoritative)

Current roadmap (merged planner in the guide):

| Phase | Theme |
|-------|--------|
| 0 | Code organization, style & OOP |
| 1 | Async fundamentals (`Future`, event loop, records) |
| 2 | UI hosting, files, WebSockets |
| 3 | Persistence & config (async repo → Config → Postgres) |
| 4 | Correctness & resilience (validation, errors, tests) |
| 5 | Auth & security |
| 6 | Scaling, event bus, production (Docker, metrics) |

Sub-steps are `Phase X.Y`. An older draft roadmap earlier in the guide used
different phase numbers — **ignore it**. Use the merged Phase 0–6 planner and
the `## Phase X.Y` headings that follow.

## Progress check (quick)

Do not hard-code "current phase" in memory across sessions. Always re-derive:

1. Last `## Phase X.Y` heading in the guide = last *taught* step.
2. Diff `src/` (+ `pom.xml`, `conf/`, `webroot/`) against that step's snippets
   = last *applied* step.
3. Next work = finish applying the last taught step, or append the next Y+1 /
   next phase's `.1` from [phase-roadmap.md](phase-roadmap.md).

## Additional resources

- [phase-roadmap.md](phase-roadmap.md) — done / remaining sub-steps per phase
- [step-format.md](step-format.md) — exact append template + tone rules
