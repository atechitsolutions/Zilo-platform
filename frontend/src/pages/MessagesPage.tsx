import React from 'react';
import { useEffect, useState } from 'react';
import { api } from '../api';

export default function MessagesPage() {
  type Conversation = { id: number; listingId: number; buyerEmail: string; sellerEmail: string };
  type Message = { id: number; senderEmail: string; body: string; sentAt: string };
  const [threads, setThreads] = React.useState<Conversation[]>([]);
  const [active, setActive] = React.useState<Conversation | null>(null);
  const [items, setItems] = React.useState<Message[]>([]);
  const [body, setBody] = React.useState('');
  const [error, setError] = React.useState('');
  const myEmail = JSON.parse(localStorage.getItem('bazaar_user') || 'null')?.email;

  const loadThreads = async () => { try { const r = await api.get('/conversations'); setThreads(r.data); if (!active && r.data.length) setActive(r.data[0]); } catch (e) { setError('Sign in to access conversations.'); } };
  const loadMessages = async (id: number) => { try { const r = await api.get(`/conversations/${id}/messages`); setItems(r.data); } catch { setError('Unable to load messages.'); } };
  const send = async (e: React.FormEvent<HTMLFormElement>) => { e.preventDefault(); if (!body.trim() || !active) return; try { await api.post(`/conversations/${active.id}/messages`, { body }); setBody(''); await loadMessages(active.id); } catch (err) { const error = err as { response?: { data?: { message?: string } } }; setError(error.response?.data?.message || 'Message could not be sent.'); } };

  useEffect(() => { loadThreads(); const t = setInterval(loadThreads, 8000); return () => clearInterval(t); }, []);
  useEffect(() => { if (!active) return; loadMessages(active.id); const t = setInterval(() => loadMessages(active.id), 4000); return () => clearInterval(t); }, [active?.id]);

  return (
    <main style={{padding: '24px'}}>
      <h1 style={{fontSize: '2rem', fontWeight: 'bold', marginBottom: '24px'}}>Messages</h1>
      {error && <div style={{marginBottom: '24px', padding: '12px', background: '#fee2e2', color: '#dc2626', borderRadius: '8px'}}>{error}</div>}
      <div className="grid lg:grid-cols-4 gap-6" style={{minHeight: '600px'}}>
        <aside className="lg:col-span-1">
          <div style={{border: '1px solid #e2e8f0', borderRadius: '12px', overflow: 'hidden'}}>
            {threads.length > 0 ? threads.map(t => (
              <button key={t.id} onClick={() => setActive(t)} style={{display: 'flex', alignItems: 'center', gap: '12px', padding: '14px', width: '100%', textAlign: 'left', background: active?.id === t.id ? '#eef2ff' : 'white', border: '0', cursor: 'pointer', fontWeight: '500'}}>
                <b>Listing #{t.listingId}</b><br/><small style={{color: '#586174'}}>{t.buyerEmail} · {t.sellerEmail}</small>
              </button>
            )) : <div style={{padding: '32px', textAlign: 'center', color: '#a0aec0'}}>No conversations yet. Open a listing and contact its seller.</div>}
          </div>
        </aside>
        <section className="lg:col-span-3" style={{display: 'flex', flexDirection: 'column', border: '1px solid #e2e8f0', borderRadius: '12px', overflow: 'hidden'}}>
          {active ? (
            <>
              <div style={{padding: '16px', borderBottom: '1px solid #e2e8f0', background: '#f8fafc'}}>
                <h2 style={{fontSize: '1rem', fontWeight: '600', margin: 0}}>Listing #{active.listingId}</h2>
              </div>
              <div className="chat-messages" style={{flex: 1, overflow: 'auto', padding: '18px', display: 'flex', flexDirection: 'column', gap: '12px'}}>
                {items.map(m => (
                  <div key={m.id} style={{maxWidth: '78%', alignSelf: m.senderEmail === myEmail ? 'flex-end' : 'flex-start', padding: '12px 14px', background: m.senderEmail === myEmail ? '#e2f5e9' : '#f0f3f7', borderRadius: '14px'}}>
                    <p style={{margin: 0, fontSize: '0.875rem'}}>{m.body}</p>
                    <small style={{color: '#a0aec0', fontSize: '0.65rem'}}>{new Date(m.sentAt).toLocaleString()}</small>
                  </div>
                ))}
              </div>
              <form onSubmit={send} style={{padding: '14px', borderTop: '1px solid #e2e8f0', display: 'flex', gap: '10px'}}>
                <input name="message" value={body} onChange={e => setBody(e.target.value)} placeholder="Type a message..." style={{flex: 1, padding: '12px', border: '1px solid #e2e8f0', borderRadius: '12px'}}/>
                <button type="submit" style={{background: '#6558e8', color: 'white', border: '0', borderRadius: '12px', padding: '12px 20px', fontWeight: '600', cursor: 'pointer'}}>Send</button>
              </form>
            </>
          ) : <div style={{flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#a0aec0'}}>Select a conversation to start chatting.</div>}
        </section>
      </div>
    </main>
  );
}