import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { fetchMyOrders } from '../services/orderService.js';

function money(n) {
  return new Intl.NumberFormat(undefined, { style: 'currency', currency: 'USD' }).format(n);
}

export default function OrdersPage() {
  const location = useLocation();
  const [data, setData] = useState({ content: [] });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchMyOrders({ page: 0, size: 20 })
      .then(setData)
      .catch((e) => setError(e.response?.data?.message || e.message))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div>
      <h2 style={{ marginTop: 0 }}>Order history</h2>
      {location.state?.notice && (
        <div className="card" style={{ marginBottom: '1rem', color: '#86efac' }}>
          {location.state.notice}
        </div>
      )}
      {error && <div className="error-banner">{error}</div>}
      {loading ? (
        <p className="muted">Loading…</p>
      ) : (
        <div className="card" style={{ overflowX: 'auto' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr className="muted" style={{ textAlign: 'left', fontSize: '0.85rem' }}>
                <th style={{ padding: '0.5rem' }}>Order</th>
                <th>Status</th>
                <th>Total</th>
                <th>Payment</th>
                <th>When</th>
              </tr>
            </thead>
            <tbody>
              {data.content?.map((o) => (
                <tr key={o.id} style={{ borderTop: '1px solid rgba(255,255,255,0.06)' }}>
                  <td style={{ padding: '0.65rem 0.5rem' }}>
                    <strong>{o.orderNumber}</strong>
                  </td>
                  <td>{o.status}</td>
                  <td>{money(o.totalAmount)}</td>
                  <td>{o.payment?.status || '—'}</td>
                  <td className="muted" style={{ fontSize: '0.85rem' }}>
                    {o.createdAt ? new Date(o.createdAt).toLocaleString() : '—'}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {!data.content?.length && <p className="muted" style={{ padding: '0.5rem' }}>No orders yet.</p>}
        </div>
      )}
      <p style={{ marginTop: '1rem' }}>
        <Link to="/products">Continue shopping</Link>
      </p>
    </div>
  );
}
