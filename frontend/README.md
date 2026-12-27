# Music Player UI

A small React UI for the Spring Boot music-player API.

## Run locally

1. Start the backend on `http://localhost:8080` and make sure MySQL and Redis are available.
2. In this directory, install dependencies and start Vite:

   ```powershell
   npm install
   npm run dev
   ```

3. Open the URL printed by Vite (normally `http://localhost:5173`). Register or sign in with an API account.

Vite proxies `/api` requests to `http://localhost:8080`, so the browser does not need a separate CORS configuration. If the backend uses another address, create `frontend/.env.local` with:

```text
VITE_BACKEND_URL=http://localhost:8081
```

The UI includes login/register, songs (list/search/filter/add), queue controls, playlists, and playback state controls. The backend currently exposes playback metadata/state but no audio-stream endpoint, so this UI does not play sound.

