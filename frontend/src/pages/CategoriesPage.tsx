import React from 'react';
import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { api } from '../api';

export default function CategoriesPage() {
  type Category = { id: number; name: string; icon?: string };
  const [params] = useSearchParams();
  const [categories, setCategories] = useState<Category[]>([]);
  useEffect(() => { api.get('/categories').then(r => setCategories(r.data)); }, []);
  const q = params.get('q') || '';
  return (
    <main style={{padding: '24px'}}>
      <h1 style={{fontSize: '2rem', fontWeight: 'bold', marginBottom: '24px'}}>All Categories</h1>
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        {categories.map((cat, i) => (
          <Link key={i} to={'/?q=' + cat.name.toLowerCase()} style={{display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '8px', padding: '20px', background: 'white', borderRadius: '16px', border: '1px solid #e2e8f0', textDecoration: 'none', color: '#111827'}}>
            <span style={{fontSize: '24px'}}>{cat.icon}</span>
            <span style={{fontWeight: '600'}}>{cat.name}</span>
          </Link>
        ))}
      </div>
    </main>
  );
}