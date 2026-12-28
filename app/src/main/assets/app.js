const $ = id => document.getElementById(id);
const store = (k, d) => { try { return JSON.parse(localStorage.getItem(k)) ?? d; } catch { return d; } };
const keep = (k, v) => localStorage.setItem(k, JSON.stringify(v));
const esc = s => String(s).replace(/[&<>"']/g, c => `&#${c.charCodeAt(0)};`);
const TITLES = { live: 'ਲਾਈਵ ਟੀਵੀ', movies: 'ਫਿਲਮਾਂ', series: 'ਸੀਰੀਜ਼', favorites: 'ਫੇਵਰਿਟ' };
let accounts = [], active = store('active', ''), data = {}, tab = 'live', cat = 'all', query = '',
    episodes = null, status = '', editing = '', shown = [];
let favs = new Set(store('favs:' + active, []));

function refreshAccounts() {
  accounts = JSON.parse(Nova.getAccounts());
  const a = accounts.find(x => x.id === active);
  $('accountCount').textContent = accounts.length;
  $('activeName').textContent = a ? a.name : 'ਖਾਤਾ ਜੋੜੋ';
  $('activeAvatar').textContent = a ? a.name[0].toUpperCase() : '+';
}
function selectAccount(id) {
  active = id; keep('active', id); data = {}; episodes = null; cat = 'all';
  favs = new Set(store('favs:' + id, []));
  refreshAccounts(); closeModal('accountsModal');
  status = id ? 'ਲੋਡ ਹੋ ਰਿਹਾ ਹੈ…' : '';
  if (id) Nova.load(id);
  render();
}
function onLoaded(error) {
  status = error; data = error ? {} : JSON.parse(Nova.getCatalog()); render();
}
function onEpisodes(list) {
  episodes = list; status = list.length ? '' : 'ਕੋਈ ਐਪੀਸੋਡ ਨਹੀਂ ਮਿਲਿਆ'; render();
}
function items() {
  if (episodes) return episodes;
  if (tab === 'favorites') return Object.values(data).flatMap(s => s.items).filter(i => favs.has(i.id));
  const all = data[tab]?.items || [];
  return cat === 'all' ? all : all.filter(i => i.cat === cat);
}
function render() {
  const cats = [{ id: 'all', name: 'ਸਾਰੇ' }, ...(data[tab]?.categories || [])];
  $('categoryList').innerHTML = cats.map((c, n) =>
    `<div class="cat-item ${c.id === cat ? 'active' : ''}" tabindex="0" onclick="selectCategory(${n})"><span>${esc(c.name)}</span></div>`).join('');
  $('sectionTitle').textContent = TITLES[tab];
  const q = query.toLowerCase();
  const found = items().filter(i => i.name.toLowerCase().includes(q));
  shown = found.slice(0, 300);
  if (!shown.length) {
    const msg = !active ? 'ਪਹਿਲਾਂ Xtream ਖਾਤਾ ਜਾਂ M3U ਪਲੇਲਿਸਟ ਜੋੜੋ' : status || 'ਇੱਥੇ ਕੁਝ ਨਹੀਂ';
    $('gridArea').innerHTML = `<div class="empty" style="grid-column:1/-1"><div class="title">${esc(msg)}</div></div>`;
    return;
  }
  $('gridArea').innerHTML = shown.map((i, n) => `
    <div class="card" tabindex="0" onclick="openItem(${n})">
      <div class="card-thumb"><div class="channel-logo">${esc(i.name[0] || '?')}</div>
        <button class="fav-btn ${favs.has(i.id) ? 'active' : ''}" onclick="event.stopPropagation();toggleFav(${n})">★</button></div>
      <div class="card-body"><div class="card-title">${esc(i.name)}</div></div>
    </div>`).join('') + (found.length > 300 ? `<div style="grid-column:1/-1">ਪਹਿਲੇ 300 / ${found.length}: ਬਾਕੀ ਲਈ ਖੋਜ ਕਰੋ</div>` : '');
}
function openItem(n) {
  const i = shown[n];
  if (i.series) { episodes = []; status = 'ਲੋਡ ਹੋ ਰਿਹਾ ਹੈ…'; Nova.loadEpisodes(i.id); render(); }
  else Nova.openPlayer(i.id, i.name);
}
function toggleFav(n) {
  const id = shown[n].id; favs.has(id) ? favs.delete(id) : favs.add(id);
  keep('favs:' + active, [...favs]); render();
}
function switchTab(t) {
  tab = t; cat = 'all'; episodes = null; query = ''; $('searchInput').value = '';
  document.querySelectorAll('.tab').forEach(e => e.classList.toggle('active', e.dataset.tab === t));
  render();
}
function selectCategory(n) {
  cat = n ? data[tab].categories[n - 1].id : 'all'; episodes = null;
  $('sidebar').classList.remove('open'); render();
}
function handleSearch(v) { query = v.trim(); render(); }
function setLayout(l) {
  $('gridArea').classList.toggle('list-view', l === 'list');
  $('gridBtn').classList.toggle('active', l === 'grid'); $('listBtn').classList.toggle('active', l === 'list');
}
function toggleSidebar() { $('sidebar').classList.toggle('open'); }
function openModal(id) { $(id).classList.add('show'); $(id).querySelector('input,select,button,[tabindex]')?.focus(); }
function closeModal(id) { $(id).classList.remove('show'); }
function openAccounts() {
  $('accountList').innerHTML = accounts.map(a => `
    <div class="account-row ${a.id === active ? 'active' : ''}" tabindex="0" onclick="selectAccount('${a.id}')">
      <div class="info"><div class="name">${esc(a.name)}</div><div class="server">${esc(a.host)}</div></div>
      <div class="row-actions"><button onclick="event.stopPropagation();openAccountForm('${a.id}')">✏️</button>
      <button class="del" onclick="event.stopPropagation();deleteAccount('${a.id}')">🗑️</button></div>
    </div>`).join('');
  openModal('accountsModal');
}
function typeChanged() {
  const m = $('fType').value === 'm3u';
  $('xtreamFields').style.display = m ? 'none' : '';
  $('serverLabel').textContent = m ? 'M3U ਲਿੰਕ' : 'ਸਰਵਰ URL';
}
function openAccountForm(id = '') {
  const a = accounts.find(x => x.id === id) || {}; editing = id;
  $('fType').value = a.type || 'xtream'; $('fName').value = a.name || ''; $('fUser').value = a.user || '';
  $('fServer').value = ''; $('fPass').value = '';
  $('fServer').placeholder = id ? 'ਖਾਲੀ ਛੱਡੋ = ਪੁਰਾਣਾ ਰਹੇਗਾ' : 'http://server:port';
  typeChanged(); closeModal('accountsModal'); openModal('accountFormModal');
}
function saveAccount() {
  const r = JSON.parse(Nova.saveAccount(JSON.stringify({ id: editing, type: $('fType').value,
    name: $('fName').value.trim() || 'ਮੇਰਾ ਖਾਤਾ', server: $('fServer').value.trim(),
    user: $('fUser').value.trim(), pass: $('fPass').value })));
  if (r.error) return toast(r.error);
  closeModal('accountFormModal'); refreshAccounts(); selectAccount(r.id);
}
function deleteAccount(id) {
  Nova.deleteAccount(id); localStorage.removeItem('favs:' + id); refreshAccounts();
  if (id === active) selectAccount(accounts[0]?.id || '');
  openAccounts();
}
function openSettings() { openModal('settingsModal'); }
const prefs = store('prefs', {});
function applyPrefs() {
  const s = document.documentElement;
  s.dataset.theme = prefs.theme || 'dark';
  if (prefs.accent) { s.style.setProperty('--accent', prefs.accent[0]); s.style.setProperty('--accent-2', prefs.accent[1]); }
  s.style.setProperty('--scale', prefs.scale || 1); keep('prefs', prefs);
}
function setTheme(t) { prefs.theme = t; applyPrefs(); }
function setAccent(a, b) { prefs.accent = [a, b]; applyPrefs(); }
function setScale(n) { prefs.scale = n; applyPrefs(); }
let timer;
function toast(m) {
  $('toastMsg').textContent = m; $('toast').classList.add('show');
  clearTimeout(timer); timer = setTimeout(() => $('toast').classList.remove('show'), 2500);
}
function goBack() {
  const m = document.querySelector('.modal-overlay.show');
  if (m) m.classList.remove('show');
  else if ($('sidebar').classList.contains('open')) toggleSidebar();
  else if (episodes) { episodes = null; status = ''; render(); }
  else return false;
  return true;
}
// TV remote: move focus to the nearest control in the pressed direction.
document.addEventListener('keydown', e => {
  const d = { ArrowUp: [0, -1], ArrowDown: [0, 1], ArrowLeft: [-1, 0], ArrowRight: [1, 0] }[e.key];
  const cur = document.activeElement;
  if (e.key === 'Enter' && cur.matches('div[tabindex],.swatch')) { cur.click(); e.preventDefault(); return; }
  if (!d || (cur.matches('input') && d[0])) return;
  const root = document.querySelector('.modal-overlay.show') || $('app');
  const mid = el => { const r = el.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; };
  const from = cur === document.body ? [0, 0] : mid(cur);
  let best, score = Infinity;
  root.querySelectorAll('button,input,select,[tabindex]').forEach(el => {
    const r = el.getBoundingClientRect();
    if (el === cur || !r.width || r.right <= 0) return;
    const p = mid(el), dx = p[0] - from[0], dy = p[1] - from[1];
    const along = dx * d[0] + dy * d[1], across = Math.abs(dx * d[1]) + Math.abs(dy * d[0]);
    if (along > 4 && along + across * 2 < score) { best = el; score = along + across * 2; }
  });
  if (best) { best.focus(); best.scrollIntoView({ block: 'nearest' }); e.preventDefault(); }
});
document.querySelectorAll('.swatch').forEach(s => s.tabIndex = 0);
applyPrefs(); refreshAccounts();
selectAccount(accounts.some(a => a.id === active) ? active : accounts[0]?.id || '');
