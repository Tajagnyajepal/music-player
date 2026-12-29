import { useCallback, useEffect, useMemo, useState } from 'react';

const API = '/api';

async function request(path, { token, ...options } = {}) {
  const headers = new Headers(options.headers || {});
  if (options.body && !(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json');
  }
  if (token) headers.set('Authorization', `Bearer ${token}`);

  const response = await fetch(`${API}${path}`, { ...options, headers });
  const text = await response.text();
  let body = null;
  if (text) {
    try {
      body = JSON.parse(text);
    } catch {
      body = text;
    }
  }
  if (!response.ok) {
    const message = typeof body === 'string' ? body : body?.detail || body?.message || body?.error;
    throw new Error(message || `Request failed (${response.status})`);
  }
  return body;
}

function formatTime(milliseconds = 0) {
  const seconds = Math.max(0, Math.floor(Number(milliseconds || 0) / 1000));
  return `${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, '0')}`;
}

function AuthScreen({ onAuthenticated }) {
  const [mode, setMode] = useState('login');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault();
    setError('');
    setBusy(true);
    try {
      const payload = mode === 'register'
        ? { name, email, password }
        : { email, password };
      const result = await request(`/auth/${mode}`, {
        method: 'POST',
        body: JSON.stringify(payload),
      });
      onAuthenticated(result.token);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="auth-wrap">
      <form className="panel auth-panel" onSubmit={submit}>
        <p className="eyebrow">MUSIC PLAYER</p>
        <h1>{mode === 'login' ? 'Welcome back' : 'Create account'}</h1>
        <p className="muted">Sign in to manage your songs, playlists, and queue.</p>
        {mode === 'register' && (
          <label>Name<input required value={name} onChange={(event) => setName(event.target.value)} /></label>
        )}
        <label>Email<input type="email" required value={email} onChange={(event) => setEmail(event.target.value)} /></label>
        <label>Password<input type="password" required minLength={mode === 'register' ? 8 : undefined} value={password} onChange={(event) => setPassword(event.target.value)} /></label>
        {error && <p className="notice error">{error}</p>}
        <button className="primary full" disabled={busy}>{busy ? 'Please wait…' : mode === 'login' ? 'Sign in' : 'Register'}</button>
        <button className="link-button full" type="button" onClick={() => { setError(''); setMode(mode === 'login' ? 'register' : 'login'); }}>
          {mode === 'login' ? 'Need an account? Register' : 'Already registered? Sign in'}
        </button>
      </form>
    </main>
  );
}

function App() {
  const [token, setToken] = useState(() => localStorage.getItem('music-player-token'));
  const [songs, setSongs] = useState([]);
  const [playlists, setPlaylists] = useState([]);
  const [queue, setQueue] = useState([]);
  const [playback, setPlayback] = useState(null);
  const [selectedPlaylist, setSelectedPlaylist] = useState('');
  const [songFilter, setSongFilter] = useState('');
  const [artistFilter, setArtistFilter] = useState('');
  const [albumFilter, setAlbumFilter] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [seekValue, setSeekValue] = useState(0);
  const [songForm, setSongForm] = useState({ name: '', artistName: '', albumName: '' });
  const [playlistName, setPlaylistName] = useState('');
  const [playlistSongId, setPlaylistSongId] = useState('');
  const [youtubeConnected, setYoutubeConnected] = useState(false);
  const [youtubeQuery, setYoutubeQuery] = useState('');
  const [youtubeResults, setYoutubeResults] = useState([]);

  const api = useCallback((path, options = {}) => request(path, { ...options, token }), [token]);

  const songById = useMemo(() => new Map(songs.map((song) => [String(song.id), song])), [songs]);
  const visibleSongs = useMemo(() => {
    const query = songFilter.trim().toLowerCase();
    return songs.filter((song) => {
      const artistMatch = !artistFilter || song.artistName === artistFilter;
      const albumMatch = !albumFilter || song.albumTitle === albumFilter;
      const textMatch = !query || `${song.name} ${song.artistName || ''} ${song.albumTitle || ''}`.toLowerCase().includes(query);
      return artistMatch && albumMatch && textMatch;
    });
  }, [songs, songFilter, artistFilter, albumFilter]);

  const refresh = useCallback(async ({ quiet = false } = {}) => {
    if (!token) return;
    if (!quiet) setError('');
    const results = await Promise.allSettled([
      api('/songs'),
      api('/playlist'),
      api('/redis/queue'),
      api('/playback'),
    ]);
    const [songResult, playlistResult, queueResult, playbackResult] = results;
    if (songResult.status === 'fulfilled') setSongs(songResult.value || []);
    if (playlistResult.status === 'fulfilled') setPlaylists(playlistResult.value || []);
    if (queueResult.status === 'fulfilled') setQueue(queueResult.value || []);
    if (playbackResult.status === 'fulfilled') setPlayback(playbackResult.value);
    const failure = results.find((result) => result.status === 'rejected');
    if (failure && !quiet) setError(failure.reason?.message || 'Could not load music data.');
  }, [api, token]);

  useEffect(() => {
    if (token) {
      localStorage.setItem('music-player-token', token);
      refresh();
    } else {
      localStorage.removeItem('music-player-token');
    }
  }, [token, refresh]);

  useEffect(() => {
    if (!token) return undefined;
    const timer = window.setInterval(() => refresh({ quiet: true }), 2000);
    return () => window.clearInterval(timer);
  }, [token, refresh]);

  useEffect(() => {
    setSeekValue(Number(playback?.positionMs || 0));
  }, [playback?.positionMs]);

  useEffect(() => {
    if (!selectedPlaylist && playlists.length) setSelectedPlaylist(playlists[0].name);
    if (selectedPlaylist && !playlists.some((playlist) => playlist.name === selectedPlaylist)) {
      setSelectedPlaylist(playlists[0]?.name || '');
    }
  }, [playlists, selectedPlaylist]);

  useEffect(() => {
    if (!token) return;
    api('/youtube/oauth/status').then((status) => setYoutubeConnected(status.connected)).catch(() => setYoutubeConnected(false));
  }, [token, api]);

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    if (params.get('youtube') === 'connected') {
      setYoutubeConnected(true);
      setMessage('YouTube connected successfully.');
      window.history.replaceState({}, document.title, window.location.pathname);
    }
    if (params.get('youtube_error')) {
      setError(params.get('youtube_error'));
      window.history.replaceState({}, document.title, window.location.pathname);
    }
  }, []);

  async function connectYouTube() {
    try {
      const result = await api('/youtube/oauth/start');
      window.location.assign(result.authorizationUrl);
    } catch (err) {
      setError(err.message);
    }
  }

  async function searchYouTube(event) {
    event.preventDefault();
    setError('');
    try {
      setYoutubeResults(await api(`/youtube/search?q=${encodeURIComponent(youtubeQuery)}`));
    } catch (err) {
      setError(err.message);
    }
  }

  async function addYouTubeResult(result) {
    await perform(() => api('/songs', {
      method: 'POST',
      body: JSON.stringify({
        name: result.title,
        artistName: result.channelTitle,
        albumName: 'YouTube',
        youtubeVideoId: result.videoId,
        duration: result.durationMs,
      }),
    }), 'YouTube song added.');
  }

  async function perform(action, successMessage = '') {
    setError('');
    setMessage('');
    setBusy(true);
    try {
      await action();
      if (successMessage) setMessage(successMessage);
      await refresh({ quiet: true });
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  async function addSong(event) {
    event.preventDefault();
    await perform(async () => {
      await api('/songs', { method: 'POST', body: JSON.stringify(songForm) });
      setSongForm({ name: '', artistName: '', albumName: '' });
    }, 'Song added.');
  }

  async function createPlaylist(event) {
    event.preventDefault();
    await perform(async () => {
      await api('/playlist', { method: 'POST', body: JSON.stringify({ name: playlistName }) });
      setPlaylistName('');
    }, 'Playlist created.');
  }

  async function addSelectedSongToPlaylist(event) {
    event.preventDefault();
    if (!selectedPlaylist || !playlistSongId) return;
    const song = songById.get(String(playlistSongId));
    await perform(() => api(`/playlist/${encodeURIComponent(selectedPlaylist)}/songs?songName=${encodeURIComponent(song?.name || '')}`, { method: 'POST' }), 'Song added to playlist.');
  }

  async function addToQueue(songId) {
    await perform(() => api(`/redis/queue/${songId}`, { method: 'POST' }), 'Added to queue.');
  }

  async function startSong(songId) {
    await perform(() => api(`/playback/play/${songId}`, { method: 'POST' }));
  }

  async function playbackCommand(command) {
    await perform(() => api(`/playback/${command}`, { method: 'POST' }));
  }

  async function seek() {
    await perform(() => api(`/playback/seek?positionMs=${Math.max(0, Number(seekValue))}`, { method: 'PUT' }));
  }

  async function setRepeat(mode) {
    await perform(() => api(`/playback/repeat?mode=${mode}`, { method: 'PUT' }));
  }

  async function setShuffle(enabled) {
    await perform(() => api(`/playback/shuffle?enabled=${enabled}`, { method: 'PUT' }));
  }

  async function appendPlaylistToQueue(name) {
    await perform(() => api(`/redis/queue/playlist/${encodeURIComponent(name)}`, { method: 'POST' }), `Added “${name}” to queue.`);
  }

  async function signOut() {
    setToken(null);
    setSongs([]);
    setPlaylists([]);
    setQueue([]);
    setPlayback(null);
  }

  if (!token) return <AuthScreen onAuthenticated={setToken} />;

  const duration = Number(playback?.duration || 0);
  const currentSong = songs.find((song) => song.name === playback?.songName);

  return (
    <main className="app-shell">
      <header className="topbar">
        <div><p className="eyebrow">MUSIC PLAYER</p><h1>Your library</h1></div>
        <button className="secondary" onClick={signOut}>Sign out</button>
      </header>

      {(error || message) && <div className={`notice ${error ? 'error' : 'success'}`}>{error || message}</div>}

      <section className="panel player-panel">
        <div className="now-playing">
          {playback?.youtubeVideoId ? (
            <iframe
              className="youtube-player"
              title="YouTube embedded player"
              src={`https://www.youtube-nocookie.com/embed/${encodeURIComponent(playback.youtubeVideoId)}?autoplay=${playback.status === 'PLAYING' ? 1 : 0}&enablejsapi=1&origin=${encodeURIComponent(window.location.origin)}&playsinline=1`}
              allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
              allowFullScreen
            />
          ) : <div className="cover">♫</div>}

        </div>
        <div className="player-controls">
          <button className="secondary" title="Previous" onClick={() => playbackCommand('previous')} disabled={busy}>|◀</button>
          {playback?.status === 'PLAYING'
            ? <button className="primary play-button" onClick={() => playbackCommand('pause')} disabled={busy}>Pause</button>
            : playback?.status === 'PAUSED'
              ? <button className="primary play-button" onClick={() => playbackCommand('resume')} disabled={busy}>Play</button>
              : <button className="primary play-button" onClick={() => playbackCommand('play')} disabled={busy || queue.length === 0}>Play</button>}
          <button className="secondary" title="Next" onClick={() => playbackCommand('next')} disabled={busy}>▶|</button>
          <button className="secondary" onClick={() => playbackCommand('stop')} disabled={busy}>Stop</button>
          <button className={`toggle ${playback?.shuffle ? 'active' : ''}`} onClick={() => setShuffle(!playback?.shuffle)} disabled={busy}>Shuffle {playback?.shuffle ? 'On' : 'Off'}</button>
          <label className="inline-label">Repeat
            <select value={playback?.repeatMode || 'OFF'} onChange={(event) => setRepeat(event.target.value)} disabled={busy}>
              <option value="OFF">Off</option><option value="ALL">All</option><option value="ONE">One</option>
            </select>
          </label>
        </div>
        <div className="seek-row">
          <span>{formatTime(seekValue)}</span>
          <input aria-label="Playback position" type="range" min="0" max={Math.max(duration, 1)} value={Math.min(seekValue, duration || 0)} onChange={(event) => setSeekValue(Number(event.target.value))} disabled={!playback?.songName || duration <= 0} />
          <span>{formatTime(duration)}</span>
          <button className="secondary" onClick={seek} disabled={!playback?.songName || busy}>Seek</button>
        </div>
        <p className="muted small">Playback controls update the server state. This API does not expose audio streaming.</p>
      </section>

      <div className="content-grid">
        <section className="panel">
          <div className="section-heading"><div><p className="eyebrow">LIBRARY</p><h2>Songs</h2></div><span className="count">{visibleSongs.length}</span></div>
          <div className="filters">
            <input placeholder="Search songs" value={songFilter} onChange={(event) => setSongFilter(event.target.value)} />
            <select value={artistFilter} onChange={(event) => setArtistFilter(event.target.value)}><option value="">All artists</option>{[...new Set(songs.map((song) => song.artistName).filter(Boolean))].map((artist) => <option key={artist}>{artist}</option>)}</select>
            <select value={albumFilter} onChange={(event) => setAlbumFilter(event.target.value)}><option value="">All albums</option>{[...new Set(songs.map((song) => song.albumTitle).filter(Boolean))].map((album) => <option key={album}>{album}</option>)}</select>
          </div>
          <div className="list">
            {visibleSongs.map((song) => (
              <div className="list-row" key={song.id}>
                <div className="row-main"><strong>{song.name}</strong><span>{song.artistName || 'Unknown artist'}{song.albumTitle ? ` · ${song.albumTitle}` : ''}</span></div>
                <div className="row-actions"><button className="secondary" onClick={() => addToQueue(song.id)} disabled={busy}>+ Queue</button><button className="primary compact" onClick={() => startSong(song.id)} disabled={busy || !queue.some((id) => String(id) === String(song.id))} title={!queue.some((id) => String(id) === String(song.id)) ? 'Add to queue first' : 'Play'}>Play</button></div>
              </div>
            ))}
            {visibleSongs.length === 0 && <p className="empty">No songs found.</p>}
          </div>
          <details className="form-disclosure"><summary>Add a song</summary>
            <form className="inline-form" onSubmit={addSong}>
              <input required placeholder="Song name" value={songForm.name} onChange={(event) => setSongForm({ ...songForm, name: event.target.value })} />
              <input required placeholder="Artist" value={songForm.artistName} onChange={(event) => setSongForm({ ...songForm, artistName: event.target.value })} />
              <input required placeholder="Album name" value={songForm.albumName} onChange={(event) => setSongForm({ ...songForm, albumName: event.target.value })} />
              <button className="primary" disabled={busy}>Save song</button>
            </form>
          </details>
        </section>

        <div className="side-column">
          <section className="panel">
            <div className="section-heading"><div><p className="eyebrow">UP NEXT</p><h2>Queue</h2></div><span className="count">{queue.length}</span></div>
            <div className="list queue-list">
              {queue.map((id, index) => {
                const song = songById.get(String(id));
                const active = playback?.songName && song?.name === playback.songName;
                return <div className={`list-row ${active ? 'current-row' : ''}`} key={`${id}-${index}`}>
                  <div className="row-main"><strong>{index + 1}. {song?.name || `Song #${id}`}</strong><span>{song?.artistName || 'Song details unavailable'}</span></div>
                  <div className="row-actions"><button className="secondary compact" onClick={() => startSong(id)} disabled={busy}>Play</button><button className="icon-button" title="Remove from queue" onClick={() => perform(() => api(`/redis/queue/${id}`, { method: 'DELETE' }), 'Removed from queue.')} disabled={busy}>×</button></div>
                </div>;
              })}
              {queue.length === 0 && <p className="empty">Your queue is empty.</p>}
            </div>
            {queue.length > 0 && <button className="text-danger" onClick={() => perform(() => api('/redis/queue', { method: 'DELETE' }), 'Queue cleared.')} disabled={busy}>Clear queue</button>}
          </section>

          <section className="panel">
            <div className="section-heading"><div><p className="eyebrow">COLLECTIONS</p><h2>Playlists</h2></div><span className="count">{playlists.length}</span></div>
            <form className="inline-form" onSubmit={createPlaylist}><input required placeholder="New playlist name" value={playlistName} onChange={(event) => setPlaylistName(event.target.value)} /><button className="primary" disabled={busy}>Create</button></form>
            {playlists.length > 0 && <>
              <div className="playlist-select-row"><select value={selectedPlaylist} onChange={(event) => setSelectedPlaylist(event.target.value)}>{playlists.map((playlist) => <option key={playlist.id} value={playlist.name}>{playlist.name}</option>)}</select><button className="secondary" onClick={() => appendPlaylistToQueue(selectedPlaylist)} disabled={busy || !selectedPlaylist}>Add to queue</button><button className="icon-button danger-icon" title="Delete playlist" onClick={() => perform(() => api(`/playlist/${encodeURIComponent(selectedPlaylist)}`, { method: 'DELETE' }), 'Playlist deleted.')} disabled={busy}>×</button></div>
              <form className="inline-form add-to-playlist" onSubmit={addSelectedSongToPlaylist}><select required value={playlistSongId} onChange={(event) => setPlaylistSongId(event.target.value)}><option value="">Choose a song</option>{songs.map((song) => <option key={song.id} value={song.id}>{song.name}</option>)}</select><button className="secondary" disabled={busy || !selectedPlaylist}>Add song</button></form>
              <div className="playlist-songs">
                {(playlists.find((playlist) => playlist.name === selectedPlaylist)?.songs || []).map((song, index) => <div className="playlist-song" key={`${song.id}-${index}`}><span>{song.name}</span><button className="icon-button" title="Remove song from playlist" onClick={() => perform(() => api(`/playlist/${encodeURIComponent(selectedPlaylist)}/songs?songName=${encodeURIComponent(song.name)}`, { method: 'DELETE' }), 'Removed from playlist.')} disabled={busy}>×</button></div>)}
                {(playlists.find((playlist) => playlist.name === selectedPlaylist)?.songs || []).length === 0 && <p className="empty">No songs in this playlist.</p>}
              </div>
            </>}
          </section>
        </div>
      </div>
      <footer className="footer"><span>{currentSong ? `Selected: ${currentSong.name}` : 'Music library and playback state are synced with your account.'}</span><button className="link-button" onClick={() => refresh()} disabled={busy}>Refresh</button></footer>

      <section className="panel youtube-panel">
        <div className="section-heading">
          <div><p className="eyebrow">YOUTUBE MUSIC</p><h2>{youtubeConnected ? 'Connected' : 'Connect YouTube'}</h2></div>
          <button className="secondary" onClick={connectYouTube} disabled={busy}>{youtubeConnected ? 'Reconnect' : 'Sign in with Google'}</button>
        </div>
        <form className="inline-form" onSubmit={searchYouTube}>
          <input required placeholder="Search YouTube" value={youtubeQuery} onChange={(event) => setYoutubeQuery(event.target.value)} />
          <button className="primary" disabled={!youtubeConnected || busy}>Search</button>
        </form>
        <div className="youtube-results">
          {youtubeResults.map((result) => (
            <div className="youtube-result" key={result.videoId}>
              {result.thumbnailUrl && <img src={result.thumbnailUrl} alt="" />}
              <div><strong>{result.title}</strong><span>{result.channelTitle}</span></div>
              <button className="secondary compact" onClick={() => addYouTubeResult(result)} disabled={busy}>Add</button>
            </div>
          ))}
        </div>
      </section>
    </main>
  );
}

export default App;

