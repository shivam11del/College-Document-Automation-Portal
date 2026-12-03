import React, { useEffect, useState } from 'react';
import { api, getToken } from './api';

function App(){
 const [user,setUser]=useState(()=>JSON.parse(localStorage.getItem('portal_user')||'null'));
 const [mode,setMode]=useState('login');
 const [error,setError]=useState('');
 const [items,setItems]=useState([]);
 const [busy,setBusy]=useState(false);

 async function authenticate(e){
  e.preventDefault(); setError(''); setBusy(true);
  const f=new FormData(e.currentTarget);
  const payload=Object.fromEntries(f.entries());
  try{
   const data=await api(`/auth/${mode}`,{method:'POST',body:JSON.stringify(payload)});
   localStorage.setItem('portal_token',data.token);
   const u={name:data.name,email:data.email,role:data.role};
   localStorage.setItem('portal_user',JSON.stringify(u)); setUser(u);
  }catch(err){setError(err.message)}finally{setBusy(false)}
 }
 function logout(){localStorage.clear();setUser(null);setItems([])}
 async function load(){
  try{setItems(await api(user.role==='STUDENT'?'/documents/my':'/documents'))}
  catch(e){setError(e.message)}
 }
 useEffect(()=>{if(user)load()},[user]);
 async function upload(e){
  e.preventDefault();setError('');setBusy(true);
  const form=new FormData(e.currentTarget);
  try{await api('/documents',{method:'POST',body:form});e.currentTarget.reset();await load()}
  catch(err){setError(err.message)}finally{setBusy(false)}
 }
 async function review(id,status){
  const comment=window.prompt(`Optional comment for ${status.toLowerCase()}:`,'');
  if(comment===null)return;
  try{await api(`/documents/${id}/review`,{method:'PATCH',body:JSON.stringify({status,reviewComment:comment})});await load()}
  catch(e){setError(e.message)}
 }
 async function download(id,name){
  try{
   const blob=await api(`/documents/${id}/download`);
   const url=URL.createObjectURL(blob);const a=document.createElement('a');
   a.href=url;a.download=name;a.click();URL.revokeObjectURL(url);
  }catch(e){setError(e.message)}
 }
 if(!user) return <main className="auth-shell"><section className="auth-card">
  <div className="brand-mark">CD</div><p className="eyebrow">ACADEMIC DOCUMENT WORKFLOW</p>
  <h1>{mode==='login'?'Welcome back':'Create your student account'}</h1>
  <p className="muted">A centralized portal for secure document submission and verification.</p>
  <form onSubmit={authenticate} className="stack">
   {mode==='register'&&<label>Full name<input name="name" required placeholder="Your full name"/></label>}
   <label>Email address<input name="email" type="email" required placeholder="name@example.com"/></label>
   <label>Password<input name="password" type="password" minLength="8" required placeholder="At least 8 characters"/></label>
   {error&&<p className="error">{error}</p>}
   <button disabled={busy}>{busy?'Please wait…':mode==='login'?'Sign in':'Create account'}</button>
  </form>
  <p className="switch">{mode==='login'?"New student?":"Already registered?"} <button className="link" onClick={()=>{setMode(mode==='login'?'register':'login');setError('')}}>{mode==='login'?'Create an account':'Sign in'}</button></p>
 </section></main>;
 return <div className="app-shell">
  <header className="topbar"><div className="brand"><div className="brand-mark small">CD</div><div><b>College Document Portal</b><small>Academic records, made simpler</small></div></div>
   <div className="profile"><span>{user.name} · {user.role}</span><button className="outline" onClick={logout}>Log out</button></div>
  </header>
  <main className="content">
   <div className="welcome"><div><p className="eyebrow">DASHBOARD</p><h1>Hello, {user.name.split(' ')[0]}</h1><p className="muted">{user.role==='STUDENT'?'Submit documents and track their verification status.':'Review student submissions and update their status.'}</p></div>
    <button className="outline" onClick={load}>↻ Refresh</button></div>
   {error&&<div className="alert">{error}<button onClick={()=>setError('')}>×</button></div>}
   {user.role==='STUDENT'&&<section className="panel">
    <div className="section-heading"><div><p className="eyebrow">NEW SUBMISSION</p><h2>Upload a document</h2></div><span className="pill">PDF / JPG / PNG · Max 10 MB</span></div>
    <form onSubmit={upload} className="upload-grid">
     <label>Document title<input name="title" required placeholder="e.g. Internship completion certificate"/></label>
     <label>Document type<select name="documentType" required defaultValue=""><option value="" disabled>Select type</option><option>Project Report</option><option>Internship Proof</option><option>Certificate Request</option><option>Academic Record</option><option>Other</option></select></label>
     <label className="wide">Description<textarea name="description" rows="2" placeholder="Add any details for the reviewer"/></label>
     <label className="wide">Choose file<input name="file" type="file" required accept=".pdf,.png,.jpg,.jpeg"/></label>
     <div className="wide"><button disabled={busy}>{busy?'Uploading…':'Submit document'}</button></div>
    </form>
   </section>}
   <section className="panel">
    <div className="section-heading"><div><p className="eyebrow">{user.role==='STUDENT'?'YOUR RECORDS':'DOCUMENT QUEUE'}</p><h2>{user.role==='STUDENT'?'My submissions':'Submitted documents'}</h2></div><span className="count">{items.length} records</span></div>
    {items.length===0?<div className="empty"><div className="empty-icon">▤</div><b>No documents yet</b><p className="muted">New submissions will appear here.</p></div>:
    <div className="table-wrap"><table><thead><tr><th>Document</th>{user.role!=='STUDENT'&&<th>Student</th>}<th>Submitted</th><th>Status</th><th>Review note</th><th>File</th>{user.role!=='STUDENT'&&<th>Action</th>}</tr></thead>
    <tbody>{items.map(d=><tr key={d.id}><td><b>{d.title}</b><small>{d.documentType}</small></td>
     {user.role!=='STUDENT'&&<td>{d.studentName}<small>{d.studentEmail}</small></td>}
     <td>{new Date(d.submittedAt).toLocaleDateString()}</td><td><span className={`status ${d.status.toLowerCase()}`}>{d.status}</span></td>
     <td>{d.reviewComment||'—'}</td><td><button className="text-button" onClick={()=>download(d.id,d.originalFileName)}>Download ↗</button></td>
     {user.role!=='STUDENT'&&<td className="actions"><button className="approve" onClick={()=>review(d.id,'APPROVED')}>Approve</button><button className="reject" onClick={()=>review(d.id,'REJECTED')}>Reject</button></td>}
    </tr>)}</tbody></table></div>}
   </section>
   <footer>College Document Automation Portal · Student / Faculty / Admin workflow</footer>
  </main>
 </div>
}
export default App;
