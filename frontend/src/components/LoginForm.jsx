import { useState } from 'react';
import { loginWithCredentials } from '../api/client';

export default function LoginForm({ onLoginSuccess }) {
  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    if (!username.trim() || !password) {
      setError('A felhasználónév és a jelszó megadása kötelező.');
      return;
    }

    setSubmitting(true);
    try {
      const session = await loginWithCredentials(username.trim(), password);
      onLoginSuccess(session);
    } catch (err) {
      setError(err.message || 'Sikertelen bejelentkezés.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="login-page">
      <div className="card login-card">
        <div className="login-header">
          <h1>FloraFinder</h1>
          <p className="muted">
            Növényhatározó és terepi megfigyelés-nyilvántartó rendszer
          </p>
        </div>

        <form className="form-stack" onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="login-username">Felhasználónév</label>
            <input
              id="login-username"
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="admin"
              autoComplete="username"
              required
            />
          </div>

          <div className="field">
            <label htmlFor="login-password">Jelszó</label>
            <input
              id="login-password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
              autoComplete="current-password"
              required
            />
          </div>

          {error && <div className="alert alert-danger">{error}</div>}

          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? 'Bejelentkezés...' : 'Bejelentkezés'}
          </button>
        </form>

        <p className="login-hint">
          Alapértelmezett tesztfiók: <code>admin</code> / <code>admin123</code>
        </p>
      </div>
    </div>
  );
}
