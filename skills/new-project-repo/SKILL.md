---
name: new-project-repo
description: Open a new project repository from scratch with a main branch, README.md, CLAUDE.md and .gitignore, then guide the setup. Use only when the user runs /new-project-repo or explicitly asks to start a new project repo.
disable-model-invocation: true
argument-hint: <project-name> <one-line purpose>
allowed-tools:
  - Read
  - Write
  - Edit
  - Bash(git *)
  - Bash(gh auth status)
  - Bash(gh repo view *)
  - Bash(mkdir *)
  - Bash(ls *)
  - Bash(grep *)
  - Bash(sed *)
  - Bash(cp *)
---

# New project repository

Arguments: `$ARGUMENTS` (first word = project name, rest = purpose). Templates live in `${CLAUDE_SKILL_DIR}/templates/`.

Rules: never overwrite an existing folder or repo. Never commit client, staff, case or personal data. Pause for confirmation before anything that leaves this computer (push, repo creation, index update).

## 1. Interview (skip what `$ARGUMENTS` already answers)

Ask in one message:
1. **Name**: if missing, propose 2-3 slugs from the purpose, pattern `<area>-<topic>[-<year>]`, lowercase-kebab, no client or staff names.
2. **Purpose**: one sentence.
3. **Type**: `code` (app/script), `docs` (SOPs, templates, process material) or `automation` (scheduled or scripted workflow).
4. **Stack** (code/automation only): language and package manager.
5. **Visibility**: private (default) or public. Public only if the user says so.
6. **GitHub owner**: personal account or an organization.
7. **Index**: add this project to a private hub repo's `projects-index.md`? (optional)

## 2. Preflight (stop and report on any failure)

- `git --version`; `gh auth status` (if gh is missing or signed out, still build locally and tell the user to run `gh auth login` before step 7).
- Current folder is NOT inside a git repo (`git rev-parse --is-inside-work-tree` must fail). If it is, ask the user to `cd` to a parent folder such as `~/projects`.
- Folder `./<name>` does not exist.
- `gh repo view <owner>/<name>` fails (name is free). If taken, propose a variant, never reuse.
- If an index was requested, read the hub's `projects-index.md` and flag names too similar to existing ones.

## 3. Create locally

```
mkdir <name> && cd <name> && git init -b main
```

## 4. Render files from templates

Copy from `${CLAUDE_SKILL_DIR}/templates/` and replace `{{NAME}}`, `{{TITLE}}` (readable title), `{{PURPOSE}}`, `{{TYPE}}`, `{{STACK}}`, `{{DATE}}` (today), `{{TEMPLATE_VERSION}}` (1.0):
- `README.md` and `CLAUDE.md` for every type.
- `.gitignore` from `gitignore-code.txt` (code/automation) or `gitignore-docs.txt` (docs).
- Then edit CLAUDE.md "Commands" and "Conventions" to match the stack and type; delete sections that do not apply. Remove any leftover `{{...}}`.
- Optional, only if asked: `LICENSE`, `AGENTS.md` (then add `@AGENTS.md` to CLAUDE.md).

## 5. Scan before committing

`grep -rnE "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[a-z]{2,}|[0-9]{3}[- ][0-9]{3}[- ][0-9]{4}|(api|secret|token)[_-]?key" .` (excluding `.git`). Show hits; fix or confirm each. Check `.env` is ignored.

## 6. First commit, then a working branch

```
git add -A && git commit -m "Initial commit: README, CLAUDE.md, .gitignore"
git switch -c setup
```
Add this trailer to the commit message when the session provides one. `main` stays clean; work happens on branches.

## 7. Publish (needs the user's yes)

Show the exact command, then wait:
`gh repo create <owner>/<name> --private --source . --remote origin --push` (use `--public` only if chosen). After a yes, run it, then `git push -u origin setup`.

## 8. Index (only if requested, needs a yes)

In the hub repo, append one line to `projects-index.md`: `| <name> | <type> | <date> | <repo URL> |`, commit, push.

## 9. Verify and report

Run `git log --oneline`, `git branch -a`, `git remote -v`, `ls -A`. Report a checklist: main exists, README and CLAUDE.md present, .gitignore active, no placeholders left, remote set (or "local only"). Then give the **what you still need** list: runtime installed (Node/Python), first real task prompt (start in plan mode), branch protection on main in GitHub settings, collaborators, and a reminder that CLAUDE.md should stay short and be updated when a correction repeats.
