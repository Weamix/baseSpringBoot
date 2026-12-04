export const resources = ['films', 'series', 'genres'];
export async function request(resource, method = 'GET', body, id) {
  const response = await fetch(`/api/${resource}${id == null ? '' : `/${encodeURIComponent(id)}`}`, {
    method, headers: body === undefined ? {} : { 'Content-Type': 'application/json' },
    ...(body === undefined ? {} : { body: JSON.stringify(body) })
  });
  const raw = await response.text();
  let data; try { data = JSON.parse(raw); } catch { data = null; }
  if (!response.ok) {
    const messages = {400:'Données invalides. Vérifiez les champs.',401:'Authentification requise.',403:'Accès interdit.',404:'Élément introuvable.',409:'Conflit : cet élément est peut-être utilisé.'};
    throw new Error(`${response.status} — ${data?.message || data?.detail || messages[response.status] || 'Erreur du serveur.'}`);
  }
  if (method === 'GET' && data == null) throw new Error('Réponse API invalide. Vérifiez Spring Boot.');
  return data;
}
export function titleOf(type, item) { return type === 'films' ? item.titre : type === 'series' ? item.title : item.name; }
export function yearOf(type, item) { return type === 'films' ? item.anneeSortie : item.releaseYear; }
