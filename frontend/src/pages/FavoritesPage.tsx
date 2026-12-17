import React from 'react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';

export default function FavoritesPage() {
  type FavoriteListing = { id: number; title: string; price: number; imageUrl?: string };
  const [listings, setListings] = React.useState<FavoriteListing[]>([]);
  useEffect(() => { api.get('/favorites').then(r => setListings(r.data)).catch(() => setListings([])); }, []);

  const unfavorite = (listingId: number) => { api.delete('/favorites/' + listingId).then(() => setListings(listings.filter(l => l.id !== listingId))); };

  return (
    <main style={{padding: '24px'}}>
      <h1 style={{fontSize: '2rem', fontWeight: 'bold', marginBottom: '24px'}}>Saved Listings</h1>
      {listings.length > 0 ? (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          {listings.map((listing, i) => (
            <div key={i} style={{borderRadius: '12px', overflow: 'hidden', background: '#f8fafc', border: '1px solid #e2e8f0', position: 'relative'}}>
              {listing.imageUrl ? <img src={listing.imageUrl} style={{width: '100%', height: '200px', objectFit: 'cover'}}/> : <div style={{width: '100%', height: '200px', background: '#e2e8f0', display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#a0aec0'}}>Image</div>}
              <div style={{padding: '12px'}}>
                <p style={{fontSize: '0.75rem', fontWeight: '600', margin: 0, lineHeight: '1.2'}}>{listing.title}</p>
                <p style={{fontSize: '0.65rem', color: '#6558e8', fontWeight: '600'}}>₹{Number(listing.price).toLocaleString('en-IN')}</p>
              </div>
              <button onClick={(e) => { e.stopPropagation(); unfavorite(listing.id); }} style={{position: 'absolute', top: '8px', right: '8px', background: 'white', border: '0', borderRadius: '50%', width: '32px', height: '32px', display: 'flex', alignItems: 'center', justifyContent: 'center', cursor: 'pointer', boxShadow: '0 2px 4px rgba(0,0,0,0.1)'}}>
                <span style={{fontSize: '12px', color: '#dc2626'}}>×</span>
              </button>
            </div>
          ))}
        </div>
      ) : (
        <div style={{textAlign: 'center', color: '#a0aec0', padding: '48px'}}>
          <span style={{fontSize: '48px', display: 'block', marginBottom: '16px', color: '#cbd5e1'}}>❤️</span>
          <h3>Your favourites will appear here</h3>
          <Link to="/" style={{color: '#6558e8', fontWeight: '600'}}>Explore listings</Link>
        </div>
      )}
    </main>
  );
}