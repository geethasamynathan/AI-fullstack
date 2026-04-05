import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { register } from '../services/authService.js';
import { useAuth } from '../context/AuthContext.jsx';

export default function RegisterPage() {
  const { login: saveAuth } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    email: '',
    password: '',
    firstName: '',
    lastName: '',
    phone: '',
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  function set(k, v) {
    setForm((f) => ({ ...f, [k]: v }));
  }

  async function onSubmit(e) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const data = await register(form);
      saveAuth({
        token: data.accessToken,
        email: data.email,
        role: data.role,
        userId: data.userId,
        firstName: data.firstName,
        lastName: data.lastName,
      });
      navigate('/products');
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Registration failed';
      setError(msg);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div style={{ maxWidth: 480, margin: '0 auto' }}>
      <h2>Create account</h2>
      {error && <div className="error-banner">{error}</div>}
      <form className="card" onSubmit={onSubmit}>
        <div className="field">
          <label>Email</label>
          <input value={form.email} onChange={(e) => set('email', e.target.value)} required type="email" />
        </div>
        <div className="field">
          <label>Password (min 6)</label>
          <input
            value={form.password}
            onChange={(e) => set('password', e.target.value)}
            required
            minLength={6}
            type="password"
          />
        </div>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
          <div className="field">
            <label>First name</label>
            <input value={form.firstName} onChange={(e) => set('firstName', e.target.value)} required />
          </div>
          <div className="field">
            <label>Last name</label>
            <input value={form.lastName} onChange={(e) => set('lastName', e.target.value)} required />
          </div>
        </div>
        <div className="field">
          <label>Phone (optional)</label>
          <input value={form.phone} onChange={(e) => set('phone', e.target.value)} />
        </div>
        <button className="btn btn-primary" type="submit" disabled={loading} style={{ width: '100%' }}>
          {loading ? 'Creating…' : 'Register'}
        </button>
        <p className="muted" style={{ marginTop: '1rem', marginBottom: 0 }}>
          Already have an account? <Link to="/login">Login</Link>
        </p>
      </form>
    </div>
  );
}
