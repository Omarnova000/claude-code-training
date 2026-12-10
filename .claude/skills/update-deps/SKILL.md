---
name: update-deps
description: Safely update Python dependencies. Use when working with requirements.txt or pyproject.toml, or when asked to update, upgrade or bump Python packages.
paths:
  - "**/requirements*.txt"
  - "**/pyproject.toml"
allowed-tools:
  - Bash
  - Read
  - Edit
---

# Update Python dependencies safely

Target: `$ARGUMENTS` (a package name, or empty for all outdated packages).

1. **Branch first.** Create a new branch for this change. Never update on `main`.
2. **Baseline.** Read `requirements.txt` / `pyproject.toml`. Create a venv, install, and run the tests (or start the app) so you know it works *before* changing anything.
3. **Find updates.** `pip list --outdated`. Note each package's current → latest version and whether it is a major bump.
4. **Update in small steps.** Patch/minor bumps first, one package or related group at a time; majors one by one. Edit the version pin in place, keeping the existing pin style (`~=`, `==`).
5. **Verify after each step.** Reinstall, run tests, and run `pip check`. If a step fails, revert that edit and record why instead of forcing it.
6. **Review risk.** For major bumps, read the changelog for breaking changes. Flag anything security-related.
7. **Report.** Table of package, old → new, result, and anything skipped. Commit with a message listing the bumps.

Rules: do not touch lockfiles by hand; do not add new dependencies; do not update unrelated packages.
