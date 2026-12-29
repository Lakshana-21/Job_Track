import { useEffect, useState } from 'react';

const API = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/applications';
const todayLocal = () => {
  const now = new Date();
  const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000);
  return local.toISOString().slice(0, 10);
};
const createEmptyForm = () => ({ company: '', role: '', location: '', status: 'APPLIED', appliedDate: todayLocal(), notes: '' });
const statuses = ['APPLIED', 'IN_REVIEW', 'INTERVIEW', 'OFFER', 'REJECTED'];

export default function App() {
  const [items, setItems] = useState([]);
  const [dashboard, setDashboard] = useState({ TOTAL: 0, APPLIED: 0, IN_REVIEW: 0, INTERVIEW: 0, OFFER: 0, REJECTED: 0 });
  const [form, setForm] = useState(createEmptyForm);
  const [editing, setEditing] = useState(null);
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState('ALL');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function load(signal) {
    try {
      const params = new URLSearchParams();
      if (search.trim()) params.set('search', search.trim());
      if (filter !== 'ALL') params.set('status', filter);
      const response = await fetch(API + '?' + params.toString(), { signal });
      if (!response.ok) throw new Error('Could not load applications. Is the backend running?');
      setItems(await response.json()); setError('');
    } catch (e) {
      if (e.name !== 'AbortError') setError(e.message);
    }
  }
  async function loadDashboard() {
    try {
      const response = await fetch(API + '/dashboard');
      if (!response.ok) throw new Error('Could not load dashboard totals.');
      setDashboard(await response.json());
    } catch (e) { setError(e.message); }
  }
  useEffect(() => {
    const controller = new AbortController();
    const timer = setTimeout(() => load(controller.signal), 250);
    return () => { clearTimeout(timer); controller.abort(); };
  }, [search, filter]);
  useEffect(() => { loadDashboard(); }, []);

  const counts = dashboard;

  function change(e) { setForm({ ...form, [e.target.name]: e.target.value }); }
  function reset() { setForm(createEmptyForm()); setEditing(null); }
  async function submit(e) {
    e.preventDefault(); setBusy(true); setError('');
    try {
      const response = await fetch(editing ? API + '/' + editing : API, {
        method: editing ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(form)
      });
      if (!response.ok) { const body = await response.json().catch(() => ({})); throw new Error(body.message || 'Please check the form and try again.'); }
      reset(); await Promise.all([load(), loadDashboard()]);
    } catch (e) { setError(e.message); } finally { setBusy(false); }
  }
  function edit(item) { setEditing(item.id); setForm({ company: item.company, role: item.role, location: item.location || '', status: item.status, appliedDate: item.appliedDate, notes: item.notes || '' }); window.scrollTo({ top: 0, behavior: 'smooth' }); }
  async function remove(id) {
    if (!window.confirm('Delete this application?')) return;
    try { const response = await fetch(API + '/' + id, { method: 'DELETE' }); if (!response.ok) throw new Error('Delete failed.'); await Promise.all([load(), loadDashboard()]); }
    catch (e) { setError(e.message); }
  }

  return <main className="shell">
    <header className="topbar"><a className="brand" href="#"><span className="brand-mark">J</span> JobTrack</a><span className="tagline">Your career, organised.</span></header>
    <section className="hero"><div><p className="eyebrow">CAREER WORKSPACE</p><h1>Keep every opportunity<br/><em>moving forward.</em></h1><p className="sub">Track applications, stay organised, and see your progress in one place.</p></div><div className="hero-art" aria-hidden="true"><span>↗</span><small>YOUR NEXT<br/>OPPORTUNITY</small></div></section>
    <section className="stats">{['TOTAL','APPLIED','IN_REVIEW','INTERVIEW','OFFER','REJECTED'].map((s,i)=><article className="stat" key={s}><span>{s.replace('_',' ')}</span><strong>{counts[s] || 0}</strong><small>{i===0?'All applications':'Current status'}</small></article>)}</section>
    {error && <div className="alert" role="alert">{error}</div>}
    <section className="workspace">
      <form className="panel form-panel" onSubmit={submit}><div className="panel-heading"><div><p className="eyebrow">WORKSPACE</p><h2>{editing ? 'Edit application' : 'Add an application'}</h2></div><span className="plus">＋</span></div>
        <label>Company name<input name="company" value={form.company} onChange={change} placeholder="e.g. Acme Technologies" maxLength="120" required/></label>
        <label>Job role<input name="role" value={form.role} onChange={change} placeholder="e.g. Software Engineer" maxLength="120" required/></label>
        <div className="two"><label>Location<input name="location" value={form.location} onChange={change} placeholder="City / Remote" maxLength="120"/></label><label>Applied date<input type="date" name="appliedDate" value={form.appliedDate} onChange={change} required/></label></div>
        <label>Status<select name="status" value={form.status} onChange={change}>{statuses.map(s=><option key={s} value={s}>{s.replace('_',' ')}</option>)}</select></label>
        <label>Notes<textarea name="notes" value={form.notes} onChange={change} placeholder="Recruiter details, next steps..." maxLength="1000" rows="3"/></label>
        <div className="actions"><button disabled={busy}>{busy ? 'Saving…' : editing ? 'Save changes' : 'Add application'}</button>{editing && <button type="button" className="secondary" onClick={reset}>Cancel</button>}</div>
      </form>
      <section className="panel list-panel"><div className="list-heading"><div><p className="eyebrow">YOUR PIPELINE</p><h2>Applications</h2></div><span className="count">{items.length} shown</span></div>
        <div className="toolbar"><input aria-label="Search applications" value={search} onChange={e=>setSearch(e.target.value)} placeholder="Search company or role…"/><select aria-label="Filter status" value={filter} onChange={e=>setFilter(e.target.value)}><option value="ALL">All statuses</option>{statuses.map(s=><option key={s}>{s}</option>)}</select></div>
        {items.length ? <div className="application-list">{items.map(item=><article className="application" key={item.id}><div className="company-icon">{item.company.slice(0,1).toUpperCase()}</div><div className="application-info"><h3>{item.role}</h3><p>{item.company} {item.location ? '· '+item.location : ''}</p><small>Applied {item.appliedDate}</small>{item.notes && <p className="notes">{item.notes}</p>}</div><div className="application-side"><span className={'status '+item.status.toLowerCase()}>{item.status.replace('_',' ')}</span><div className="item-actions"><button className="text-button" onClick={()=>edit(item)}>Edit</button><button className="text-button danger" onClick={()=>remove(item.id)}>Delete</button></div></div></article>)}</div> : <div className="empty"><span>◎</span><h3>No applications found</h3><p>Add your first application or change the search filter.</p></div>}
      </section>
    </section>
    <footer>JobTrack <span>·</span> Built to make your job search clearer.</footer>
  </main>;
}
