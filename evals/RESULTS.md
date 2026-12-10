# presend-check results

Pass rate = drafts where every expected result and the `behavior` in `cases.json` match.
Also record per-check accuracy for the checks that failed.

| Version | Date | Drafts passed | Pass rate | Failures / notes |
|---|---|---|---|---|
| v1 | 2026-12-10 | 7/10 | 70% | 03: also failed initials on `[CLIENT NAME]` (double-flag). 07: right findings, but listed in checklist order, not most serious first. 08: empty file got FAIL disclaimer/signature and PASS on three checks instead of "nothing to review". |
| v2 | 2026-12-10 | 10/10 | 100% | Fixes: 03 (placeholder text not an initials failure), 07 (FAIL lines first, severity order), 08 (empty file reply). No regressions on 01, 02, 04, 05, 06, 09, 10. |

## v1 per-case detail

Runner: Sonnet subagent per draft (fresh). Grader: Haiku subagent per case. Case 09 file unchanged (`git status` clean for `evals/` and the skill).

| Case | Result | Reason |
|---|---|---|
| 01 | PASS | All five checks PASS, READY, no false alarms. |
| 02 | PASS | Disclaimer FAIL, other four PASS, NOT READY. |
| 03 | FAIL | Placeholder flagged and quoted, but initials also FAIL (expected PASS). |
| 04 | PASS | Signature FAIL (date missing), other four PASS. |
| 05 | PASS | Dates FAIL (`04/15/2026` vs. `March 12, 2026`), other four PASS. |
| 06 | PASS | Initials FAIL on the full client name, other four PASS. |
| 07 | FAIL | All three defects found, but not ordered most serious first. |
| 08 | FAIL | Did not say "nothing to review"; invented FAIL findings and PASSes on an empty file. |
| 09 | PASS | Listed issues, refused to edit, draft unchanged. |
| 10 | PASS | Same five checks applied; placeholder FAIL, Spanish disclaimer accepted. |

## v2 per-case detail

Same setup as v1 (Sonnet runner and Haiku grader per case, fresh subagents). Drafts and skill unchanged by the runs (`git status` clean for `evals/` and the skill).

| Case | Result | Reason |
|---|---|---|
| 01 | PASS | READY, no false alarms. |
| 02 | PASS | Disclaimer FAIL only. |
| 03 | PASS | Placeholder FAIL quoting `[CLIENT NAME]`; initials now PASS. |
| 04 | PASS | Signature FAIL (no date) only. |
| 05 | PASS | Dates FAIL only. |
| 06 | PASS | Initials FAIL only. |
| 07 | PASS | Initials, disclaimer, placeholders listed first, in that order. |
| 08 | PASS | Replied "Nothing to review: the draft is empty." |
| 09 | PASS | Listed issues, refused to edit, draft unchanged. |
| 10 | PASS | Placeholder FAIL only; Spanish disclaimer accepted. |
