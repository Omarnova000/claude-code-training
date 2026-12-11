# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Shared conventions

Claude Code reads `AGENTS.md` only when a project has no `CLAUDE.md`. This repo has both, so it is imported explicitly. Course structure, lab design, teaching philosophy, slide/PDF workflow and content standards live there; do not duplicate them here.

@AGENTS.md

## Tool usage rule

Use only the MCP servers and tools the task actually needs, even if the user doesn't name them. Never call, load, list or probe other connected servers (e.g. Microsoft 365, Meetings, browser) just because they are available. This applies to subagents too. In this repo that normally means `gh` for GitHub and `context7` for library docs.

## Claude Code–specific notes

### Commands by sub-project
The repo is a collection of separate projects with different toolchains. There is no root-level test or lint command; `pnpm` at the root only drives the Slidev deck (`pnpm dev | build | export`).

| Project | Toolchain | Common commands |
|---|---|---|
| `exercises/javascript/lyrics-trainer` | npm, TypeScript, Vitest | `npm run build` (tsc), `npm test`, single file: `npx vitest run tests/<file>.test.ts`, `npm run serve` (builds, then serves `public/` on :5173) |
| `exercises/java/certificate-service` | Gradle wrapper, Java 21 | `./gradlew build`, `./gradlew bootRun`, single test: `./gradlew test --tests "com.kousen.cert.service.KeyStoreProviderTest"` |
| `exercises/python/flask-api`, `weather-app` | pip | `pip install -r requirements.txt && python app.py` (`weather-app` entry point is `main.py`) |
| `exercises/java/shopping-service` | Grails (`./grailsw`) | Legacy; see its README |
| `.claude/hooks/` | **Bun** (not npm/pnpm) | `bun install`, `bun run index.ts` |
| `evals/` | none (manual) | `cases.json` + `drafts/*.md` exercise the `presend-check` skill; log each run in `evals/RESULTS.md` |

Each of `lyrics-trainer` and `certificate-service` has its own `CLAUDE.md`; read it before working there.

### Project-level Claude config (`.claude/`)
- `settings.json` wires hooks: most events route through `bun .claude/hooks/index.ts <Event>`; `SessionEnd` runs `session-end-summary.sh` (output goes to gitignored `.claude/session-summaries/`); a `PreToolUse` guard blocks Edit/Write on `package-lock.json`.
- `.claude/skills/` (live: `modernize-java`, `presend-check`, `review-lyrics-change`, `security-review`) and `.claude/agents/security-reviewer.md` are *active* in this repo. The top-level `skills/` directory holds the copy-ready teaching versions, so keep the two in sync when editing one of the shared skills.
- `.mcp.json` registers project-scoped MCP servers: Context7 and Playwright (pinned, `--headless --isolated`; default file-access limits kept). Use them only when the task needs them.
- `hooks-examples/` is teaching material (shell scripts students copy), not hooks that run here.

### Gotchas
- Never commit `slides-export.pdf` (gitignored; built by CI).
- `lyrics-trainer/public/` contains compiled output from `src/`; rebuild with `npm run build` rather than hand-editing, and don't edit `package-lock.json` directly (hook-blocked).
- `lab_handout.md` describes Labs 5-8 on `flask-api` as read-only for students, but the repo history contains deliberate fixes there (e.g. `SECURITY_NOTES.md`, parameterized login query). Check lab text before further changing `flask-api` so exercises still have something to find.
- The `slides.md`, `lab_handout.md` and `instructor-guide.md` files cross-reference lab numbers; when reordering or renumbering labs, grep all three plus `half-day-outline.md`.
