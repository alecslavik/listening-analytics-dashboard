# Dev Setup — Getting the Server Running

Run through these steps every time you sit down to work on this project.

## 1. Start Docker Desktop

Open the Docker Desktop app and wait for the whale icon in the system tray to
stop animating (fully started).

## 2. Start the Postgres container

From the **project root** (`listening_analytics_dashboard`, the folder that
contains `docker-compose.yml`):

```powershell
cd C:\Users\alecs\OneDrive\Desktop\Personal\listening_analytics_dashboard
docker compose up -d
docker ps
```

Confirm `listening-analytics-db` shows up as `Up` in the `docker ps` output.

## 3. Set your Spotify environment variables

These are **session-only** — they reset every time you open a new terminal.
Get your Client ID / Secret from https://developer.spotify.com/dashboard →
your app → Settings.

In the **same terminal** you'll use to run the server:

```powershell
$env:SPOTIFY_CLIENT_ID="your_client_id_here"
$env:SPOTIFY_CLIENT_SECRET="your_client_secret_here"
```

Verify they're set:

```powershell
echo $env:SPOTIFY_CLIENT_ID
echo $env:SPOTIFY_CLIENT_SECRET
```

⚠️ If you open a **new** terminal window later, you must re-run these two
`$env:` lines in that window too — they don't carry over.

## 4. Run the Spring Boot server

From the `backend` folder:

```powershell
cd C:\Users\alecs\OneDrive\Desktop\Personal\listening_analytics_dashboard\backend
.\mvnw.cmd spring-boot:run
```

Wait for `Started ListeningAnalyticsApiApplication in X seconds` with no
`[ERROR]` lines above it.

## 5. Log in to Spotify (if needed)

Restarting the server clears your login session. To log back in, visit:

```
http://127.0.0.1:8080/oauth2/authorization/spotify
```

Approve access if prompted.

## 6. Useful endpoints to test things are working

| URL | What it does |
|---|---|
| `http://127.0.0.1:8080/` | Confirms you're logged in, shows your Spotify name |
| `http://127.0.0.1:8080/sync` | Pulls your last 50 played tracks from Spotify into Postgres |
| `http://127.0.0.1:8080/analytics/top-artists` | JSON: your most-played artists |
| `http://127.0.0.1:8080/analytics/top-tracks` | JSON: your most-played tracks |
| `http://127.0.0.1:8080/analytics/total-listening-time` | JSON: total listening time |

## 7. Checking the database directly (optional)

```powershell
# Count rows
docker exec -it listening-analytics-db psql -U dev_user -d listening_analytics -c "SELECT COUNT(*) FROM listening_events;"

# See recent plays with real names
docker exec -it listening-analytics-db psql -U dev_user -d listening_analytics -c "SELECT t.name, a.name, le.played_at FROM listening_events le JOIN tracks t ON le.track_id = t.id JOIN artists a ON t.artist_id = a.id ORDER BY le.played_at DESC LIMIT 10;"
```

## 8. Wiping all data (start fresh)

```powershell
docker exec -it listening-analytics-db psql -U dev_user -d listening_analytics -c "TRUNCATE listening_events, tracks, artist_genres, artists RESTART IDENTITY CASCADE;"
```

## Common issues

- **"client_id: Invalid" on Spotify login** → your env vars aren't set in
  this terminal session, or the app was started before you set them. Set
  vars first, then start the server in the *same* window.
- **Postgres connection refused** → Docker Desktop isn't running, or the
  container isn't started. Redo step 1–2.
- **`./mvnw` not recognized** → on Windows use `.\mvnw.cmd`, not `./mvnw`.
- **Whitelabel error page** → you either aren't logged in yet (step 5), or
  you hit a URL with no matching `@GetMapping`.

## Project status (update this as you go)

- [x] Spring Boot + Postgres running locally via Docker
- [x] JPA entities: Artist, Track, ListeningEvent
- [x] Spotify OAuth2 login working
- [x] `/sync` pulls real listening history into the database
- [x] Analytics endpoints: top artists, top tracks, total listening time
- [ ] Genre tracking — **dropped**: Spotify's API no longer reliably returns
      artist genre data for new apps (confirmed via Spotify developer
      community reports, not a bug in this project)
- [ ] Scheduled auto-sync (currently manual via `/sync`)
- [ ] Frontend (React) — not started
