'use strict';
const $ = (s, r = document) => r.querySelector(s);
const esc = v => String(v ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const fmtDate = d => new Date(d + 'T00:00:00').toLocaleDateString('fr-FR', {day: 'numeric', month: 'short', year: 'numeric'});
const fmtMoney = n => Number(n).toLocaleString('fr-FR', {maximumFractionDigits: 2}) + ' TND';

async function api(method, url, body) {
  const res = await fetch(url, {method, headers: body ? {'Content-Type': 'application/json'} : {}, body: body ? JSON.stringify(body) : undefined});
  if (res.status === 204) return null;
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.erreur || 'Erreur ' + res.status);
  return data;
}

let D = {destinations: [], voyages: [], clients: [], reservations: [], paiements: []};
const F = {};   // filtres de recherche (appellent les endpoints /search)

async function refresh() {
  const [destinations, voyages, clients, reservations, paiements] = await Promise.all(
    ['destinations', 'voyages', 'clients', 'reservations', 'paiements'].map(n => api('GET', '/api/' + n)));
  D = {destinations, voyages, clients, reservations, paiements};
}

const placesPrises = id => D.reservations.filter(r => r.voyageId === id && r.statut !== 'ANNULEE').reduce((s, r) => s + r.nombrePersonnes, 0);
const voyageDe = id => D.voyages.find(v => v.id === id);
const totalDe = r => (voyageDe(r.voyageId)?.prix || 0) * r.nombrePersonnes;
const payeDe = r => D.paiements.filter(p => p.reservationId === r.id && p.statut === 'ACCEPTE').reduce((s, p) => s + p.montant, 0);

function toast(msg, bad) {
  const t = $('#toast'); t.textContent = msg; t.className = 'show' + (bad ? ' bad' : '');
  clearTimeout(toast.t); toast.t = setTimeout(() => t.className = '', 3500);
}

/* ---------- formulaire modal générique ---------- */
function openForm(title, fields, init, onSubmit) {
  const frm = $('#frm');
  frm.innerHTML = `<h2>${esc(title)}</h2>` + fields.map(f => {
    const v = init[f.k] ?? '';
    const ctl = f.options
      ? `<select name="${f.k}">${f.options.map(o => `<option value="${esc(o[0])}" ${String(o[0]) === String(v) ? 'selected' : ''}>${esc(o[1])}</option>`).join('')}</select>`
      : f.area ? `<textarea name="${f.k}" rows="3">${esc(v)}</textarea>`
      : `<input name="${f.k}" type="${f.type || 'text'}" value="${esc(v)}" ${f.step ? `step="${f.step}"` : ''}>`;
    return `<div class="f"><label>${esc(f.label)}</label>${ctl}</div>`;
  }).join('') + `<p class="err" id="ferr"></p><div class="dlgacts"><button class="btn ghost" value="cancel" type="button" id="fcancel">Annuler</button><button class="btn" type="submit">Enregistrer</button></div>`;
  const dlg = $('#dlg');
  $('#fcancel').onclick = () => dlg.close();
  frm.onsubmit = async e => {
    e.preventDefault();
    const data = {};
    fields.forEach(f => { const el = frm.elements[f.k]; data[f.k] = f.num ? Number(el.value) : el.value; });
    try { await onSubmit(data); dlg.close(); await refresh(); render(); }
    catch (err) { $('#ferr').textContent = err.message; }
  };
  dlg.showModal();
}

async function act(fn, ok) {
  try { await fn(); if (ok) toast(ok); await refresh(); render(); }
  catch (err) { toast(err.message, true); }
}

