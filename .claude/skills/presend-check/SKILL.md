---
name: presend-check
description: Check a draft letter (.md file) before it is sent. Use when the user asks to pre-send check, proofread for sending, or verify a law-firm letter draft. Checks for a confidentiality disclaimer, a complete signature block, leftover placeholder text, one consistent date format, and client named by initials only. Report only; never edits files.
allowed-tools:
  - Read
---

# Pre-send check for a draft letter

Check the draft at `$ARGUMENTS`. **Never edit, create, or delete files.** Only read and report.

If the file is empty or blank, reply only: `Nothing to review: the draft is empty.` Run no checks and do not say READY.

## Checks

1. **Disclaimer:** the letter contains a confidentiality disclaimer.
2. **Signature:** the signature block has initials, a title, and a date.
3. **Placeholders:** no placeholder text is left, such as `[..]`, `TBD`, or `XX/XX`.
4. **Dates:** all dates in the letter use one format.
5. **Initials:** the client is named by initials only, never by full name. Text inside a placeholder (`[..]`, `TBD`, `XX/XX`) counts only as a placeholder failure, not an initials failure.

## Report format

One line per check. List FAIL lines first, most serious first, in this order: initials, disclaimer, placeholders, signature, dates. Then the PASS lines.

`PASS|FAIL - <check name> - <line number and quoted text, if it fails>`

Then one final line: `READY` if every check passes, otherwise `NOT READY`.
