# flask-api Security Notes

## Scope and method

This is a read-only security review of the deliberately insecure teaching app in `app.py`, `database.py` and `config.py`. A security reviewer found the issues below, and a second agent confirmed each one against the code and designed a test for it. No code was run. Severities are the reviewer's and are debatable: a separate verification pass rated some lower (for example `SECRET_KEY` as high rather than critical, debug mode as medium) because this is an intentionally insecure teaching app. Test designs assume Flask's test client with temporary copies of the databases, never the real ones.

## Summary

| ID | Severity | Location | Class | Title |
|----|----------|----------|-------|-------|
| 1 | Critical | config.py:1 | Hardcoded secret | Weak committed SECRET_KEY allows forged admin session |
| 2 | Critical | app.py:204 | Misconfiguration | Debug mode on, bound to 0.0.0.0 |
| 3 | High | database.py:82 (from app.py:93) | SQL injection | note_id in /delete_note |
| 4 | High | database.py:137 (from app.py:132) | SQL injection | image_uid in /delete_image |
| 5 | High | database.py:68, :123 | SQL injection | Session user and admin id in queries |
| 6 | High | app.py:118-125 | Unauthenticated upload | File saved before login check; extension-only validation |
| 7 | Medium | app.py:86-87,149-150,181,194; database.py:26,59 | Missing auth / input checks | Unauthenticated write_note; missing fields cause 500 |
| 8 | Medium | app.py:187 | Weak validation | add_user id blacklist, no password policy |
| 9 | Medium | app.py:91,130,155,160 | CSRF | State-changing GET routes, no tokens, no SameSite |
| 10 | Medium (partly confirmed) | database.py:26,59 | Weak password storage | Unsalted SHA-256, non-constant-time compare |
| 11 | Medium (documentation) | README.md:45 | Default credentials | Documented admin/admin, test/123456 |
| 12 | Low | database.py:35,42,51,105,150 | Bug | Delete calls pass (id) not (id,) |
| 13 | Low | database.py:84,139; app.py:136,169 | Error handling | Missing rows/files cause 500 |
| 14 | Low | app.py:147-153 | Brute force | No rate limiting on /login |

## Issues

### 1. Hardcoded SECRET_KEY (Critical) - config.py:1
**What:** `SECRET_KEY = "fdsafasd"` is weak and committed to the repo.
**Impact:** Anyone can sign a session cookie `{"current_user":"ADMIN"}`. `app.py:70,162,179` trust it, giving admin access without a password.
**Fix:** Use a random key from an environment variable and rotate it.
**Test:** Forge a cookie with the known key and GET `/admin/`; expect 401. Assert the key is not the literal.

### 2. Debug mode on all interfaces (Critical) - app.py:204
**What:** `app.run(debug=True, host="0.0.0.0")`.
**Impact:** The Werkzeug debugger is reachable from the network and leaks tracebacks.
**Fix:** Debug off, bind to 127.0.0.1, use a production WSGI server.
**Test:** Stub `Flask.run` and assert debug is not True and host is not 0.0.0.0.

### 3. SQL injection in delete_note (High) - database.py:82
**What:** `note_id` from the URL `/delete_note/<note_id>` is concatenated into `SELECT user FROM notes` (called from `app.py:93`). It runs before any login check.
**Impact:** Blind boolean oracle and ownership check bypass.
**Fix:** Parameterized query, handle a missing row, require login first.
**Test:** Payloads like `zz' OR '1'='1` must not return a user; an anonymous request gives 401/404, never 500.

### 4. SQL injection in delete_image (High) - database.py:137
**What:** `image_uid` from `/delete_image/<image_uid>` uses the same concatenation pattern (called from `app.py:132`).
**Impact:** Same as issue 3.
**Fix and test:** Same as issue 3.

### 5. SQL injection via session user and admin id (High) - database.py:68, :123
**What:** The session user (`app.py:52,58`) and the admin URL param `id` (`app.py:167`) are concatenated or `.format`-ted into queries.
**Impact:** Reachable with a forged session or through the blacklist-only id filter.
**Fix:** Bound parameters.
**Test:** `read_note_from_db` and `list_images_for_user` with an OR payload must return `[]`.

