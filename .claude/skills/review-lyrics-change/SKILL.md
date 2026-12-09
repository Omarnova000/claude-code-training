---
name: review-lyrics-change
description: Review a lyrics change on the current branch against main. Use when the user asks to review a lyrics change, review the lyrics-trainer diff, or check that lyrics code changes are tested. Checks that changed functions in src/ are tested through real imports, that relative imports in src/ end in .js, and that compiled files under public/ are git-ignored, not committed. Report only; never edits files.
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
2. Keep the changed files under a `src/` folder (in this repo: `exercises/javascript/lyrics-trainer/src/`) for checks A and B. For check C, use the full list of changed paths.
3. For each function added or modified in those files, apply check A.
4. For every relative import in those files, apply check B.
5. Apply check C.
6. Report.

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

**C. Compiled files under `public/` are ignored by git, not committed.**
- A compiled file is any `public/<name>.js` that has a matching `src/<name>.ts` in the same project (for example `public/script.js` and `public/parse.js`). Hand-written files with no `src/` counterpart (for example `public/service-worker.js`) are not compiled output; do not flag them.
- Fail: a compiled file appears in the diff (added or modified), meaning it is committed. Report its path.
- Fail: a compiled file is not covered by a pattern in the project's `.gitignore`. Read `.gitignore` and report the missing name (with line `.gitignore:1` if the file has no matching entry).
- Pass: no compiled file is in the diff and every one is covered by `.gitignore`.

## Report format

A short list, one line per finding:

`path/to/file.ts:LINE - what is wrong (check A, B or C)`

- If a check passes, add one line: `A passes`, `B passes` or `C passes`.
- If nothing fails, reply: `No findings.`
- Do not propose edits beyond a few words, and do not apply any.
