import { useEffect, useState } from 'react';
import { fetchProducts } from '../services/productService.js';
import { fetchCategories } from '../services/categoryService.js';
import ProductCard from '../components/ProductCard.jsx';

export default function ProductsPage() {
  const [q, setQ] = useState('');
  const [categoryId, setCategoryId] = useState('');
  const [minPrice, setMinPrice] = useState('');
  const [maxPrice, setMaxPrice] = useState('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [categories, setCategories] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchCategories().then(setCategories).catch(() => {});
  }, []);

  useEffect(() => {
    setLoading(true);
    const params = { page, size: 12, sort: 'name,asc' };
    if (q) params.q = q;
    if (categoryId) params.categoryId = categoryId;
    if (minPrice !== '') params.minPrice = minPrice;
    if (maxPrice !== '') params.maxPrice = maxPrice;
    fetchProducts(params)
      .then(setData)
      .catch((e) => setError(e.response?.data?.message || e.message))
      .finally(() => setLoading(false));
  }, [q, categoryId, minPrice, maxPrice, page]);

  return (
    <div>
      <h2 style={{ marginTop: 0 }}>Products</h2>
      <div className="card" style={{ marginBottom: '1.25rem' }}>
        <div
          style={{
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(160px, 1fr))',
            gap: '0.75rem',
            alignItems: 'end',
          }}
        >
          <div className="field" style={{ marginBottom: 0 }}>
            <label>Search</label>
            <input value={q} onChange={(e) => { setPage(0); setQ(e.target.value); }} placeholder="Name contains…" />
          </div>
          <div className="field" style={{ marginBottom: 0 }}>
            <label>Category</label>
            <select
              value={categoryId}
              onChange={(e) => {
                setPage(0);
                setCategoryId(e.target.value);
              }}
            >
              <option value="">All</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          </div>
          <div className="field" style={{ marginBottom: 0 }}>
            <label>Min price</label>
            <input
              type="number"
              step="0.01"
              value={minPrice}
              onChange={(e) => {
                setPage(0);
                setMinPrice(e.target.value);
              }}
            />
          </div>
          <div className="field" style={{ marginBottom: 0 }}>
            <label>Max price</label>
            <input
              type="number"
              step="0.01"
              value={maxPrice}
              onChange={(e) => {
                setPage(0);
                setMaxPrice(e.target.value);
              }}
            />
          </div>
        </div>
      </div>
      {error && <div className="error-banner">{error}</div>}
      {loading ? (
        <p className="muted">Loading…</p>
      ) : (
        <>
          <div
            style={{
              display: 'grid',
              gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))',
              gap: '1rem',
            }}
          >
            {data.content?.map((p) => (
              <ProductCard key={p.id} product={p} />
            ))}
          </div>
          <div style={{ display: 'flex', gap: '0.75rem', marginTop: '1.25rem', alignItems: 'center' }}>
            <button type="button" className="btn btn-ghost" disabled={page <= 0} onClick={() => setPage((p) => p - 1)}>
              Previous
            </button>
            <span className="muted">
              Page {page + 1} / {data.totalPages || 1}
            </span>
            <button
              type="button"
              className="btn btn-ghost"
              disabled={page >= (data.totalPages || 1) - 1}
              onClick={() => setPage((p) => p + 1)}
            >
              Next
            </button>
          </div>
        </>
      )}
    </div>
  );
}
