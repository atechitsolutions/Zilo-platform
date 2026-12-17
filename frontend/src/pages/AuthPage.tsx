import React from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api';

export default function AuthPage() {
  const [register, setRegister] = React.useState(false);
  const [error, setError] = React.useState('');
  const [loading, setLoading] = React.useState(false);
  const nav = useNavigate();

  const submit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setLoading(true);
    const f = new FormData(e.currentTarget);
    try {
      const r = await api.post('/auth/' + (register ? 'register' : 'login'), Object.fromEntries(f));
      localStorage.setItem('bazaar_token', r.data.accessToken);
      localStorage.setItem('bazaar_user', JSON.stringify(r.data.user));
      nav('/');
    } catch (err) {
      const error = err as { response?: { data?: { message?: string } } };
      setError(error.response?.data?.message || 'Sign in failed');
    } finally { setLoading(false); };
  };

  return (
    <main style={{minHeight: 'calc(100vh - 200px)', display: 'flex', alignItems: 'center', justifyContent: 'center'}}>
      <div style={{maxWidth: '400px', width: '100%', padding: '24px'}}>
        <div style={{fontFamily: 'Manrope, sans-serif', fontWeight: '800', fontSize: '1.5rem', color: '#111827', marginBottom: '8px'}}>
          <span style={{width: '28px', height: '28px', borderRadius: '8px', background: '#6558e8', display: 'grid', placeItems: 'center', color: '#fff'}}>b</span>bazaar
        </div>
        <form style={{background: 'white', padding: '32px', borderRadius: '16px', border: '1px solid #e2e8f0'}} onSubmit={submit}>
          <h2 style={{fontSize: '1.5rem', fontWeight: '700', marginBottom: '24px'}}>{register ? 'Create your account' : 'Welcome back'}</h2>
          {register && <div style={{marginBottom: '16px'}}><label style={{display: 'block', fontSize: '0.875rem', fontWeight: '500', marginBottom: '6px'}}>Full name</label><input name="name" required placeholder="Full name" style={{width: '100%', padding: '10px', border: '1px solid #e2e8f0', borderRadius: '8px'}}/></div>}
          <div style={{marginBottom: '16px'}}><label style={{display: 'block', fontSize: '0.875rem', fontWeight: '500', marginBottom: '6px'}}>Email</label><input type="email" name="email" required placeholder="you@example.com" style={{width: '100%', padding: '10px', border: '1px solid #e2e8f0', borderRadius: '8px'}}/></div>
          <div style={{marginBottom: '24px'}}><label style={{display: 'block', fontSize: '0.875rem', fontWeight: '500', marginBottom: '6px'}}>Password</label><input type="password" name="password" required minLength={8} placeholder="At least 8 characters" style={{width: '100%', padding: '10px', border: '1px solid #e2e8f0', borderRadius: '8px'}}/></div>
          {error && <div style={{marginBottom: '16px', color: '#dc2626', fontSize: '0.875rem'}}>{error}</div>}
          <button type="submit" disabled={loading} style={{width: '100%', padding: '12px', background: '#6558e8', color: 'white', border: '0', borderRadius: '8px', fontWeight: '700', cursor: 'pointer', opacity: loading ? 0.7 : 1}}>
            {loading ? 'Loading...' : (register ? 'Create account' : 'Sign in')}
          </button>
          <p style={{marginTop: '16px', fontSize: '0.875rem', color: '#586174', textAlign: 'center'}}>
            {register ? 'Already have an account?' : "Don't have an account?"}{' '}<button type="button" onClick={() => setRegister(!register)} style={{background: 'none', border: '0', color: '#6558e8', cursor: 'pointer', fontWeight: '600'}}>
              {register ? 'Sign in' : 'Create account'}
            </button>
          </p>
        </form>
      </div>
    </main>
  );
}