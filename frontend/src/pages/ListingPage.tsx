import React from 'react';
import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { Link } from 'react-router-dom';
import { api } from '../api';

export default function ListingPage() {
  type ListingDetail = { id: number; title: string; description: string; price: number; city: string; state?: string; imageUrl?: string; conditionLabel?: string; views: number };
  const [listing, setListing] = React.useState<ListingDetail | null>(null);
  const { id } = useParams();
  useEffect(() => { api.get('/listings/' + id).then(r => setListing(r.data)).catch(() => setListing(null)); }, [id]);
  if (!listing) return <div style={{padding: '24px'}}>Loading...</div>;
  return (
    <main style={{padding: '24px'}}>
      <div className="grid lg:grid-cols-2 gap-8">
        <div style={{borderRadius: '16px', overflow: 'hidden', background: '#e2e8f0', height: '400px', display: 'flex', alignItems: 'center', justifyContent: 'center'}}>
          {listing.imageUrl ? <img src={listing.imageUrl} style={{width: '100%', height: '100%', objectFit: 'cover'}}/> : <span style={{color: '#a0aec0', fontSize: '24px'}}>No image</span>}
        </div>
        <div>
          <span style={{fontSize: '0.875rem', fontWeight: '600', color: '#6558e8', marginBottom: '8px', display: 'block'}}>{listing.conditionLabel || 'LOCAL LISTING'}</span>
          <h1 style={{fontSize: '2rem', fontWeight: '900', marginBottom: '16px'}}>{listing.title}</h1>
          <p style={{fontSize: '1.5rem', fontWeight: 'bold', color: '#111827', marginBottom: '16px'}}>₹{Number(listing.price).toLocaleString('en-IN')}</p>
          <p style={{color: '#586174', marginBottom: '24px'}}>📍 {listing.city}, {listing.state || ''}</p>
          <div style={{marginBottom: '24px'}}>
            <h3 style={{fontSize: '1rem', fontWeight: '600', marginBottom: '8px'}}>Description</h3>
            <p style={{color: '#4a5568', lineHeight: '1.6'}}>{listing.description}</p>
          </div>
          <div style={{display: 'flex', gap: '12px'}}>
            <button style={{flex: 1, padding: '12px', background: '#6558e8', color: 'white', border: '0', borderRadius: '8px', fontWeight: '700', cursor: 'pointer'}} onClick={() => { api.post('/favorites/' + listing.id).catch(() => alert('Sign in first')); }}>Save</button>
            <button style={{flex: 1, padding: '12px', background: 'white', border: '1px solid #e2e8f0', borderRadius: '8px', fontWeight: '700', cursor: 'pointer'}} onClick={() => { api.post('/conversations', {listingId: listing.id}).then(() => window.location.href = '/messages').catch(() => window.location.href = '/login'); }}>Chat with seller</button>
          </div>
          <p style={{marginTop: '16px', color: '#a0aec0', fontSize: '0.875rem'}}>Listing #{listing.id} · {listing.views} views</p>
        </div>
      </div>
    </main>
  );
}