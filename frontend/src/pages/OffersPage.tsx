import { FormEvent, useEffect, useState } from 'react';
import { api } from '../api';

type Offer = { id:number; listingId:number; buyerId:number; sellerId:number; amount:number; counterAmount?:number; status:string; createdAt:string };
export default function OffersPage(){
 const [offers,setOffers]=useState<Offer[]>([]),[error,setError]=useState(''),[amounts,setAmounts]=useState<Record<number,string>>({});
 async function refresh(){try{const r=await api.get('/offers');setOffers(r.data);setError('')}catch(e:any){setError(e.response?.data?.message||'Sign in to view your offers.')}}
 useEffect(()=>{void refresh()},[]);
 async function action(id:number,kind:string){try{await api.post(`/offers/${id}/${kind}`,kind==='counter'?{amount:Number(amounts[id])}:{});await refresh()}catch(e:any){setError(e.response?.data?.message||'Offer action could not be completed.')}}
 const user=JSON.parse(localStorage.getItem('bazaar_user')||'{}');
 return <main className="page"><span className="eyebrow">NEGOTIATION</span><h1>Offers</h1><p className="muted">Review and respond to offers on your listings.</p>{error&&<div className="error">{error}</div>}{offers.length?<div className="workspace-records">{offers.map(o=><article className="account-card" key={o.id}><div><span className="badge">{o.status}</span><h3>Listing #{o.listingId}</h3><p>Offer ₹{Number(o.amount).toLocaleString('en-IN')}{o.counterAmount?` · Counter ₹${Number(o.counterAmount).toLocaleString('en-IN')}`:''}</p><small>{new Date(o.createdAt).toLocaleString()}</small></div><div className="actions">{['PENDING','COUNTERED'].includes(o.status)&&<button className="primary" onClick={()=>void action(o.id,'accept')}>Accept</button>}{o.status==='PENDING'&&user.id===o.sellerId&&<><form onSubmit={(e:FormEvent)=>{e.preventDefault();void action(o.id,'counter')}}><input aria-label="Counter offer amount" type="number" min="1" required value={amounts[o.id]||''} onChange={e=>setAmounts(v=>({...v,[o.id]:e.target.value}))} placeholder="Counter ₹"/><button className="secondary">Counter</button></form><button className="secondary" onClick={()=>void action(o.id,'reject')}>Decline</button></>}</div></article>)}</div>:!error&&<div className="empty"><h3>No offers yet</h3><p>Offers you send or receive will appear here.</p></div>}</main>
}