/* ---------- vues ---------- */
const views = {
  '': () => {
    const today = new Date().toISOString().slice(0, 10);
    const next = D.voyages.filter(v => v.dateDepart >= today).sort((a, b) => a.dateDepart.localeCompare(b.dateDepart)).slice(0, 6);
    const due = D.reservations.filter(r => r.statut === 'CONFIRMEE').map(r => ({r, reste: totalDe(r) - payeDe(r)})).filter(x => x.reste > 0.001).sort((a, b) => b.reste - a.reste).slice(0, 6);
    const actives = D.reservations.filter(r => r.statut === 'CONFIRMEE').length;
    return `<h1>Tableau de bord</h1>
      <p class="sub">${fmtDate(today)}</p>
      <p class="counts"><span><b>${D.destinations.length}</b>destinations</span><span><b>${D.voyages.length}</b>voyages</span><span><b>${D.clients.length}</b>clients</span><span><b>${actives}</b>réservations confirmées</span></p>
      <section class="board"><h2>Prochains départs</h2><p class="sub">Les places restantes tiennent compte des réservations non annulées.</p>
        <table><thead><tr><th>Départ</th><th>Voyage</th><th>Destination</th><th class="num">Places restantes</th><th class="num">Prix par personne</th></tr></thead><tbody>
        ${next.map(v => { const left = v.placesDisponibles - placesPrises(v.id); return `<tr><td class="date">${fmtDate(v.dateDepart)}</td><td>${esc(v.titre)}</td><td>${esc(v.destination)}</td><td class="num ${left <= 3 ? 'low' : ''}">${left} / ${v.placesDisponibles}</td><td class="num">${fmtMoney(v.prix)}</td></tr>`; }).join('') || '<tr><td colspan="5">Aucun départ à venir. Ajoutez un voyage pour commencer.</td></tr>'}
        </tbody></table></section>
      <div class="cols"><section><h2>Dernières réservations</h2><div class="tablewrap"><table><thead><tr><th>Client</th><th>Voyage</th><th class="num">Pers.</th><th>Statut</th></tr></thead><tbody>
        ${D.reservations.slice(-5).reverse().map(r => `<tr><td>${esc(r.client)}</td><td>${esc(r.voyage)}</td><td class="num">${r.nombrePersonnes}</td><td>${pill(r.statut)}</td></tr>`).join('') || '<tr><td colspan="4" class="empty">Aucune réservation.</td></tr>'}
        </tbody></table></div></section>
        <section><h2>Paiements à encaisser</h2><div class="tablewrap"><table><tbody>
        ${due.map(x => `<tr><td>${esc(x.r.client)}<br><small>${esc(x.r.voyage)}</small></td><td class="num">${fmtMoney(x.reste)}</td><td class="acts"><button class="btn sm ghost" data-a="payer" data-id="${x.r.id}">Payer</button></td></tr>`).join('') || '<tr><td class="empty">Tout est réglé.</td></tr>'}
        </tbody></table></div></section></div>`;
  },

  destinations: () => `<h1>Destinations</h1><p class="sub">Les lieux proposés par l'agence.</p>
    <div class="bar"><input id="q" placeholder="Rechercher par pays" value="${esc(F.pays || '')}" aria-label="Pays"><span class="grow"></span><button class="btn" data-a="add-dest">Ajouter une destination</button></div>
    <div class="dests">${(F.destRes || D.destinations).map(d => { const n = D.voyages.filter(v => v.destinationId === d.id).length; return `<article class="dest"><h3>${esc(d.ville)}</h3><p class="pays">${esc(d.pays)}</p><p class="d">${esc(d.description)}</p>
      <div class="foot"><a href="#/voyages" data-a="voir" data-id="${d.id}">${n} voyage${n > 1 ? 's' : ''}</a><span class="acts"><button class="btn sm ghost" data-a="edit-dest" data-id="${d.id}">Modifier</button><button class="btn sm danger" data-a="del-dest" data-id="${d.id}">Supprimer</button></span></div></article>`; }).join('') || '<p class="empty">Aucune destination trouvée.</p>'}</div>`,

  voyages: () => {
    const dopts = '<option value="">Toutes les destinations</option>' + D.destinations.map(d => `<option value="${d.id}" ${String(F.dest) === String(d.id) ? 'selected' : ''}>${esc(d.ville)}, ${esc(d.pays)}</option>`).join('');
    return `<h1>Voyages</h1><p class="sub">Le catalogue des voyages organisés.</p>
    <div class="bar"><select id="fdest" aria-label="Destination">${dopts}</select><input id="fprix" type="number" min="0" placeholder="Prix maximum" value="${esc(F.prix || '')}" aria-label="Prix maximum"><span class="grow"></span><button class="btn" data-a="add-voy">Ajouter un voyage</button></div>
    <div class="tablewrap"><table><thead><tr><th>Voyage</th><th>Destination</th><th>Dates</th><th class="num">Places</th><th class="num">Prix</th><th></th></tr></thead><tbody>
    ${(F.voyRes || D.voyages).map(v => { const left = v.placesDisponibles - placesPrises(v.id); return `<tr><td><b>${esc(v.titre)}</b></td><td>${esc(v.destination)}</td><td class="date">${fmtDate(v.dateDepart)} au ${fmtDate(v.dateRetour)}</td><td class="num ${left <= 3 ? 'low' : ''}">${left} / ${v.placesDisponibles}</td><td class="num">${fmtMoney(v.prix)}</td>
      <td class="acts"><button class="btn sm ghost" data-a="edit-voy" data-id="${v.id}">Modifier</button><button class="btn sm danger" data-a="del-voy" data-id="${v.id}">Supprimer</button></td></tr>`; }).join('') || '<tr><td colspan="6" class="empty">Aucun voyage ne correspond.</td></tr>'}
    </tbody></table></div>`;
  },

  clients: () => `<h1>Clients</h1><p class="sub">Les personnes qui réservent.</p>
    <div class="bar"><input id="q" placeholder="Rechercher par nom" value="${esc(F.nom || '')}" aria-label="Nom"><span class="grow"></span><button class="btn" data-a="add-cli">Ajouter un client</button></div>
    <div class="tablewrap"><table><thead><tr><th>Nom</th><th>Email</th><th>Téléphone</th><th class="num">Réservations</th><th></th></tr></thead><tbody>
    ${(F.cliRes || D.clients).map(c => `<tr><td><b>${esc(c.nom)}</b> ${esc(c.prenom)}</td><td>${esc(c.email)}</td><td>${esc(c.telephone)}</td><td class="num">${D.reservations.filter(r => r.clientId === c.id).length}</td>
      <td class="acts"><button class="btn sm ghost" data-a="edit-cli" data-id="${c.id}">Modifier</button><button class="btn sm danger" data-a="del-cli" data-id="${c.id}">Supprimer</button></td></tr>`).join('') || '<tr><td colspan="5" class="empty">Aucun client trouvé.</td></tr>'}
    </tbody></table></div>`,

  reservations: () => `<h1>Réservations</h1><p class="sub">Réserver, modifier, annuler et suivre le règlement.</p>
    <div class="bar"><select id="fstat" aria-label="Statut"><option value="">Tous les statuts</option><option ${F.statut === 'CONFIRMEE' ? 'selected' : ''} value="CONFIRMEE">Confirmées</option><option ${F.statut === 'ANNULEE' ? 'selected' : ''} value="ANNULEE">Annulées</option></select><span class="grow"></span><button class="btn" data-a="add-res">Nouvelle réservation</button></div>
    <div class="tablewrap"><table><thead><tr><th>Client</th><th>Voyage</th><th>Date</th><th class="num">Pers.</th><th>Statut</th><th>Règlement</th><th></th></tr></thead><tbody>
    ${(F.resRes || D.reservations).map(r => { const t = totalDe(r), p = payeDe(r), pct = t ? Math.min(100, p / t * 100) : 0, off = r.statut === 'ANNULEE';
      return `<tr><td>${esc(r.client)}</td><td>${esc(r.voyage)}</td><td class="date">${fmtDate(r.dateReservation)}</td><td class="num">${r.nombrePersonnes}</td><td>${pill(r.statut)}</td>
      <td style="white-space:nowrap">${fmtMoney(p)} sur ${fmtMoney(t)}<div class="meter"><i style="width:${pct}%"></i></div></td>
      <td class="acts">${off ? '' : `${t - p > 0.001 ? `<button class="btn sm ghost" data-a="payer" data-id="${r.id}">Payer</button>` : ''}<button class="btn sm ghost" data-a="edit-res" data-id="${r.id}">Modifier</button><button class="btn sm ghost" data-a="cancel-res" data-id="${r.id}">Annuler</button>`}<button class="btn sm danger" data-a="del-res" data-id="${r.id}">Supprimer</button></td></tr>`; }).join('') || '<tr><td colspan="7" class="empty">Aucune réservation ne correspond.</td></tr>'}
    </tbody></table></div>`,

  paiements: () => `<h1>Paiements</h1><p class="sub">Tous les règlements enregistrés.</p>
    <div class="bar"><span class="grow"></span><button class="btn" data-a="add-pay">Enregistrer un paiement</button></div>
    <div class="tablewrap"><table><thead><tr><th>Date</th><th>Réservation</th><th>Méthode</th><th>Statut</th><th class="num">Montant</th><th></th></tr></thead><tbody>
    ${D.paiements.map(p => { const r = D.reservations.find(x => x.id === p.reservationId); return `<tr><td class="date">${fmtDate(p.datePaiement)}</td><td>${r ? esc(r.client) + ', ' + esc(r.voyage) : '#' + p.reservationId}</td><td>${esc(p.methode)}</td><td>${pill(p.statut)}</td><td class="num">${fmtMoney(p.montant)}</td>
      <td class="acts"><button class="btn sm ghost" data-a="edit-pay" data-id="${p.id}">Modifier</button><button class="btn sm danger" data-a="del-pay" data-id="${p.id}">Supprimer</button></td></tr>`; }).join('') || '<tr><td colspan="6" class="empty">Aucun paiement enregistré.</td></tr>'}
    </tbody></table></div>`
};

