---
name: vertx-todo-guide
description: Use for ANY work on this vertx-todo-app repo — questions about progress, "what's next", "next step", "phase N", reviewing whether a phase/step was implemented correctly, or making changes to the app. This is a guided learning project tracked entirely in step-by-step-guide.md at the repo root; that file is the source of truth for what's been taught, what's been built, and what phase/step comes next.
---

# Vert.x Todo learning guide

This repo is a guided Vert.x/Java learning exercise built as a Todo REST API, using Node.js/React concepts as the teaching analogy. All progress — phases, sub-steps, snippets, rationale, bugs found — is recorded in `step-by-step-guide.md` at the project root. Treat it as the log and spec for this project.

## Before doing anything in this repo

1. **Read `step-by-step-guide.md` in full** (it's long — use offset/limit pagination if needed, don't stop at the first page) before answering questions about progress, reviewing code, or proposing a next step. It contains the authoritative phase/sub-step numbering, the exact code snippets already given to the user, and the reasoning behind each one.
2. **Cross-check the guide against the actual current source files** in `src/`. The guide records what was *taught*; it does not guarantee what's on disk matches — the user applies snippets by hand, so drift or mistakes happen. When asked "did I implement X properly," always diff the real file contents against the guide's snippet, don't answer from the guide alone.
3. The phase roadmap lives in the guide itself (search for `## Phase`) — it currently runs Phase 0 (architecture/OOP) → Phase 1 (async fundamentals) → Phase 2 (UI hosting, files, sockets) → Phase 3 (persistence/Postgres) → Phase 4 (validation/resilience) → Phase 5 (auth) → Phase 6 (event bus/scaling/Docker). Sub-steps within a phase are numbered like `Phase 2.1`, `Phase 2.2`, etc.

## How to behave in this project (from prior sessions)

- **Never edit application source/build files** (`.java`, `pom.xml`) or run build/run commands (`mvn`, `java -jar`) on your own initiative. Give code snippets with the target file/handler and the *why*, and let the user apply and run them. Only touch source files directly if explicitly asked to apply the change.
- **`step-by-step-guide.md` itself is the one exception** — append new phases/sub-steps to it directly, matching the established format: a numbered sub-step heading, a "why now" rationale, the code snippet(s), and a task/verification block (usually `curl` commands). Add **one step at a time**, not a whole phase at once — wait for the user to confirm a step works before adding the next.
- When asked "what's next" / "next step" / "phase N": consult the guide for what's already done, then propose exactly one new sub-step in that same style.
- Teaching style throughout: explain the *why* before the *what*, and lean on Node.js/React analogies (Express router, `npm` scripts, Promises, `express.static`, etc.) since that's the user's existing frame of reference.
