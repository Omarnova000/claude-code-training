#!/bin/bash
# PostToolUse hook: run black on a Python file after Edit/Write.
# Receives the tool call as JSON on stdin. Requires jq and black.

FILE_PATH=$(jq -r '.tool_input.file_path // empty')

# Only act on existing .py files
case "$FILE_PATH" in
    *.py) ;;
    *) exit 0 ;;
esac
[ -f "$FILE_PATH" ] || exit 0

if ! command -v black >/dev/null 2>&1; then
    echo "black not installed; skipping format (pip install black)" >&2
    exit 0
fi

# Never block the session on a formatting problem (e.g. a syntax error mid-edit)
black --quiet "$FILE_PATH" 2>&1 >&2 || true
exit 0
