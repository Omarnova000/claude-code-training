---
name: new-project-repo
description: Open a new project repository (main branch, README.md, CLAUDE.md, .gitignore) from a Claude Code web session plus the GitHub website, then guide the setup. Use only when the user runs /new-project-repo or explicitly asks to start a new project repo.
disable-model-invocation: true
argument-hint: <project-name> <one-line purpose>
allowed-tools:
  - Read
  - Write
  - Edit
  - Bash(git *)
  - Bash(gh repo view *)
  - Bash(mkdir *)
  - Bash(ls *)
  - Bash(grep *)
  - Bash(sed *)
  - Bash(cp *)
---

# New project repository (web-only flow)

Arguments: `$ARGUMENTS` (first word = project name, rest = purpose). Templates: `${CLAUDE_SKILL_DIR}/templates/`.

This flow assumes the user works only in Claude on the web and on github.com: no terminal, no desktop app, nothing installed on their PC. Never tell them to run commands locally; do the work in this session and give GitHub clicks in plain steps.

Rules: never overwrite an existing folder or repo. Never commit client, staff, case or personal data. Pause for a yes before anything that leaves this session (creating a repo, pushing, updating the index).

## 1. Interview (skip what `$ARGUMENTS` already answers)

Ask in one message:
1. **Name**: if missing, propose 2-3 slugs, pattern `<area>-<topic>[-<year>]`, lowercase-kebab, no client or staff names.
2. **Purpose**: one sentence.
3. **Type**: `code`, `docs` (SOPs, templates, process material) or `automation`.
4. **Stack** (code/automation): language and package manager.
5. **Visibility**: private (default) or public (only if the user says so).
6. **GitHub owner**: personal account or organization.
7. **Index**: record the project in `projects-index.md` of this repo? (optional)

## 2. Preflight (stop and report on any failure)

- `git --version`; folder `../<name>` does not exist.
- `gh repo view <owner>/<name>`: if it exists, check whether it is empty (no commits). Empty and the user's own: reuse it. Has content: stop and propose a variant. Missing: continue.
- If an index was requested, read `projects-index.md` and flag names too similar to existing ones.

## 3. Get an empty GitHub repo

Creating repos from a session may be refused, so default to the website. Tell the user, in these steps:
1. Open github.com/new.
2. Owner = `<owner>`, Repository name = `<name>`, visibility as chosen.
3. Leave **Add a README**, **.gitignore** and **license** all unchecked (the repo must be empty).
4. Click **Create repository**, then reply "done".

(Optional shortcut: after a yes, try `gh repo create <owner>/<name> --private`; if it fails, use the steps above.)

## 4. Attach and clone

Use the session's `add_repo` tool for `<owner>/<name>` with push access, run the clone command it returns into `../<name>` (parent of the current repo), then `register_repo_root`. If the tool is missing or refuses, tell the user to start a new Claude Code web session with that repo selected, and stop after step 3 with the files ready to generate there.

## 5. Build the files on `main`

In `../<name>`: `git switch -c main` (an empty clone has no branch yet). Copy from `${CLAUDE_SKILL_DIR}/templates/`, replacing `{{NAME}}`, `{{TITLE}}`, `{{PURPOSE}}`, `{{TYPE}}`, `{{STACK}}`, `{{DATE}}`, `{{TEMPLATE_VERSION}}` (1.0):
- `README.md`, `CLAUDE.md`, and `.gitignore` from `gitignore-code.txt` (code/automation) or `gitignore-docs.txt` (docs).
- Edit CLAUDE.md "Commands" and "Conventions" to fit the stack; delete sections that do not apply. Remove leftover `{{...}}`.
- Only if asked: `LICENSE`, `AGENTS.md` (then add `@AGENTS.md` to CLAUDE.md).

## 6. Scan, commit, push (needs a yes)

Scan: `grep -rnE "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[a-z]{2,}|[0-9]{3}[- ][0-9]{3}[- ][0-9]{4}|(api|secret|token)[_-]?key" . --exclude-dir=.git`. Show hits and fix or confirm each.

Show the user the file list and ask for a yes. Then:
```
git add -A && git commit -m "Initial commit: README, CLAUDE.md, .gitignore"
git push -u origin main
git switch -c setup && git push -u origin setup
```
Use the commit trailers the session provides. `main` stays clean; work happens on `setup` and later branches.

## 7. Index (only if requested, needs a yes)

In this repo append `| <name> | <type> | <date> | https://github.com/<owner>/<name> |` to `projects-index.md` (create it with a header row if missing), commit on a branch and push.

## 8. Verify and report

Run `git log --oneline`, `git branch -a`, `git remote -v`, `ls -A` in `../<name>`. Report a checklist: main exists on GitHub, README and CLAUDE.md present, .gitignore active, no placeholders, `setup` branch pushed.

Then give the **what you still need** list, all in the browser:
1. On github.com: repo **Settings → Rules → Rulesets** (or Branches): protect `main` (require a pull request before merging).
2. Add collaborators under **Settings → Collaborators** if the project is shared.
3. Start your first task in a new Claude Code web session with this repo selected, beginning in plan mode.
4. Keep CLAUDE.md short; add a rule only when a correction repeats.
