import { useState, useEffect } from 'react';
import axios from 'axios';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import './App.css';

const API_BASE = 'http://127.0.0.1:8080';

function App() {
  const [topArtists, setTopArtists] = useState([]);
  const [topTracks, setTopTracks] = useState([]);
  const [totalMinutes, setTotalMinutes] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    async function fetchData() {
      try {
        const [artistsRes, tracksRes, timeRes] = await Promise.all([
          axios.get(`${API_BASE}/analytics/top-artists`),
          axios.get(`${API_BASE}/analytics/top-tracks`),
          axios.get(`${API_BASE}/analytics/total-listening-time`),
        ]);

        setTopArtists(artistsRes.data.slice(0, 10));
        setTopTracks(tracksRes.data.slice(0, 10));
        setTotalMinutes(timeRes.data.totalMinutes);
      } catch (err) {
        setError('Could not load data. Is the backend running and are you logged in?');
        console.error(err);
      } finally {
        setLoading(false);
      }
    }

    fetchData();
  }, []);

  if (loading) return <div className="status">Loading your listening data...</div>;
  if (error) return <div className="status error">{error}</div>;

  return (
    <div className="app">
      <h1>Listening Analytics Dashboard</h1>

      <div className="stat-card">
        <span className="stat-number">{totalMinutes.toLocaleString()}</span>
        <span className="stat-label">total minutes listened</span>
      </div>

      <section>
        <h2>Top Artists</h2>
        <ResponsiveContainer width="100%" height={300}>
          <BarChart data={topArtists} layout="vertical" margin={{ left: 40 }}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis type="number" />
            <YAxis type="category" dataKey="artist" width={120} />
            <Tooltip />
            <Bar dataKey="playCount" fill="#1DB954" />
          </BarChart>
        </ResponsiveContainer>
      </section>

      <section>
        <h2>Top Tracks</h2>
        <table>
          <thead>
            <tr>
              <th>Track</th>
              <th>Artist</th>
              <th>Plays</th>
            </tr>
          </thead>
          <tbody>
            {topTracks.map((t, i) => (
              <tr key={i}>
                <td>{t.track}</td>
                <td>{t.artist}</td>
                <td>{t.playCount}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </div>
  );
}

export default App;