import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { fetchProduct } from '../services/productService.js';
import { addToCart } from '../services/cartService.js';
import { useAuth } from '../context/AuthContext.jsx';

function money(n) {
  return new Intl.NumberFormat(undefined, { style: 'currency', currency: 'USD' }).format(n);
}

export default function ProductDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const [p, setP] = useState(null);
  const [qty, setQty] = useState(1);
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    fetchProduct(id)
      .then(setP)
      .catch((e) => setError(e.response?.data?.message || e.message))
      .finally(() => setLoading(false));
  }, [id]);

  async function add() {
    setError('');
    setMsg('');
    try {
      await addToCart({ productId: Number(id), quantity: qty });
      setMsg('Added to cart.');
    } catch (e) {
      setError(e.response?.data?.message || e.message);
    }
  }

  if (loading) return <p className="muted">Loading…</p>;
  if (error && !p) return <div className="error-banner">{error}</div>;
  if (!p) return null;

  return (
    <div className="card" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))', gap: '1.5rem' }}>
      <div>
        <img
          src={p.imageUrl || 'https://placehold.co/600x600?text=Product'}
          alt=""
          style={{ width: '100%', borderRadius: 12 }}
        />
      </div>
      <div>
        <h2 style={{ marginTop: 0 }}>{p.name}</h2>
        <p className="muted">{p.categoryName}</p>
        <p style={{ lineHeight: 1.6 }}>{p.description}</p>
        <p style={{ fontSize: '1.5rem', fontWeight: 700 }}>{money(p.price)}</p>
        <p className="muted">Stock: {p.stockQuantity} · Status: {p.status}</p>
        {user ? (
          <div style={{ marginTop: '1rem', display: 'flex', gap: '0.75rem', alignItems: 'center', flexWrap: 'wrap' }}>
            <input
              type="number"
              min={1}
              value={qty}
              onChange={(e) => setQty(Number(e.target.value))}
              style={{ width: 80 }}
            />
            <button type="button" className="btn btn-primary" onClick={add}>
              Add to cart
            </button>
            <Link className="btn btn-ghost" to="/cart">
              View cart
            </Link>
          </div>
        ) : (
          <p style={{ marginTop: '1rem' }}>
            <Link to="/login">Login</Link> to add items to your cart.
          </p>
        )}
        {msg && <p style={{ color: '#86efac', marginTop: '0.75rem' }}>{msg}</p>}
        {error && <p className="error-banner" style={{ marginTop: '0.75rem' }}>{error}</p>}
      </div>
    </div>
  );
}