### 6. Unsafe image upload (High) - app.py:118-125
**What:** `/upload_image` saves the file (line 123) before checking login; the first session use is line 125, which raises KeyError for anonymous users. Only the file extension is checked.
**Impact:** Anonymous users can write files to the server; non-image content can be uploaded.
**Fix:** Require login first, verify image content, cap upload size.
**Test:** An anonymous upload is rejected and nothing is written; non-image bytes named `x.png` are rejected.

### 7. Missing authentication and input checks (Medium) - app.py:86-87,149-150,181,194; database.py:26,59
**What:** `/write_note` works without login; missing `id`/`pw` form fields raise AttributeError/KeyError.
**Impact:** Unauthenticated writes and 500 errors on malformed requests.
**Fix:** Validate presence, type and length; return 400/401.
**Test:** Anonymous POST `/write_note` gives 401; missing fields never give 500.

### 8. Weak add_user validation (Medium) - app.py:187
**What:** Id validation is a blacklist (space and single quote only); there are no empty, length or charset checks and no password policy.
**Impact:** Malformed ids and weak passwords are accepted.
**Fix:** Allowlist such as `^[A-Za-z0-9_]{3,32}$` and a minimum password length.
**Test:** Bad ids and weak passwords leave `list_users()` unchanged.

### 9. CSRF exposure (Medium) - app.py:91,130,155,160
**What:** State-changing routes use GET; there are no CSRF tokens and no `SESSION_COOKIE_SAMESITE`.
**Impact:** A third-party page can trigger deletes in a logged-in user's session.
**Fix:** Use POST/DELETE with CSRF tokens; set SameSite=Lax and Secure.
**Test:** GET on delete routes gives 405 and deletes nothing; SAMESITE is configured.

### 10. Weak password hashing (Medium, partly confirmed) - database.py:26,59
**What:** Passwords use unsalted SHA-256 with a non-constant-time compare. The practical timing risk is low because hashes are compared.
**Impact:** Identical passwords share hashes and are cheap to crack.
**Fix:** `werkzeug.security` password hashes, or argon2/bcrypt.
**Test:** Two users with the same password have different stored hashes.

### 11. Documented default credentials (Medium, documentation) - README.md:45
**What:** The README documents admin/admin and test/123456. This is intentional in a teaching repo. Whether the shipped `users.db` matches was not verified.
**Impact:** Known credentials if used outside the classroom.
**Fix:** No defaults in real use; force a password change.
**Test:** `verify("ADMIN","admin")` is False on the shipped db copy.

### 12. Delete calls pass (id) instead of (id,) (Low) - database.py:35,42,51,105,150
**What:** sqlite3 raises ProgrammingError for ids longer than one character.
**Impact:** Delete user/note/image all return 500. `FUN_delete_user` removes image files (`app.py:167-170`) before the failing DB delete, leaving inconsistent data.
**Fix:** One-element tuples; do the DB delete first, then files.
**Test:** `delete_user_from_db("ALICE")` removes the rows without error.

### 13. Missing rows and files cause 500 (Low) - database.py:84,139; app.py:136,169
**What:** `fetchone()[0]` and `[...][0]` on missing rows/files raise TypeError/IndexError.
**Impact:** 500 instead of 404.
**Fix:** Check for None/empty.
**Test:** Unknown ids give 401/404, not 500.

### 14. No login rate limiting (Low) - app.py:147-153
**What:** `/login` has no throttling.
**Impact:** Unlimited password guessing.
**Fix:** Throttle or lock out.
**Test:** Repeated bad logins eventually get 429.

## Already fixed

- The login query in `verify()` (`database.py:24`) is now parameterized (commit ca9a12f). It is not an open issue.

## Not checked

- The binary `.db` files (schemas and seeded credentials).
- The Jinja templates (output escaping, CSRF token fields). A grep found no `|safe`, `Markup` or `render_template_string`.
- `requirements.txt`.
- How uploaded images are served.
- No code was run; all findings are from reading the source.
