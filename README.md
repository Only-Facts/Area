# AREA

AREA connects a trigger to reactions. A workflow has exactly one trigger, sequential reactions, and at most one condition that splits execution into a true and a false branch.

## Run

```sh
python3 backend/scripts/init_env.py
docker compose build backend web
docker compose build mobile
docker compose up --wait
```

| URL | Purpose |
| --- | --- |
| http://localhost:8081 | Web app; the Android APK is served at `/client.apk` |
| http://localhost:8080/swagger-ui.html | OpenAPI documentation |
| http://localhost:8080/about.json | Service catalogue |
| http://localhost:8080/actuator/health | Health of the database, scheduler, mail server and configured OAuth provider |
| http://localhost:8025 | Mailpit, which captures confirmation and workflow emails |

The first build compiles the Android APK and takes several minutes. Change ports in `.env` if they are taken.

### Android connectivity

`MOBILE_ALLOW_HTTP=true` in `.env` builds a development APK that accepts plain HTTP backends, so it can reach a local deployment. Leave it unset or `false` for production builds, which only accept HTTPS. To use a phone on the same network, set `PUBLISH_ADDRESS=0.0.0.0`, rebuild, and enter `http://<computer-LAN-IP>:8081` in the app's settings. The web server proxies the API.

### Optional providers

- Google sign-in: set `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`. The authorized redirect URI is `<WEB_URL>/login/oauth2/code/google`.
- GitHub OAuth connection: set `GITHUB_CLIENT_ID` and `GITHUB_CLIENT_SECRET`. The callback URL is `<WEB_URL>/api/v1/connections/github/oauth/callback`. Without it, connect GitHub with a personal access token.

Set `COOKIE_SECURE=true` behind HTTPS.

## Services

| Service | Connection | Triggers | Reactions | Reaction outputs |
| --- | --- | --- | --- | --- |
| Timer | none | every N minutes, daily at a UTC time | | |
| Weather (Open-Meteo) | none | temperature above or below a threshold | | |
| GitHub | OAuth or personal access token | new issue, new pull request | open an issue | `number`, `url` |
| Discord | webhook URL | | send a message | |
| Email | none | | email the account address | |

Reaction fields accept `{{variable}}` for trigger outputs and `{{stepId.output}}` for outputs of earlier reactions on the same path. Unknown, forward and cross-branch references are rejected when saving. A missing value at run time fails the reaction with a clear message, except for the `EXISTS` condition operator, which evaluates to false.

## Execution guarantees

- Every trigger event has a stable key. `(workflow, event key)` is unique, so a re-polled event never runs twice.
- A workflow is polled under a database lease, and each execution is claimed atomically, so concurrent pollers cannot process the same event.
- Each reaction records its own result. A run interrupted by a crash is marked failed, and any reaction in progress is marked `UNKNOWN`. Reactions are never retried automatically, because external providers cannot guarantee exactly-once delivery.
- Disabling a workflow stops polling and cancels its pending runs.

## Development

```sh
docker compose up -d postgres mailpit
cd backend && ./gradlew bootRun
cd web && npm ci && npm run dev
cd mobile && npm ci && npm run android
```

| Command | Effect |
| --- | --- |
| `make format` | Apply Spotless, Prettier and formatting fixes |
| `make format-check` | Verify formatting |
| `make lint` | Checkstyle and ESLint |
| `make typecheck` | Strict TypeScript checks |
| `make test` | Backend PostgreSQL integration tests and web/mobile unit tests |
| `make build` | Backend jar, web bundle and Android JavaScript bundle |
| `make check` | All of the above |
| `make scan` | Trivy dependency and secret scan; fails on HIGH or CRITICAL findings |

Backend tests use Testcontainers and need Docker. Run `./gradlew dependencies --write-locks` from `backend/` after changing Java dependencies.
