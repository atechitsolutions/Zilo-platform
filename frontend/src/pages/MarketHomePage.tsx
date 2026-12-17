import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { ArrowRight, Bike, Briefcase, Car, ChevronDown, Heart, Home, Monitor, MapPin, Search, ShieldCheck, SlidersHorizontal, Smartphone, Sofa, ShoppingBag, Wrench, X } from 'lucide-react';
import { api, Listing } from '../api';

type HomeData = {featured:Listing[];fresh:Listing[];nearYou:Listing[];trending:Listing[];recommended:Listing[];popularCities:{city:string;count:number}[];trustedSellers:{id:number;name:string;listingCount:number}[]};

const categories=[
 ['Cars',Car,'car'],['Bikes',Bike,'motorcycles'],['Properties',Home,'properties'],['Mobiles',Smartphone,'mobiles'],
 ['Electronics',Monitor,'electronics'],['Furniture',Sofa,'furniture'],['Fashion',ShoppingBag,'fashion'],['Jobs',Briefcase,'jobs'],
 ['Services',Wrench,'services'],['More',SlidersHorizontal,'']
] as const;

function ListingCard({item}:{item:Listing}){
 const [saved,setSaved]=useState(false);
 async function save(e:React.MouseEvent){e.preventDefault();e.stopPropagation();try{await api.post(`/favorites/${item.id}`);setSaved(true)}catch{window.location.href='/login'}}
 return <Link className="market-card" to={`/listing/${item.id}`}>
  <div className="market-card-photo">
   {item.imageUrl?<img src={item.imageUrl} alt={item.title} loading="lazy"/>:<div className="photo-fallback"><CameraIcon/></div>}
   {item.featured&&<span className="card-badge">Featured</span>}
   <button className={saved?'heart saved':'heart'} aria-label={saved?'Saved':'Save listing'} onClick={save}><Heart size={18} fill={saved?'currentColor':'none'}/></button>
  </div>
  <div className="market-card-body"><div className="market-price">₹{Number(item.price).toLocaleString('en-IN')}</div><h3>{item.title}</h3><div className="market-card-meta"><span><MapPin size={12}/>{item.city}</span><span>{new Date(item.createdAt).toLocaleDateString()}</span></div></div>
 </Link>
}
function CameraIcon(){return <svg width="34" height="34" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5"><path d="M4 7h3l2-3h6l2 3h3v12H4z"/><circle cx="12" cy="13" r="3"/></svg>}

export default function MarketHomePage(){
 const [params,setParams]=useSearchParams();const nav=useNavigate();
 const [categoriesApi,setCategoriesApi]=useState<any[]>([]);
 const [home,setHome]=useState<HomeData|null>(null);
 const [items,setItems]=useState<Listing[]>([]);
 const [total,setTotal]=useState(0);
 const [page,setPage]=useState(0);
 const [loading,setLoading]=useState(true);
 const [error,setError]=useState('');
 const [filterOpen,setFilterOpen]=useState(false);
 const [dark,setDark]=useState(localStorage.getItem('bazaar_theme')==='dark');
 const q=params.get('q')||'';const isSearch=useMemo(()=>!!q||Array.from(params.keys()).some(k=>k!=='page'),[params,q]);

 useEffect(()=>{document.documentElement.classList.toggle('dark',dark);localStorage.setItem('bazaar_theme',dark?'dark':'light')},[dark]);
 useEffect(()=>{api.get('/categories').then(r=>setCategoriesApi(r.data)).catch(()=>setCategoriesApi([]))},[]);
 useEffect(()=>{
  let live=true;setLoading(true);setError('');
  if(!isSearch){
   api.get('/recommendations/home').then(r=>live&&setHome(r.data)).catch(()=>live&&setError('Could not load recommendations.')).finally(()=>live&&setLoading(false));
  }else{
   const requestParams=Object.fromEntries(params.entries());
   api.get('/search',{params:{...requestParams,page:0,size:24}}).then(r=>{if(live){setItems(r.data.items||[]);setTotal(r.data.total||0);setPage(0)}}).catch(()=>live&&setError('Search could not be completed.')).finally(()=>live&&setLoading(false));
  }
  return()=>{live=false}
 },[isSearch,params]);

 function updateFilter(key:string,value:string){
  const next=new URLSearchParams(params);if(value)next.set(key,value);else next.delete(key);next.delete('page');setParams(next);
 }
 function clearFilters(){const next=new URLSearchParams();if(q)next.set('q',q);setParams(next)}
 function loadMore(){const nextPage=page+1;setLoading(true);const requestParams=Object.fromEntries(params.entries());api.get('/search',{params:{...requestParams,page:nextPage,size:24}}).then(r=>{setItems(v=>[...v,...(r.data.items||[])]);setTotal(r.data.total||0);setPage(nextPage)}).finally(()=>setLoading(false))}

 const chips=Array.from(params.entries()).filter(([k,v])=>v&&k!=='q');
 const categoryId=params.get('categoryId');
 const currentCategory=categoriesApi.find(c=>String(c.id)===categoryId);

 if(!isSearch){
  return <main className="market-home">
   <section className="category-strip" aria-label="Marketplace categories"><div className="category-strip-inner">{categories.map(([name,Icon,slug])=>{const c=categoriesApi.find(x=>x.slug===slug||x.name.toLowerCase()===name.toLowerCase());return <Link className="category-chip" key={name} to={c?.id?`/?categoryId=${c.id}`:`/?q=${encodeURIComponent(name)}`}><span><Icon size={20}/></span><b>{name}</b></Link>})}</div></section>
   {loading?<><section className="market-section"><div className="skeleton-title"/><div className="market-grid">{[1,2,3,4].map(x=><div className="listing-skeleton" key={x}/>)}</div></section></>:error?<div className="market-error"><b>Marketplace unavailable</b><p>{error}</p><button onClick={()=>location.reload()} className="primary">Try again</button></div>:home&&<>
    {home.featured.length>0&&<ListingSection title="Featured listings" eyebrow="HAND-PICKED" items={home.featured}/>}
    {home.recommended.length>0&&<ListingSection title="Recommended for you" eyebrow="BASED ON YOUR ACTIVITY" items={home.recommended}/>}
    {home.fresh.length>0&&<ListingSection title="Fresh recommendations" eyebrow="JUST LISTED" items={home.fresh}/>}
    {home.nearYou.length>0&&<ListingSection title="Near you" eyebrow={localStorage.getItem('bazaar_city')||'YOUR AREA'} items={home.nearYou}/>}
    {home.trending.length>0&&<ListingSection title="Trending" eyebrow="POPULAR RIGHT NOW" items={home.trending}/>}
    {home.popularCities.length>0&&<section className="market-section"><div className="section-heading"><div><span className="market-eyebrow">EXPLORE INDIA</span><h2>Popular cities</h2></div></div><div className="city-grid">{home.popularCities.map(c=><Link key={c.city} to={`/?city=${encodeURIComponent(c.city)}`}><MapPin size={18}/><b>{c.city}</b><span>{c.count} live listings</span></Link>)}</div></section>}
    {home.trustedSellers.length>0&&<section className="market-section"><div className="section-heading"><div><span className="market-eyebrow">VERIFIED BUSINESSES</span><h2>Trusted business sellers</h2></div></div><div className="seller-grid">{home.trustedSellers.map(s=><Link key={s.id} to={`/seller/${s.id}`}><span className="seller-logo">{s.name.slice(0,1)}</span><div><b>{s.name}</b><small>{s.listingCount} listings</small></div><ShieldCheck size={18}/></Link>)}</div></section>}
   </>}
   <section className="market-section safety-row"><div className="safety-card"><span className="market-eyebrow">STAY SAFE</span><h2>Buy smart. Meet safely.</h2><p>Inspect items in person, verify details, and avoid advance payments to strangers.</p><Link to="/safety" className="text-link">Safety tips <ArrowRight size={16}/></Link></div><div className="sell-card"><span className="market-eyebrow">SELL ON BAZAAR</span><h2>Give it a new life.</h2><p>Post an ad in a few simple steps.</p><Link to="/sell" className="light-btn">Sell your item <ArrowRight size={16}/></Link></div></section>
   <button className="theme-toggle" onClick={()=>setDark(!dark)} aria-label="Toggle dark mode">{dark?'Light':'Dark'} mode</button>
  </main>;
 }

 return <main className="market-search-page">
  <aside className={filterOpen?'filter-sidebar open':'filter-sidebar'}><div className="filter-mobile-head"><b>Filters</b><button onClick={()=>setFilterOpen(false)} aria-label="Close filters"><X/></button></div><div className="filter-head"><b>Filters</b>{chips.length>0&&<button onClick={clearFilters}>Clear all</button>}</div>
   <label>Category<select value={categoryId||''} onChange={e=>updateFilter('categoryId',e.target.value)}><option value="">All categories</option>{categoriesApi.map(c=><option value={c.id} key={c.id}>{c.name}</option>)}</select></label>
   <label>City<input value={params.get('city')||''} onChange={e=>updateFilter('city',e.target.value)} placeholder="City"/></label>
   <label>Price range<div className="range-row"><input type="number" min="0" value={params.get('minPrice')||''} onChange={e=>updateFilter('minPrice',e.target.value)} placeholder="Min"/><input type="number" min="0" value={params.get('maxPrice')||''} onChange={e=>updateFilter('maxPrice',e.target.value)} placeholder="Max"/></div></label>
   <label>Condition<select value={params.get('condition')||''} onChange={e=>updateFilter('condition',e.target.value)}><option value="">Any condition</option><option>New</option><option>Used - Like new</option><option>Used - Good</option><option>Used - Fair</option></select></label>
   <label>Brand<input value={params.get('brand')||''} onChange={e=>updateFilter('brand',e.target.value)} placeholder="Brand or model"/></label>
   <label>Seller<select value={params.get('sellerType')||''} onChange={e=>updateFilter('sellerType',e.target.value)}><option value="">Any seller</option><option value="business">Business</option><option value="individual">Individual</option></select></label>
   <label className="check-filter"><input type="checkbox" checked={params.get('verified')==='true'} onChange={e=>updateFilter('verified',e.target.checked?'true':'')}/> Verified seller</label>
   {currentCategory&&<><label>Subcategory<input value={params.get('subcategoryId')||''} onChange={e=>updateFilter('subcategoryId',e.target.value)} placeholder="Subcategory ID"/></label>{['Cars','Motorcycles'].includes(currentCategory.name)&&<><label>Year<input type="number" value={params.get('year')||''} onChange={e=>updateFilter('year',e.target.value)} /></label><label>Fuel<input value={params.get('fuel')||''} onChange={e=>updateFilter('fuel',e.target.value)} /></label><label>Max km<input type="number" value={params.get('maxKm')||''} onChange={e=>updateFilter('maxKm',e.target.value)} /></label></>}<label>Posted<select value={params.get('days')||''} onChange={e=>updateFilter('days',e.target.value)}><option value="">Any time</option><option value="1">Today</option><option value="7">This week</option><option value="30">This month</option></select></label></>}
   {currentCategory?.name==='Mobiles'&&<><label>RAM (GB)<input type="number" value={params.get('ram')||''} onChange={e=>updateFilter('ram',e.target.value)} /></label><label>Storage (GB)<input type="number" value={params.get('storage')||''} onChange={e=>updateFilter('storage',e.target.value)} /></label></>}
   {currentCategory?.name==='Properties'&&<><label>BHK<input type="number" value={params.get('bhk')||''} onChange={e=>updateFilter('bhk',e.target.value)} /></label><div className="range-row"><input type="number" value={params.get('minArea')||''} onChange={e=>updateFilter('minArea',e.target.value)} placeholder="Min sq ft"/><input type="number" value={params.get('maxArea')||''} onChange={e=>updateFilter('maxArea',e.target.value)} placeholder="Max sq ft"/></div></>}
   <button className="primary mobile-results" onClick={()=>setFilterOpen(false)}>Show results</button>
  </aside>{filterOpen&&<button className="filter-backdrop" aria-label="Close filters" onClick={()=>setFilterOpen(false)} />}
  <section className="search-results"><div className="search-results-head"><div><span className="market-eyebrow">MARKETPLACE SEARCH</span><h1>{q?`Results for “${q}”`: 'All listings'}</h1></div><div className="sort-row"><button className="filter-open" onClick={()=>setFilterOpen(true)}><SlidersHorizontal size={16}/> Filters</button><select value={params.get('sort')||'relevance'} onChange={e=>updateFilter('sort',e.target.value)} aria-label="Sort results"><option value="relevance">Relevance</option><option value="newest">Newest</option><option value="price_asc">Price: low to high</option><option value="price_desc">Price: high to low</option><option value="nearest">Nearest</option><option value="views">Most viewed</option></select></div></div>
   {chips.length>0&&<div className="filter-chips">{chips.map(([k,v])=><button key={k} onClick={()=>updateFilter(k,'')}>{k.replace(/([A-Z])/g,' $1')}: {v}<X size={13}/></button>)}</div>}
   {loading&&items.length===0?<div className="market-grid">{[1,2,3,4].map(x=><div className="listing-skeleton" key={x}/>)}</div>:error?<div className="market-error"><b>Search failed</b><p>{error}</p></div>:items.length>0?<><div className="market-grid">{items.map(x=><ListingCard item={x} key={x.id}/>)}</div>{items.length<total&&<button className="load-more" onClick={loadMore} disabled={loading}>{loading?'Loading…':'Load more'}</button>}</>:<div className="empty-search"><Search size={38}/><h2>No listings found</h2><p>Try a nearby city or remove one or more filters.</p><button className="primary" onClick={clearFilters}>Clear all filters</button></div>}
  </section>
 </main>
}

function ListingSection({title,eyebrow,items}:{title:string;eyebrow:string;items:Listing[]}){
 return <section className="market-section"><div className="section-heading"><div><span className="market-eyebrow">{eyebrow}</span><h2>{title}</h2></div></div><div className="market-grid">{items.map(item=><ListingCard item={item} key={item.id}/>)}</div>{title==='Fresh recommendations'&&items.length>=8&&<button className="load-more" onClick={()=>location.href='/?q=&sort=newest'}>Load more</button>}</section>
}
