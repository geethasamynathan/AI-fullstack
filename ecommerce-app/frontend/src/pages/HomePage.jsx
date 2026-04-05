import { Link } from 'react-router-dom';

export default function HomePage() {
  return (
    <div>
      <div className="card" style={{ marginBottom: '2rem', padding: '2rem' }}>
        <h1 style={{ marginTop: 0 }}>E‑Commerce demo</h1>
        <p className="muted" style={{ maxWidth: '52ch', lineHeight: 1.6 }}>
          Browse products, manage a cart, check out, and review orders. Admins can manage catalog and
          orders. All operations persist in MySQL via Spring Boot REST APIs.
        </p>
        <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', marginTop: '1.25rem' }}>
          <Link className="btn btn-primary" to="/products">
            Browse products
          </Link>
          <Link className="btn btn-ghost" to="/register">
            Create account
          </Link>
        </div>
      </div>
    </div>
  );
}
