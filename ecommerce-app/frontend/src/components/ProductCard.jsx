import { Link } from 'react-router-dom';

function money(n) {
  if (n == null) return '—';
  return new Intl.NumberFormat(undefined, { style: 'currency', currency: 'USD' }).format(n);
}

export default function ProductCard({ product }) {
  return (
    <div className="card" style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
      <Link to={`/products/${product.id}`}>
        <img
          src={product.imageUrl || 'https://placehold.co/400x300?text=Product'}
          alt=""
          style={{ width: '100%', borderRadius: 10, aspectRatio: '4/3', objectFit: 'cover' }}
        />
      </Link>
      <div style={{ fontWeight: 600 }}>{product.name}</div>
      <div className="muted" style={{ fontSize: '0.85rem' }}>
        {product.categoryName}
      </div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <strong>{money(product.price)}</strong>
        <Link className="btn btn-primary" to={`/products/${product.id}`} style={{ fontSize: '0.85rem' }}>
          View
        </Link>
      </div>
    </div>
  );
}
