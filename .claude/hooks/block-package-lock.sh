#!/bin/bash
# PreToolUse hook: block Edit/Write on package-lock.json.
# Claude Code sends the tool call as JSON on stdin. Requires jq.
# Exit 2 blocks the call and feeds stderr back to Claude.

FILE_PATH=$(jq -r '.tool_input.file_path // empty')

if [ "$(basename -- "$FILE_PATH")" = "package-lock.json" ]; then
  echo "Blocked: do not edit package-lock.json directly. Change package.json and run npm install instead." >&2
  exit 2
fi

exit 0