function pill(s) { return `<span class="pill ${s === 'ANNULEE' ? 'off' : 'ok'}">${s === 'CONFIRMEE' ? 'Confirmée' : s === 'ANNULEE' ? 'Annulée' : 'Accepté'}</span>`; }

function render() {
  const route = location.hash.replace(/^#\/?/, '');
  const name = views[route] ? route : '';
  document.querySelectorAll('#nav a').forEach(a => a.classList.toggle('on', a.getAttribute('href') === '#/' + name));
  $('#view').innerHTML = views[name]();
  const q = $('#q');
  if (q) q.oninput = debounce(async () => {
    const key = name === 'destinations' ? 'pays' : 'nom', val = q.value.trim(); F[key] = val;
    F[name === 'destinations' ? 'destRes' : 'cliRes'] = val ? await api('GET', `/api/${name}/search?${key}=${encodeURIComponent(val)}`).catch(() => []) : null;
    keepFocus(() => render());
  }, 250);
  const fd = $('#fdest'), fp = $('#fprix'), fs = $('#fstat');
  if (fd) fd.onchange = async () => { F.dest = fd.value; F.prix = ''; F.voyRes = fd.value ? await api('GET', '/api/voyages/search/destination?destinationId=' + fd.value) : null; render(); };
  if (fp) fp.onchange = async () => { F.prix = fp.value; F.dest = ''; F.voyRes = fp.value ? await api('GET', '/api/voyages/search/prix?prixMax=' + fp.value) : null; render(); };
  if (fs) fs.onchange = async () => { F.statut = fs.value; F.resRes = fs.value ? await api('GET', '/api/reservations/search?statut=' + fs.value) : null; render(); };
}
function keepFocus(fn) { fn(); const q = $('#q'); if (q) { q.focus(); q.setSelectionRange(q.value.length, q.value.length); } }
function debounce(fn, ms) { let t; return () => { clearTimeout(t); t = setTimeout(fn, ms); }; }

/* ---------- actions ---------- */
const opts = (list, label) => list.map(x => [x.id, label(x)]);
const forms = {
  dest: [{k: 'pays', label: 'Pays'}, {k: 'ville', label: 'Ville'}, {k: 'description', label: 'Description', area: true}],
  cli: [{k: 'nom', label: 'Nom'}, {k: 'prenom', label: 'Prénom'}, {k: 'email', label: 'Email', type: 'email'}, {k: 'telephone', label: 'Téléphone'}]
};
const voyFields = () => [{k: 'titre', label: 'Titre'}, {k: 'dateDepart', label: 'Date de départ', type: 'date'}, {k: 'dateRetour', label: 'Date de retour', type: 'date'},
  {k: 'prix', label: 'Prix par personne (TND)', type: 'number', num: true}, {k: 'placesDisponibles', label: 'Nombre de places', type: 'number', num: true},
  {k: 'destinationId', label: 'Destination', num: true, options: opts(D.destinations, d => d.ville + ', ' + d.pays)}];
const resFields = () => [{k: 'clientId', label: 'Client', num: true, options: opts(D.clients, c => c.nom + ' ' + c.prenom)},
  {k: 'voyageId', label: 'Voyage', num: true, options: opts(D.voyages, v => v.titre)}, {k: 'nombrePersonnes', label: 'Nombre de personnes', type: 'number', num: true}];
const payFields = () => [{k: 'reservationId', label: 'Réservation', num: true, options: opts(D.reservations.filter(r => r.statut === 'CONFIRMEE'), r => r.client + ', ' + r.voyage)},
  {k: 'montant', label: 'Montant (TND)', type: 'number', num: true, step: '0.01'}, {k: 'methode', label: 'Méthode', options: [['CARTE', 'Carte bancaire'], ['VIREMENT', 'Virement'], ['ESPECES', 'Espèces']]}];

const handlers = {
  'add-dest': () => openForm('Nouvelle destination', forms.dest, {}, d => api('POST', '/api/destinations', d)),
  'edit-dest': id => openForm('Modifier la destination', forms.dest, D.destinations.find(x => x.id === id), d => api('PUT', '/api/destinations/' + id, d)),
  'del-dest': id => confirm('Supprimer cette destination ?') && act(() => api('DELETE', '/api/destinations/' + id), 'Destination supprimée'),
  'add-voy': () => openForm('Nouveau voyage', voyFields(), {}, d => api('POST', '/api/voyages', d)),
  'edit-voy': id => openForm('Modifier le voyage', voyFields(), voyageDe(id), d => api('PUT', '/api/voyages/' + id, d)),
  'del-voy': id => confirm('Supprimer ce voyage ?') && act(() => api('DELETE', '/api/voyages/' + id), 'Voyage supprimé'),
  'add-cli': () => openForm('Nouveau client', forms.cli, {}, d => api('POST', '/api/clients', d)),
  'edit-cli': id => openForm('Modifier le client', forms.cli, D.clients.find(x => x.id === id), d => api('PUT', '/api/clients/' + id, d)),
  'del-cli': id => confirm('Supprimer ce client ?') && act(() => api('DELETE', '/api/clients/' + id), 'Client supprimé'),
  'add-res': () => openForm('Nouvelle réservation', resFields(), {nombrePersonnes: 1}, d => api('POST', '/api/reservations', d)),
  'edit-res': id => openForm('Modifier la réservation', resFields(), D.reservations.find(x => x.id === id), d => api('PUT', '/api/reservations/' + id, d)),
  'cancel-res': id => confirm('Annuler cette réservation ?') && act(() => api('PATCH', `/api/reservations/${id}/annuler`), 'Réservation annulée'),
  'del-res': id => confirm('Supprimer cette réservation ?') && act(() => api('DELETE', '/api/reservations/' + id), 'Réservation supprimée'),
  'add-pay': () => openForm('Nouveau paiement', payFields(), {}, d => api('POST', '/api/paiements', d)),
  'payer': id => { const r = D.reservations.find(x => x.id === id); openForm('Payer la réservation', payFields(), {reservationId: id, montant: Math.max(0, totalDe(r) - payeDe(r))}, d => api('POST', '/api/paiements', d)); },
  'edit-pay': id => openForm('Modifier le paiement', payFields(), D.paiements.find(x => x.id === id), d => api('PUT', '/api/paiements/' + id, d)),
  'del-pay': id => confirm('Supprimer ce paiement ?') && act(() => api('DELETE', '/api/paiements/' + id), 'Paiement supprimé'),
  'voir': id => { F.dest = id; F.prix = ''; api('GET', '/api/voyages/search/destination?destinationId=' + id).then(r => { F.voyRes = r; render(); }); }
};

document.addEventListener('click', e => {
  const b = e.target.closest('[data-a]'); if (!b) return;
  const fn = handlers[b.dataset.a]; if (fn) fn(b.dataset.id ? Number(b.dataset.id) : undefined);
});
window.addEventListener('hashchange', render);
refresh().then(render).catch(() => { $('#view').innerHTML = '<p class="empty">Impossible de joindre l\'API sur ce serveur. Lancez l\'application avec mvn spring-boot:run.</p>'; });
