---
# Phase roadmap — Vert.x Todo learning guide

Source of truth for *what to teach next*. Status is relative to
`step-by-step-guide.md` headings + whether `src/` matches. Re-verify on every
session; do not trust this file's status alone if the guide has moved on.

Status legend: `done` = step written in guide and expected applied ·
`in-guide` = written, user may still be applying · `planned` = not yet written
as a `## Phase X.Y` section.

---

## Phase 0 — Code organization, style & OOP

| Step | Title | Status |
|------|-------|--------|
| 0.1 | Create the package structure | done |
| 0.2 | Define the `TodoRepository` interface | done |
| 0.3 | Implement `InMemoryTodoRepository` | done |
| 0.4 | Create `TodoService` | done |
| 0.5 | Create `TodoRouter` | done |
| 0.6 | Slim down `MainVerticle` to just wiring | done |
| 0.7 | Add a formatter/linter (coding style) | done |

**Deferred from Phase 0 planner:** `abstract class BaseVerticle` / inheritance
beyond `VerticleBase` — teach in Phase 6 when a second verticle exists.

---

## Phase 1 — Async fundamentals

| Step | Title | Status |
|------|-------|--------|
| 1.1 | See the event loop block, on purpose | done |
| 1.2 | `Future` composition (`.compose()`, `.onFailure()`, `.recover()`) | done |
| 1.3 | Fix the block with `vertx.executeBlocking(...)` | done |
| 1.4 | Introduce the `Todo` record, use it for request parsing | done |
| 1.5 | Complete the record migration (repository → service → router) | done |

Note: the intentional `Thread.sleep` demo was cleaned up in Phase 2.1.

---

## Phase 2 — Full-stack extras: UI, files, sockets

| Step | Title | Status |
|------|-------|--------|
| 2.1 | Serve a basic UI with `StaticHandler` | done |
| 2.2 | File uploads: attach a file to a todo | done |
| 2.3 | Live updates over WebSocket | done |

**Optional side-exercise (only if user asks):** raw TCP `NetServer` echo —
standalone, not required for the Todo app.

---

## Phase 3 — Persistence & config

| Step | Title | Status |
|------|-------|--------|
| 3.1 | Make the storage layer async (still in-memory) | done |
| 3.2 | Externalize configuration with Vert.x Config | in-guide |
| 3.3 | Run Postgres in Docker + define the schema | planned |
| 3.4 | Implement `PostgresTodoRepository` (swap in `MainVerticle`) | planned |
| 3.5 | Schema migrations (Flyway or versioned SQL on startup) | planned |

### Planned teaching notes for 3.3–3.5

- **3.3:** `docker run` (or compose) Postgres; create `todos` table SQL; put
  `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` / `DB_PASSWORD` into
  `conf/local.json` (already gitignored from 3.2). Add `vertx-pg-client` to
  `pom.xml` (no version — depchain). Node analogy: connecting `pg` / `node-postgres`.
- **3.4:** New class `implements TodoRepository` using `Pool`; wire pool from
  config inside `startHttpServer`; one-line swap in `MainVerticle`. Prove
  `TodoService` / `TodoRouter` need no HTTP-layer changes. Keep
  "succeeded + null = 404" convention from 3.1.
- **3.5:** Versioned migration file(s); run before accepting traffic. Prefer
  the smallest approach that teaches the idea (manual SQL runner or Flyway) —
  pick one and justify in the **Why now**.

---

## Phase 4 — Correctness & resilience

| Step | Title | Status |
|------|-------|--------|
| 4.1 | Request validation (`vertx-web-validation`) | planned |
| 4.2 | Centralized error handling (`router.errorHandler`, `ctx.fail`) | planned |
| 4.3 | Circuit breaker around DB calls (`vertx-circuit-breaker`) | planned |
| 4.4 | Real integration tests (`WebClient` against routes) | planned |

### Planned teaching notes

- **4.1:** Declarative body/path validation; `POST /todos` without `title` →
  clean `400`. Replace / complement the hand-rolled `validate()` from 1.2.
- **4.2:** One place for JSON error bodies; replace ad-hoc
  `setStatusCode(404).end()` patterns. Express error-middleware analogy.
- **4.3:** Wrap repository/pool calls; simulate DB downtime → open state.
- **4.4:** Extend `TestMainVerticle`; POST then GET assert title. Use port `0`
  (teased at end of 3.2) so tests don't collide with a running dev server.

Suggested order inside Phase 4: validation → error handler → tests → circuit
breaker (breaker needs stable failure shapes from 4.2).

---

## Phase 5 — Auth & security

| Step | Title | Status |
|------|-------|--------|
| 5.1 | Basic auth as a stepping stone (`BasicAuthHandler`) | planned |
| 5.2 | JWT login + protect mutating routes (`vertx-auth-jwt`) | planned |

### Planned teaching notes

- **5.1:** Protect `POST`/`PUT`/`DELETE`; leave `GET` public (or document the
  choice). Hardcoded user is fine for learning.
- **5.2:** `POST /login` returns JWT; `JWTAuthHandler` on mutating `/todos*`
  routes. Config for secrets via `conf/local.json` / env (from Phase 3.2).

If the user wants JWT only, 5.1 can be skipped with an explicit note in the
guide — but prefer Basic first unless they push to skip.

---

## Phase 6 — Scaling, event bus, production

| Step | Title | Status |
|------|-------|--------|
| 6.1 | Split into `HttpVerticle` + store verticle over the Event Bus | planned |
| 6.2 | `abstract class BaseVerticle` shared start/stop logging | planned |
| 6.3 | Multiple instances (`DeploymentOptions.setInstances`) | planned |
| 6.4 | Health checks + Micrometer/Prometheus metrics | planned |
| 6.5 | Dockerfile + `docker-compose.yml` (app + Postgres) | planned |

### Planned teaching notes

- **6.1:** Router sends `"todos.create"`-style messages; no direct repository
  calls from HTTP verticle. Pass config slices via `DeploymentOptions.setConfig`
  (teased in 3.2's `config()` vs `ConfigRetriever` aside).
- **6.2:** Inheritance payoff deferred from Phase 0.
- **6.3:** Observe requests across event-loop threads via logs.
- **6.4:** `/health` (DB connectivity) + `/metrics`.
- **6.5:** Fat jar in `eclipse-temurin:17-jre`; compose with Postgres; env/config
  from 3.2.

Optional later (only if user asks): GraalVM native image, gRPC, Kotlin
coroutines — listed in the guide's "Optional/advanced" section; do not invent
phases for them unless requested.

---

## How to pick the next sub-step number

1. If last heading is `Phase X.Y` and roadmap has `X.(Y+1)` as planned → write
   that.
2. If `X.Y` was the last planned step of phase X → write `Phase (X+1).1`.
3. If inserting a missing prerequisite, use the next unused Y in that phase
   (never renumber past steps already in the guide).
4. Do not create parallel numbering schemes (no `Phase 3a`).
