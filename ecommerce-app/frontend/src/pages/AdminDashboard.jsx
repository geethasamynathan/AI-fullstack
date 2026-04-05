import { useEffect, useState } from 'react';
import {
  adminListProducts,
  adminListCategories,
  adminListUsers,
  adminListOrders,
  adminUpdateOrderStatus,
  adminUpdateUserStatus,
  adminDeleteProduct,
  adminDeleteCategory,
} from '../services/adminService.js';

function money(n) {
  return new Intl.NumberFormat(undefined, { style: 'currency', currency: 'USD' }).format(n);
}

export default function AdminDashboard() {
  const [tab, setTab] = useState('products');
  const [products, setProducts] = useState({ content: [] });
  const [categories, setCategories] = useState([]);
  const [users, setUsers] = useState({ content: [] });
  const [orders, setOrders] = useState({ content: [] });
  const [error, setError] = useState('');

  async function refresh() {
    setError('');
    try {
      if (tab === 'products') {
        const p = await adminListProducts({ page: 0, size: 50 });
        setProducts(p);
      } else if (tab === 'categories') {
        setCategories(await adminListCategories());
      } else if (tab === 'users') {
        setUsers(await adminListUsers({ page: 0, size: 50 }));
      } else if (tab === 'orders') {
        setOrders(await adminListOrders({ page: 0, size: 50 }));
      }
    } catch (e) {
      setError(e.response?.data?.message || e.message);
    }
  }

  useEffect(() => {
    refresh();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tab]);

  return (
    <div>
      <h2 style={{ marginTop: 0 }}>Admin dashboard</h2>
      <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '1rem' }}>
        {['products', 'categories', 'users', 'orders'].map((t) => (
          <button
            key={t}
            type="button"
            className="btn"
            style={{
              background: tab === t ? 'var(--accent)' : 'var(--surface2)',
              color: 'white',
              border: 'none',
            }}
            onClick={() => setTab(t)}
          >
            {t}
          </button>
        ))}
        <button type="button" className="btn btn-ghost" onClick={refresh}>
          Refresh
        </button>
      </div>
      {error && <div className="error-banner">{error}</div>}

      {tab === 'products' && (
        <div className="card" style={{ overflowX: 'auto' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr className="muted" style={{ textAlign: 'left', fontSize: '0.85rem' }}>
                <th style={{ padding: '0.5rem' }}>ID</th>
                <th>Name</th>
                <th>Price</th>
                <th>Status</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {products.content?.map((p) => (
                <tr key={p.id} style={{ borderTop: '1px solid rgba(255,255,255,0.06)' }}>
                  <td style={{ padding: '0.5rem' }}>{p.id}</td>
                  <td>{p.name}</td>
                  <td>{money(p.price)}</td>
                  <td>{p.status}</td>
                  <td>
                    <button type="button" className="btn btn-danger" onClick={() => adminDeleteProduct(p.id).then(refresh)}>
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          <p className="muted" style={{ marginTop: '0.75rem', fontSize: '0.9rem' }}>
            Create/update flows can be added as separate forms; this view shows inventory management hooks.
          </p>
        </div>
      )}

      {tab === 'categories' && (
        <div className="card" style={{ overflowX: 'auto' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr className="muted" style={{ textAlign: 'left', fontSize: '0.85rem' }}>
                <th style={{ padding: '0.5rem' }}>ID</th>
                <th>Name</th>
                <th>Slug</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {categories.map((c) => (
                <tr key={c.id} style={{ borderTop: '1px solid rgba(255,255,255,0.06)' }}>
                  <td style={{ padding: '0.5rem' }}>{c.id}</td>
                  <td>{c.name}</td>
                  <td>{c.slug}</td>
                  <td>
                    <button
                      type="button"
                      className="btn btn-danger"
                      onClick={() => adminDeleteCategory(c.id).then(refresh)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'users' && (
        <div className="card" style={{ overflowX: 'auto' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr className="muted" style={{ textAlign: 'left', fontSize: '0.85rem' }}>
                <th style={{ padding: '0.5rem' }}>ID</th>
                <th>Email</th>
                <th>Role</th>
                <th>Status</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {users.content?.map((u) => (
                <tr key={u.id} style={{ borderTop: '1px solid rgba(255,255,255,0.06)' }}>
                  <td style={{ padding: '0.5rem' }}>{u.id}</td>
                  <td>{u.email}</td>
                  <td>{u.role}</td>
                  <td>{u.status}</td>
                  <td>
                    <button
                      type="button"
                      className="btn btn-ghost"
                      onClick={async () => {
                        const next = u.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE';
                        await adminUpdateUserStatus(u.id, { status: next });
                        refresh();
                      }}
                    >
                      Toggle
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'orders' && (
        <div className="card" style={{ overflowX: 'auto' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr className="muted" style={{ textAlign: 'left', fontSize: '0.85rem' }}>
                <th style={{ padding: '0.5rem' }}>Order</th>
                <th>Status</th>
                <th>Total</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {orders.content?.map((o) => (
                <tr key={o.id} style={{ borderTop: '1px solid rgba(255,255,255,0.06)' }}>
                  <td style={{ padding: '0.5rem' }}>{o.orderNumber}</td>
                  <td>{o.status}</td>
                  <td>{money(o.totalAmount)}</td>
                  <td>
                    <button
                      type="button"
                      className="btn btn-ghost"
                      onClick={async () => {
                        await adminUpdateOrderStatus(o.id, { status: 'SHIPPED' });
                        refresh();
                      }}
                    >
                      Mark shipped
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
