import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getCart, updateCartItem, removeCartItem } from '../services/cartService.js';

function money(n) {
  return new Intl.NumberFormat(undefined, { style: 'currency', currency: 'USD' }).format(n);
}

export default function CartPage() {
  const [cart, setCart] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  async function reload() {
    setLoading(true);
    try {
      const c = await getCart();
      setCart(c);
    } catch (e) {
      setError(e.response?.data?.message || e.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    reload();
  }, []);

  async function updateLine(id, q) {
    setError('');
    try {
      const c = await updateCartItem(id, { quantity: q });
      setCart(c);
    } catch (e) {
      setError(e.response?.data?.message || e.message);
    }
  }

  async function removeLine(id) {
    setError('');
    try {
      const c = await removeCartItem(id);
      setCart(c);
    } catch (e) {
      setError(e.response?.data?.message || e.message);
    }
  }

  if (loading) return <p className="muted">Loading cart…</p>;

  return (
    <div>
      <h2 style={{ marginTop: 0 }}>Your cart</h2>
      {error && <div className="error-banner">{error}</div>}
      {!cart?.items?.length ? (
        <p className="muted">
          Cart is empty. <Link to="/products">Browse products</Link>
        </p>
      ) : (
        <>
          <div className="card" style={{ overflowX: 'auto' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse', minWidth: 520 }}>
              <thead>
                <tr className="muted" style={{ textAlign: 'left', fontSize: '0.85rem' }}>
                  <th style={{ padding: '0.5rem' }}>Product</th>
                  <th style={{ padding: '0.5rem' }}>Price</th>
                  <th style={{ padding: '0.5rem' }}>Qty</th>
                  <th style={{ padding: '0.5rem' }}>Line</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {cart.items.map((line) => (
                  <tr key={line.id} style={{ borderTop: '1px solid rgba(255,255,255,0.06)' }}>
                    <td style={{ padding: '0.75rem 0.5rem' }}>{line.productName}</td>
                    <td>{money(line.unitPrice)}</td>
                    <td>
                      <input
                        type="number"
                        min={1}
                        value={line.quantity}
                        onChange={(e) => updateLine(line.id, Number(e.target.value))}
                        style={{ width: 72 }}
                      />
                    </td>
                    <td>{money(line.lineTotal)}</td>
                    <td>
                      <button type="button" className="btn btn-danger" onClick={() => removeLine(line.id)}>
                        Remove
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '1rem' }}>
            <strong>Subtotal: {money(cart.subtotal)}</strong>
            <Link className="btn btn-primary" to="/checkout">
              Checkout
            </Link>
          </div>
        </>
      )}
    </div>
  );
}
