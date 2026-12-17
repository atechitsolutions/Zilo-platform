import React from 'react';
import { useEffect, useState } from 'react';

export default function HomePage() {
  type ListingSummary = { imageUrl?: string; title: string; price: number };
  const [listings, setListings] = useState<ListingSummary[]>([]);
  useEffect(() => { fetch('/api/listings?status=PUBLISHED').then(r => r.json()).then(setListings); }, []);
  return (
    <main style={{minHeight: 'calc(100vh - 200px)'}}>
      <section style={{padding: '64px 24px', background: 'linear-gradient(135deg,#f8fafc 0%,#e2e8f0 100%)', marginBottom: '32px'}}>
        <div className="max-w-7xl mx-auto" style={{maxWidth: '1200px'}}>
          <h1 style={{fontSize: '3rem', fontWeight: 'bold', marginBottom: '16px'}}>Good finds, closer than ever.</h1>
          <p style={{color: '#64748b', fontSize: '1.1rem', marginBottom: '24px'}}>Discover great deals from people and businesses in your neighbourhood.</p>
          <form style={{display: 'flex', gap: '8px', background: 'white', padding: '12px 16px', borderRadius: '13px', border: '1px solid #e2e8f0'}} onSubmit={(e) => {
            e.preventDefault();
            const v = (e.currentTarget.elements.namedItem('q') as HTMLInputElement).value;
            window.location.href = '/?q=' + encodeURIComponent(v);
          }}>
            <input name="q" placeholder="What are you looking for today?" style={{border: '0', outline: '0', background: 'transparent', flex: 1}}/><button>Search</button>
          </form>
        </div>
      </section>
      <section style={{padding: '0 24px 32px'}}>
        <h2 style={{fontSize: '1.5rem', fontWeight: 'bold', marginBottom: '16px'}}>Featured Listings</h2>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          {listings.length > 0 ? (
            listings.slice(0, 8).map((listing, i) => (
            <div key={i} style={{borderRadius: '16px', overflow: 'hidden', background: '#f8fafc', border: '1px solid #e2e8f0'}}>
              {listing.imageUrl ? <img src={listing.imageUrl} style={{width: '100%', height: '200px', objectFit: 'cover'}}/> : <div style={{width: '100%', height: '200px', background: '#e2e8f0', display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#a0aec0', fontSize: '0.875rem'}}>Photo</div>}
              <div style={{padding: '12px'}}>
                <h3 style={{fontSize: '0.875rem', fontWeight: '600', margin: '0'}}>{listing.title.length > 40 ? listing.title.substring(0, 40) + '...' : listing.title}</h3>
                <p style={{fontSize: '0.75rem', color: '#6558e8', fontWeight: '600'}}>₹{Number(listing.price).toLocaleString('en-IN')}</p>
              </div>
            </div>
            ))
          ) : (
            <div style={{gridColumn: 'span 4', textAlign: 'center', color: '#a0aec0', padding: '32px 0'}}>No featured listings yet</div>
          )}
        </div>
      </section>
      <section style={{padding: '0 24px 32px'}}>
        <h2 style={{fontSize: '1.5rem', fontWeight: 'bold', marginBottom: '16px'}}>Categories</h2>
        <div className="grid grid-cols-4 gap-4">
          {[['Cars'], ['Mobiles'], ['Properties'], ['Electronics'], ['Furniture'], ['Jobs']].map(([name], i) => (
            <div key={i} style={{padding: '10px 16px', background: 'white', borderRadius: '10px', border: '1px solid #e2e8f0', display: 'flex', alignItems: 'center', gap: '8px', cursor: 'pointer', fontWeight: '500'}}>
              <span>{name}</span>
            </div>
          ))}
        </div>
      </section>
      <footer style={{padding: '48px 24px 24px', background: '#f1f5f9', marginTop: 'auto'}}>
        <div style={{maxWidth: '1200px', margin: '0 auto', padding: '0 24px'}}>
          <span style={{fontSize: '1.5rem', fontWeight: 'bold', color: '#111827'}}>bazaar</span>
          <p style={{color: '#718096', fontSize: '0.875rem', marginTop: '8px'}}>&copy; 2026 Bazaar Marketplace.</p>
        </div>
      </footer>
    </main>
  );
}
