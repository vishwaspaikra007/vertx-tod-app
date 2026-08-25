---
# Step format — how to append to `step-by-step-guide.md`

Every new teaching unit is one markdown section appended to the **end** of
`step-by-step-guide.md`. Match recent phases (2.x / 3.x) in voice and density.

## Skeleton (required)

```markdown
## Phase X.Y — Short imperative title

**Why now:** <1–3 sentences. Why this step exists *at this moment* in the
roadmap — what breaks or stays painful if you skip it, what earlier step it
unlocks or corrects. Include a Node.js/React analogy when natural.>

### 1. <file or concern>

\`\`\`java
// path/relative/to/package/File.java — full replace | or: only the X handler
...
\`\`\`

### 2. <next file or concern>

...

### Task — <what "green" means>

\`\`\`bash
# concrete verification — usually curl, sometimes browser steps
\`\`\`

Once green, Phase X.(Y+1) <one-sentence tease of the next topic only>.
```

Use `**Why first:**` instead of `**Why now:**` when the step is deliberately
the opening move of a new phase (see 0.1, 1.1).

## Heading rules

- Exact pattern: `## Phase <major>.<minor> — <Title>`
- Title is short, outcome-oriented ("Externalize configuration with Vert.x Config")
- One phase sub-step per heading — never bundle 3.3 + 3.4 into one section

## Snippet rules

- Prefer **complete, paste-ready** code. When a class changes shape, give a
  **full replace** of the file (as in 3.1 / 3.2), not a vague "add this method."
- First line comment may name the file and scope:
  `// TodoRouter.java — GET "/" handler` or `// full replace`
- For `pom.xml`, show only the dependency/plugin block to add, plus where it
  goes ("next to `vertx-web`", "no `<version>` — depchain").
- For new files (HTML, JSON, SQL), show the full file contents with path in a
  comment or preceding sentence.
- Mark temporary / to-be-reverted demos clearly (`TEMPORARY`, `will be fixed in
  Phase X.Y`) when teaching by deliberate breakage (pattern from 1.1).

## Explanation rules

- Why before what — never open with "Add this dependency" without motivation.
- Node/React analogies in prose, not as a separate glossary dump.
- Call out **design decisions** in their own short subsection or table when the
  user must choose a convention that later steps depend on (see 3.1's
  "not found" = succeeded null; 3.2's store order).
- Record **bugs found while teaching** under a clearly named aside (see 1.1's
  "Two unrelated bugs found…") so the guide stays the project history.
- Gotchas belong near the snippet they affect, not in a FAQ at the end.

## Task / verification rules

- Every step ends with something the user can run to prove it worked.
- Prefer `curl` (+ `jq` when JSON shape matters). For UI/WebSocket steps, use
  numbered browser checks (see 2.1 / 2.3).
- Include negative cases when the step teaches failure modes (`400`, `404`,
  connection refused after port change).
- If behavior must stay unchanged, say so and give a regression curl from an
  earlier phase checklist.

## Closing tease

End with one sentence naming the **next** sub-step's topic. Do **not** write
that next step's snippets in the same append.

Examples of good closers (from the guide):

- "Once all of that passes, Phase 3.2 brings in Vert.x Config…"
- "Once green, Phase 3.3 brings up a real Postgres in Docker…"

## What not to do

- Do not rewrite or renumber earlier `## Phase X.Y` sections when adding a new one
- Do not dump an entire phase planner table as a substitute for the next step
- Do not apply the snippets to `src/` unless the user explicitly asks
- Do not run `./mvnw` / `mvn` for them unless asked
- Do not switch teaching style mid-stream (no sudden Spring-only jargon without
  a Vert.x/Node bridge)

## Minimal example (shape only)

```markdown
## Phase 3.3 — Run Postgres in Docker and define the schema

**Why now:** <config layer exists; password goes in conf/local.json; need a
real database before PostgresTodoRepository has anything to talk to. Node
analogy: docker run postgres before wiring `pg`.>

### 1. Start Postgres

\`\`\`bash
docker run ...
\`\`\`

### 2. `conf/local.json` — local secrets (gitignored)

\`\`\`json
{ ... }
\`\`\`

### 3. Schema SQL

\`\`\`sql
CREATE TABLE todos ( ... );
\`\`\`

### Task — prove the database is reachable

\`\`\`bash
docker exec ... psql ... -c '\dt'
\`\`\`

Once green, Phase 3.4 implements `PostgresTodoRepository` against this schema.
```
