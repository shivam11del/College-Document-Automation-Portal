const BASE = 'http://localhost:8080/api';
export function getToken(){ return localStorage.getItem('portal_token'); }
export async function api(path, options={}) {
  const headers = { ...(options.headers || {}) };
  if(getToken()) headers.Authorization = `Bearer ${getToken()}`;
  if(options.body && !(options.body instanceof FormData)) headers['Content-Type']='application/json';
  const response = await fetch(`${BASE}${path}`, {...options, headers});
  const type=response.headers.get('content-type') || '';
  const data=type.includes('application/json') ? await response.json() : await response.blob();
  if(!response.ok) throw new Error(data.message || 'Request failed');
  return data;
}
