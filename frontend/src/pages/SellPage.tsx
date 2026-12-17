import React from 'react';
import { useEffect, useState } from 'react';
import { api } from '../api';

export default function SellPage() {
  type Category = { id: number; name: string };
  const [cats, setCats] = React.useState<Category[]>([]);
  const [message, setMessage] = React.useState('');
  const [loading, setLoading] = React.useState(false);
  useEffect(() => { api.get('/categories').then(r => setCats(r.data)); }, []);

  const submit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setLoading(true);
    const f = new FormData(e.currentTarget);
    const payload = { title: f.get('title'), description: f.get('description'), price: Number(f.get('price')), city: f.get('city'), state: f.get('state'), imageUrl: f.get('imageUrl'), conditionLabel: f.get('conditionLabel'), categoryId: Number(f.get('categoryId')), negotiable: f.get('negotiable') === 'on' };
    try {
      const r = await api.post('/listings', payload);
      setMessage('Listing submitted for review! Reference #' + r.data.id);
      e.currentTarget.reset();
    } catch (err) { const error = err as { response?: { data?: { message?: string } } }; setMessage(error.response?.data?.message || 'Sign in and complete all fields'); }
    finally { setLoading(false); };
  };

  return (
    <main style={{padding: '24px'}}>
      <h1 style={{fontSize: '2rem', fontWeight: 'bold', marginBottom: '16px'}}>Post Your Listing</h1>
      <p style={{color: '#64748b', marginBottom: '32px'}}>Add accurate details to help nearby buyers find your item.</p>
      {message && <div style={{marginBottom: '24px', padding: '12px', background: '#e6f7ff', borderRadius: '8px', color: '#0c5460'}}>{message}</div>}
      <form style={{background: 'white', padding: '32px', borderRadius: '16px', border: '1px solid #e2e8f0'}} onSubmit={submit}>
        <div style={{marginBottom: '16px'}}>
          <label style={{display: 'block', fontSize: '0.875rem', fontWeight: '500', marginBottom: '6px'}}>Listing title</label>
          <input name="title" required minLength={5} placeholder="e.g. iPhone 13, excellent condition" style={{width: '100%', padding: '10px', border: '1px solid #e2e8f0', borderRadius: '8px'}}/>
        </div>
        <div style={{display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px', marginBottom: '16px'}}>
          <div>
            <label style={{display: 'block', fontSize: '0.875rem', fontWeight: '500', marginBottom: '6px'}}>Category</label>
            <select name="categoryId" required style={{width: '100%', padding: '10px', border: '1px solid #e2e8f0', borderRadius: '8px'}}>
              <option value="">Choose category</option>{cats.map(c => React.createElement('option', {key: c.id, value: c.id}, c.name))}
            </select>
          </div>
          <div>
            <label style={{display: 'block', fontSize: '0.875rem', fontWeight: '500', marginBottom: '6px'}}>Price (₹)</label>
            <input name="price" type="number" min="1" required placeholder="25000" style={{width: '100%', padding: '10px', border: '1px solid #e2e8f0', borderRadius: '8px'}}/>
          </div>
        </div>
        <div style={{marginBottom: '16px'}}>
          <label style={{display: 'block', fontSize: '0.875rem', fontWeight: '500', marginBottom: '6px'}}>Description</label>
          <textarea name="description" required minLength={20} rows={5} placeholder="Describe condition, features..." style={{width: '100%', padding: '10px', border: '1px solid #e2e8f0', borderRadius: '8px'}}/>
        </div>
        <div style={{display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '16px', marginBottom: '24px'}}>
          <div>
            <label style={{display: 'block', fontSize: '0.875rem', fontWeight: '500', marginBottom: '6px'}}>City</label>
            <input name="city" required defaultValue="Ghaziabad" style={{width: '100%', padding: '10px', border: '1px solid #e2e8f0', borderRadius: '8px'}}/>
          </div>
          <div>
            <label style={{display: 'block', fontSize: '0.875rem', fontWeight: '500', marginBottom: '6px'}}>State</label>
            <input name="state" required defaultValue="Uttar Pradesh" style={{width: '100%', padding: '10px', border: '1px solid #e2e8f0', borderRadius: '8px'}}/>
          </div>
          <div>
            <label style={{display: 'block', fontSize: '0.875rem', fontWeight: '500', marginBottom: '6px'}}>Condition</label>
            <select name="conditionLabel" style={{width: '100%', padding: '10px', border: '1px solid #e2e8f0', borderRadius: '8px'}}>
              <option>Used - Like new</option>
              <option>Used - Good</option>
              <option>Used - Fair</option>
              <option>New</option>
            </select>
          </div>
        </div>
        <div style={{display: 'flex', gap: '16px', marginBottom: '24px'}}>
          <div style={{display: 'flex', alignItems: 'center', gap: '6px'}}>
            <input type="checkbox" name="negotiable" defaultChecked />
            <label style={{margin: 0, fontSize: '0.875rem'}}>Price negotiable</label>
          </div>
        </div>
        <button type="submit" disabled={loading} style={{width: '100%', padding: '14px', background: '#6558e8', color: 'white', border: '0', borderRadius: '8px', fontWeight: '700', cursor: 'pointer', opacity: loading ? 0.7 : 1}}>
          {loading ? 'Submitting...' : 'Submit Listing'}
        </button>
      </form>
    </main>
  );
}