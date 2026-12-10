---
description: Safely update Python dependencies
allowed-tools: Bash, Read, Edit
argument-hint: [package]
---

Safely update Python dependencies in requirements.txt or pyproject.toml. Target: $ARGUMENTS (empty means all outdated packages).

1. Create a new branch first. Never update on main.
2. Read the dependency file, install into a venv, and run the tests (or start the app) to get a working baseline.
3. Run `pip list --outdated` and note current -> latest versions and major bumps.
4. Update in small steps: patch/minor first, majors one at a time. Edit the pin in place, keeping the existing pin style.
5. After each step, reinstall, run tests and `pip check`. If it fails, revert that edit and note why.
6. For major bumps, read the changelog for breaking changes and flag security fixes.
7. Report a table of package, old -> new, result and anything skipped, then commit with a message listing the bumps.

Do not hand-edit lockfiles, add new dependencies, or update unrelated packages.
