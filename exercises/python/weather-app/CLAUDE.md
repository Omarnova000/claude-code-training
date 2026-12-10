# Weather App

Small Flask app that shows current weather and a four-day noon forecast for a city, using the OpenWeather API. It is a course exercise (see `EXERCISE.md`): code is intentionally simple, with known gaps in tests and error handling.

## Project context
- **Single module:** all logic is in `main.py`. Routes: `/` (search form, POSTs then redirects), `/<city>` (forecast), `/error`.
- **Data flow:** city name → geocoding API (lat/lon) → current weather API → forecast API → `templates/city.html`.
- **Templates/static:** `templates/{index,city,error}.html`, CSS and assets in `static/`.
- **Deploy:** Heroku-style `Procfile` (`gunicorn main:app`).
- **No tests exist yet.** Add them under `tests/` with pytest when asked.

## Dependencies
`requirements.txt` pins compatible releases (`~=`): Flask, requests, python-dotenv, gunicorn.
- Add any new package to `requirements.txt` and say why. Prefer the standard library when it is enough.
- Add dev-only tools (pytest, black) to a separate `requirements-dev.txt`, not `requirements.txt`.

## Commands
```bash
python -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
flask --app main run --debug      # http://127.0.0.1:5000
```

## Configuration and secrets
- The API key is read from the `OWM_API_KEY` environment variable, loaded from `.env` (gitignored).
- Never hardcode, print or commit the key. Do not read or edit `.env`.

## Python standards
- Python 3, PEP 8, formatted with `black` (default settings, 88 columns).
- Type hints on new functions; short docstrings that explain why, not what.
- Names: `snake_case` functions and variables, `UPPER_CASE` constants (endpoint URLs stay at module top).
- Keep route functions thin. Move API calls and data shaping into helper functions so they can be tested with mocked `requests`.
- Always pass `timeout=` to `requests` calls, and handle HTTP errors and malformed or empty responses without a 500 where practical. Redirect to `/error` for unknown cities.
- Use `f-strings`; no bare `except:`; no `print` debugging left behind.
- Prefer small, focused changes. Do not rewrite unrelated code.

## Workflow
- Create a new branch before starting any exercise change.
- Run the app and exercise a real city search after behavior changes; run tests once they exist.
- Mock the OpenWeather API in tests. Never call it from automated tests.
