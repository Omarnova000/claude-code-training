# flask-api HTTP endpoint reference

Reference for every route in `app.py`. Everything below was checked by calling the running app (Flask 3.1.3 test client and `curl` against a copy; the repo's databases were not touched). Where observed behaviour differs from what the code intends, both are stated.

> **This is not a JSON API.** It is a server-rendered web app: requests use HTML forms, responses are HTML pages or `302` redirects, and errors are HTML pages. There are no JSON bodies, no API keys and no versioning. It is also a deliberately insecure teaching app; see [`SECURITY_NOTES.md`](SECURITY_NOTES.md) before exposing it anywhere.

## Conventions

| Topic | Behaviour |
| --- | --- |
| Base URL | `http://localhost:5000` (`python app.py` binds `0.0.0.0:5000`, debug on) |
| Authentication | Session cookie named `session` (signed with `SECRET_KEY` from `config.py`, `HttpOnly`). Set by `POST /login`, cleared by `GET /logout/`. |
| User ids | Case-insensitive; stored upper-case (`test` and `TEST` are the same user). |
| Roles | Anonymous, logged-in user, and `ADMIN` (the user whose id is `ADMIN`). |
| Request bodies | `application/x-www-form-urlencoded`, or `multipart/form-data` for uploads. |
| Success | Mostly `302` redirect to a page; pages return `200` HTML. |
| Trailing slashes | Routes declared with a trailing slash (`/public/`, `/private/`, `/admin/`, `/logout/`, `/delete_user/<id>/`) answer the slash-less URL with `308` to the slash form. Routes declared without one (`/login`, `/write_note`, `/delete_note/<id>`, ...) are exact. |
| Upload limit | 16 MiB (`MAX_CONTENT_LENGTH`); larger bodies get `413`. |

### Error responses

All errors are HTML pages rendered from `templates/page_<code>.html`.

| Status | When |
| --- | --- |
| `401` | Not logged in, or not allowed to touch the resource (not the owner, not `ADMIN`) |
| `403` | Attempt to delete the `ADMIN` account |
| `404` | Unknown path |
| `405` | Wrong HTTP method for the path (for example `GET /login`) |
| `413` | Upload larger than 16 MiB |
| `500` | Unhandled error. Several documented below are caused by missing validation, not by bad requests alone. |

## Endpoint summary

| Method | Path | Auth | Purpose | Success |
| --- | --- | --- | --- | --- |
| GET | `/` | none | Home page | `200` HTML |
| GET | `/public/` | none | Public page | `200` HTML |
| GET | `/private/` | user | Your notes and images | `200` HTML |
| GET | `/admin/` | `ADMIN` | User list | `200` HTML |
| POST | `/login` | none | Log in | `302` to `/` |
| GET | `/logout/` | none | Log out | `302` to `/` |
| POST | `/write_note` | user | Add a note | `302` to `/private/` |
| GET | `/delete_note/<note_id>` | owner | Delete a note | intended `302`; see [known defects](#known-defects) |
| POST | `/upload_image` | user | Upload an image | `302` to `/private/` |
| GET | `/delete_image/<image_uid>` | owner | Delete an image | intended `302`; see [known defects](#known-defects) |
| POST | `/add_user` | `ADMIN` | Create a user | `302` to `/admin/` |
| GET | `/delete_user/<id>/` | `ADMIN` | Delete a user | intended `302`; see [known defects](#known-defects) |
| GET | `/static/<path>` | none | Static assets (Flask built-in) | `200` |

## Pages

### `GET /`
Home page. `200 text/html`.

### `GET /public/`
Public page, no login needed. `200 text/html`.

### `GET /private/`
Lists the logged-in user's notes (with timestamps and delete links) and uploaded images, plus the note and upload forms.

| Status | Meaning |
| --- | --- |
| `200` | HTML page |
| `401` | No session |

### `GET /admin/`
Lists all users with delete links and the add-user form.

| Status | Meaning |
| --- | --- |
| `200` | HTML page (session user is `ADMIN`) |
| `401` | Anyone else, including anonymous |

## Authentication

### `POST /login`
Form fields:

| Field | Required | Notes |
| --- | --- | --- |
| `id` | yes | Upper-cased before lookup |
| `pw` | yes | Compared to the stored SHA-256 hash |

Always answers `302` to `/`, whether or not the credentials were right; there is no error message. Check success by requesting `/private/` afterwards (`200` means logged in).

| Status | Meaning |
| --- | --- |
| `302` | Redirect to `/` (session cookie set only if the credentials matched) |
| `405` | Sent with `GET` |
| `500` | `id` field missing |

### `GET /logout/`
Clears the session. `302` to `/`. Safe to call when not logged in.

## Notes

### `POST /write_note`
| Field | Required | Notes |
| --- | --- | --- |
| `text_note_to_take` | yes | Note text |

| Status | Meaning |
| --- | --- |
| `302` | Redirect to `/private/`; note saved |
| `500` | Not logged in (the handler reads the session without checking it) |

### `GET /delete_note/<note_id>`
`note_id` is the 40-character hex id shown in the delete link on `/private/`. Intended: delete the note if the session user owns it, then redirect to `/private/`.

| Status | Meaning |
| --- | --- |
| `401` | Session user does not own the note (or not logged in) |
| `500` | Observed for the owner too, and for unknown ids; see [known defects](#known-defects) |

## Images

### `POST /upload_image`
`multipart/form-data`.

| Field | Required | Notes |
| --- | --- | --- |
| `file` | yes | Extension must be `png`, `jpg`, `jpeg` or `gif` (case-insensitive); checked by file name only, not content |

The file is saved as `image_pool/<sha1>-<secured filename>` and recorded for the user. Validation problems flash a message and still redirect.

| Status | Meaning |
| --- | --- |
| `302` | Redirect to `/private/` for: success, no `file` part, empty file name, or a disallowed extension (nothing saved for the last three) |
| `413` | Body over 16 MiB |
| `500` | Not logged in (the file is written to disk before the missing session is noticed) |

### `GET /delete_image/<image_uid>`
`image_uid` is the 40-character hex id in the delete link on `/private/`. Intended: delete the record and file if the session user owns it.

| Status | Meaning |
| --- | --- |
| `401` | Session user does not own the image |
| `500` | Observed for the owner and for unknown uids; see [known defects](#known-defects) |

## User administration (`ADMIN` only)

### `POST /add_user`
| Field | Required | Notes |
| --- | --- | --- |
| `id` | yes | Stored upper-case. Must not already exist and must not contain a space or `'` |
| `pw` | yes | Stored as unsalted SHA-256; no policy |

| Status | Meaning |
| --- | --- |
| `302` | Redirect to `/admin/`; user created |
| `200` | Admin page re-rendered with a "duplicate" or "invalid id" message |
| `401` | Not `ADMIN` |
| `500` | `id` or `pw` field missing |

### `GET /delete_user/<id>/`
Intended: delete the user, their notes, images and image files, then redirect to `/admin/`.

| Status | Meaning |
| --- | --- |
| `403` | `id` is `ADMIN` (cannot be deleted) |
| `401` | Not `ADMIN` |
| `500` | Observed for existing users; see [known defects](#known-defects) |

## Known defects

Observed while documenting; none was fixed here because this folder is a read-only teaching target.

- **Deletes never complete.** `/delete_note/<id>`, `/delete_image/<uid>` and `/delete_user/<id>/` return `500` for valid ids. `database.py` passes `(id)` instead of `(id,)` to SQLite, so a 40-character string is treated as 40 parameters (`ProgrammingError: Incorrect number of bindings supplied. The current statement uses 1, and there are 40 supplied`). The note stays in the list. ([SECURITY_NOTES.md](SECURITY_NOTES.md) issue 12.)
- **Missing login causes `500`, not `401`**, on `POST /write_note` and `POST /upload_image` (`KeyError: 'current_user'`); the upload is saved to disk first. (Issues 6 and 7.)
- **Missing form fields cause `500`** on `/login` and `/add_user`. (Issue 7.)
- **State-changing `GET` routes** (`/delete_*`, `/logout/`) have no CSRF protection. (Issue 9.)
- **`/login` always redirects to `/`**, so clients cannot tell success from failure without a follow-up request.

## Examples

Log in, save the cookie, add a note and read the private page:

```bash
curl -c jar.txt -d "id=test&pw=123456" http://localhost:5000/login          # 302 -> /
curl -b jar.txt -d "text_note_to_take=hello" http://localhost:5000/write_note # 302 -> /private/
curl -b jar.txt http://localhost:5000/private/                              # 200 HTML
```

Upload an image:

```bash
curl -b jar.txt -F "file=@photo.png" http://localhost:5000/upload_image     # 302 -> /private/
```

Anonymous access is refused:

```bash
curl -o /dev/null -w "%{http_code}\n" http://localhost:5000/private/        # 401
```

Wrong method:

```bash
curl -o /dev/null -w "%{http_code}\n" http://localhost:5000/login           # 405
```

Admin adds a user (default test accounts are listed in the [README](README.md): `admin`/`admin`, `test`/`123456`):

```bash
curl -c admin.txt -d "id=admin&pw=admin" http://localhost:5000/login
curl -b admin.txt -d "id=newuser&pw=s3cret" http://localhost:5000/add_user  # 302 -> /admin/
```

Replace `http://localhost:5000` if you run the app on another host or port.
