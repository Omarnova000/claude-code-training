---
name: review-lyrics-change
description: Review a lyrics change on the current branch against main. Use when the user asks to review a lyrics change, review the lyrics-trainer diff, or check that lyrics code changes are tested. Checks that changed functions in src/ are tested through real imports and that relative imports in src/ end in .js. Report only; never edits files.
allowed-tools:
  - Read
  - Grep
  - Glob
  - Bash(git diff *)
---

# Review a lyrics change

Review this branch's diff against `main`. **Never edit, create, or delete files.** Only read and report.

## Steps

1. Get the diff with `git diff main...HEAD`. If `main` is not found, use `git diff origin/main...HEAD`. If the diff is empty, say so and stop.
2. Keep only changed files under a `src/` folder (in this repo: `exercises/javascript/lyrics-trainer/src/`). Ignore everything else.
3. For each function added or modified in those files, apply check A.
4. For every relative import in those files, apply check B.
5. Report.

## Checks

**A. Each changed function has a test that imports it from `src/`.**
- Find tests with Glob (`tests/**/*.test.ts` in the same project) and Grep for the function's name.
- Pass: a test file imports the function from a path under `src/` (for example `from '../src/parse'`) and calls it.
- Fail: no test mentions it, or a test defines its own copy of the logic instead of importing it. Name the copy's file and line.
- If the function cannot be imported (for example it is not exported), report that as the finding.

**B. Relative imports in `src/` end in `.js`.**
- Grep `src/` for `from '\./` and `from '\.\./` (and `import('./`).
- Fail any specifier that starts with `./` or `../` and does not end in `.js`. The project compiles with `tsc`, with no bundler, so the browser needs the extension.
- Ignore package imports (no leading dot) and type-only imports that compile away.

## Report format

A short list, one line per finding:

`path/to/file.ts:LINE - what is wrong (check A or B)`

- If a check passes, add one line: `A passes` or `B passes`.
- If nothing fails, reply: `No findings.`
- Do not propose edits beyond a few words, and do not apply any.
