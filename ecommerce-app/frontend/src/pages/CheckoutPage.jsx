import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { checkout } from '../services/checkoutService.js';

const empty = {
  shippingName: '',
  shippingLine1: '',
  shippingLine2: '',
  shippingCity: '',
  shippingState: '',
  shippingPostalCode: '',
  shippingCountry: '',
  taxAmount: '0',
  shippingAmount: '0',
  paymentMethod: 'CARD',
  cardLastFour: '',
  cardBrand: 'Visa',
};

export default function CheckoutPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState(empty);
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
      const payload = {
        ...form,
        taxAmount: Number(form.taxAmount),
        shippingAmount: Number(form.shippingAmount),
      };
      const order = await checkout(payload);
      navigate(`/orders`, { state: { notice: `Order placed: ${order.orderNumber}` } });
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Checkout failed';
      setError(msg);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div style={{ maxWidth: 560, margin: '0 auto' }}>
      <h2 style={{ marginTop: 0 }}>Checkout</h2>
      <p className="muted">Shipping and payment details are stored in MySQL (masked card data only).</p>
      {error && <div className="error-banner">{error}</div>}
      <form className="card" onSubmit={onSubmit}>
        <h3 style={{ marginTop: 0 }}>Shipping</h3>
        <div className="field">
          <label>Full name</label>
          <input value={form.shippingName} onChange={(e) => set('shippingName', e.target.value)} required />
        </div>
        <div className="field">
          <label>Address line 1</label>
          <input value={form.shippingLine1} onChange={(e) => set('shippingLine1', e.target.value)} required />
        </div>
        <div className="field">
          <label>Address line 2</label>
          <input value={form.shippingLine2} onChange={(e) => set('shippingLine2', e.target.value)} />
        </div>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
          <div className="field">
            <label>City</label>
            <input value={form.shippingCity} onChange={(e) => set('shippingCity', e.target.value)} required />
          </div>
          <div className="field">
            <label>State</label>
            <input value={form.shippingState} onChange={(e) => set('shippingState', e.target.value)} required />
          </div>
        </div>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
          <div className="field">
            <label>Postal code</label>
            <input value={form.shippingPostalCode} onChange={(e) => set('shippingPostalCode', e.target.value)} required />
          </div>
          <div className="field">
            <label>Country</label>
            <input value={form.shippingCountry} onChange={(e) => set('shippingCountry', e.target.value)} required />
          </div>
        </div>
        <h3>Totals</h3>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
          <div className="field">
            <label>Tax</label>
            <input type="number" step="0.01" value={form.taxAmount} onChange={(e) => set('taxAmount', e.target.value)} required />
          </div>
          <div className="field">
            <label>Shipping</label>
            <input
              type="number"
              step="0.01"
              value={form.shippingAmount}
              onChange={(e) => set('shippingAmount', e.target.value)}
              required
            />
          </div>
        </div>
        <h3>Payment</h3>
        <div className="field">
          <label>Method</label>
          <select value={form.paymentMethod} onChange={(e) => set('paymentMethod', e.target.value)}>
            <option value="CARD">Card</option>
            <option value="PAYPAL">PayPal</option>
            <option value="COD">Cash on delivery</option>
          </select>
        </div>
        {form.paymentMethod === 'CARD' && (
          <>
            <div className="field">
              <label>Card brand</label>
              <input value={form.cardBrand} onChange={(e) => set('cardBrand', e.target.value)} />
            </div>
            <div className="field">
              <label>Last 4 digits</label>
              <input value={form.cardLastFour} onChange={(e) => set('cardLastFour', e.target.value)} maxLength={4} />
            </div>
          </>
        )}
        <button className="btn btn-primary" type="submit" disabled={loading} style={{ width: '100%' }}>
          {loading ? 'Placing order…' : 'Place order'}
        </button>
      </form>
    </div>
  );
}
