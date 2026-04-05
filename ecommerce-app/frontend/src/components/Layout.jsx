import { Link, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export default function Layout() {
  const { user, logout, isAdmin } = useAuth();

  return (
    <div>
      <header
        style={{
          borderBottom: '1px solid rgba(255,255,255,0.08)',
          background: 'rgba(15,20,25,0.75)',
          backdropFilter: 'blur(10px)',
          position: 'sticky',
          top: 0,
          zIndex: 10,
        }}
      >
        <div
          className="container"
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            padding: '1rem 1.25rem',
            gap: '1rem',
            flexWrap: 'wrap',
          }}
        >
          <Link to="/" style={{ color: 'var(--text)', fontWeight: 700, fontSize: '1.15rem' }}>
            ShopDemo
          </Link>
          <nav style={{ display: 'flex', gap: '1rem', alignItems: 'center', flexWrap: 'wrap' }}>
            <Link to="/products">Products</Link>
            {user && (
              <>
                <Link to="/cart">Cart</Link>
                <Link to="/orders">Orders</Link>
                {isAdmin && <Link to="/admin">Admin</Link>}
                <span className="muted" style={{ fontSize: '0.9rem' }}>
                  {user.firstName} ({user.role})
                </span>
                <button type="button" className="btn btn-ghost" onClick={() => logout()}>
                  Log out
                </button>
              </>
            )}
            {!user && (
              <>
                <Link to="/login">Login</Link>
                <Link to="/register">Register</Link>
              </>
            )}
          </nav>
        </div>
      </header>
      <main style={{ padding: '2rem 0 3rem' }}>
        <div className="container">
          <Outlet />
        </div>
      </main>
      <footer style={{ padding: '2rem 0', borderTop: '1px solid rgba(255,255,255,0.06)' }}>
        <div className="container muted" style={{ fontSize: '0.85rem' }}>
          Local demo — React + Spring Boot + MySQL
        </div>
      </footer>
    </div>
  );
}
