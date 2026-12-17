import React from 'react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';

export default function AccountPage() {
  type AccountUser = { name?: string; email?: string; role?: string };
  type AccountListing = { id: number; title: string; price: number; status: string; imageUrl?: string };
  const [user, setUser] = React.useState<AccountUser | null>(null);
  const [listings, setListings] = React.useState<AccountListing[]>([]);
  useEffect(() => {
    const u = JSON.parse(localStorage.getItem('bazaar_user') || 'null');
    setUser(u);
    api.get('/me/listings').then(r => setListings(r.data)).catch(() => setListings([]));
  }, []);
  const logout = () => { localStorage.clear(); window.location.href = '/'; };

  return (
    <main style={{padding: '24px'}}>
      <h1 style={{fontSize: '2rem', fontWeight: 'bold', marginBottom: '24px'}}>My Account</h1>
      <div style={{background: 'white', padding: '24px', borderRadius: '16px', border: '1px solid #e2e8f0', marginBottom: '32px'}}>
        <div style={{display: 'flex', gap: '16px', marginBottom: '20px'}}>
          <div style={{width: '48px', height: '48px', borderRadius: '50%', background: '#6558e8', color: 'white', display: 'flex', alignItems: 'center', justifyContent: 'center', fontWeight: 'bold', fontSize: '1.25rem'}}>{user?.name?.charAt(0) || 'U'}</div>
          <div>
            <h3 style={{margin: 0, fontSize: '1.125rem'}}>{user?.name}</h3>
            <p style={{margin: 0, color: '#586174', fontSize: '0.875rem'}}>{user?.email}</p>
            <span style={{fontSize: '0.75rem', padding: '4px 8px', background: '#e6f7ff', color: '#0c5460', borderRadius: '4px'}}>{user?.role}</span>
          </div>
        </div>
        <button onClick={logout} style={{padding: '8px 16px', background: '#fee2e2', color: '#dc2626', border: '0', borderRadius: '6px', fontWeight: '600', cursor: 'pointer'}}>Sign out</button>
      </div>
      <h2 style={{fontSize: '1.25rem', fontWeight: '600', marginBottom: '16px'}}>Your Listings</h2>
      {listings.length > 0 ? (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          {listings.map((listing, i) => (
            <Link key={i} to={'/listing/' + listing.id} style={{textDecoration: 'none'}}>
              <div style={{borderRadius: '12px', overflow: 'hidden', background: '#f8fafc', border: '1px solid #e2e8f0'}}>
                <div style={{width: '100%', height: '120px', background: '#e2e8f0', display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#a0aec0'}}>{listing.imageUrl ? <img src={listing.imageUrl} style={{width: '100%', height: '100%', objectFit: 'cover'}}/> : <span>Image</span>}</div>
                <div style={{padding: '8px'}}>
                  <p style={{fontSize: '0.75rem', fontWeight: '600', margin: 0, lineHeight: '1.2'}}>{listing.title}</p>
                  <p style={{fontSize: '0.65rem', color: '#6558e8', fontWeight: '600'}}>₹{Number(listing.price).toLocaleString('en-IN')}</p>
                  <span style={{fontSize: '0.65rem', color: '#a0aec0', textTransform: 'uppercase'}}>{listing.status}</span>
                </div>
              </div>
            </Link>
          ))}
        </div>
      ) : <div style={{textAlign: 'center', color: '#a0aec0', padding: '32px'}}>No listings yet. <Link to="/sell" style={{color: '#6558e8', fontWeight: '600'}}>Post your first listing</Link></div>}
    </main>
  );
}