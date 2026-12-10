'use strict';
const { app, BrowserWindow, ipcMain, session, dialog, shell, safeStorage, nativeImage, Menu, clipboard } = require('electron');
const path = require('path');
const fs = require('fs');
const { spawn } = require('child_process');
const { pathToFileURL } = require('url');
const ads = require('./lib/adblock');

const REPO = 'faliqfaizullah-cloud/storm-browser';
let win = null, data = {}, blocked = 0, lastSent = -1;

// ---------- storage ----------
const dataFile = () => path.join(app.getPath('userData'), 'storm.json');
function loadData() { try { data = JSON.parse(fs.readFileSync(dataFile(), 'utf8')); } catch (e) { data = {}; } }
let saveTimer = null;
function persist() {
  clearTimeout(saveTimer);
  saveTimer = setTimeout(() => { try { fs.writeFileSync(dataFile(), JSON.stringify(data)); } catch (e) { } }, 250);
}
const THEMES = [{ bg: '#F0EEE9', fg: '#111111' }, { bg: '#000000', fg: '#F2F2F2' }, { bg: '#FFFFFF', fg: '#1C1C1E' }];
const themeOf = s => (s.theme != null ? s.theme | 0 : (s.oled ? 1 : 0));
const settings = () => Object.assign({ ads: true, oled: false, acc: 0, se: 0, proxy: '', autoupd: true, startfull: false }, data.settings || {});
const adsOn = () => settings().ads !== false;
const send = (ch, ...a) => { if (win && !win.isDestroyed()) win.webContents.send(ch, ...a); };

// ---------- sessions ----------
let UA = '';
function cleanUA() {
  if (!UA) UA = session.defaultSession.getUserAgent().replace(/\s(Electron|Storm|storm-browser)\/\S+/gi, '');
  return UA;
}
const PARTS = ['persist:storm', 'storm-private'];
const RISKY_EXT = new Set(['exe', 'msi', 'bat', 'cmd', 'scr', 'com', 'pif', 'jar', 'vbs', 'vbe', 'ps1', 'js', 'jse', 'wsf', 'lnk', 'sh', 'dmg', 'pkg', 'deb', 'rpm', 'iso', 'dll', 'reg', 'hta', 'cpl', 'apk', 'apks', 'xapk']);
function chromeBrands() { const m = String(process.versions.chrome || '126').split('.')[0]; return '"Chromium";v="' + m + '", "Google Chrome";v="' + m + '", "Not.A/Brand";v="99"'; }
function isAuthUrl(url) {
  let u; try { u = new URL(url); } catch (e) { return false; }
  const h = u.hostname, p = u.pathname;
  return /^(accounts\.google\.com|accounts\.youtube\.com|login\.microsoftonline\.com|login\.live\.com|appleid\.apple\.com)$/i.test(h)
    || (/(^|\.)facebook\.com$/i.test(h) && /\/dialog\//.test(p)) || (h === 'github.com' && /^\/login\/oauth/.test(p))
    || (/(^|\.)discord\.com$/i.test(h) && /oauth2/.test(p)) || (h === 'id.twitch.tv' && /oauth2/.test(p));
}
function sha256File(f) {
  return new Promise(res => {
    const h = require('crypto').createHash('sha256'), s = fs.createReadStream(f);
    s.on('data', d => h.update(d)); s.on('end', () => res(h.digest('hex'))); s.on('error', () => res(''));
  });
}
function setupSession(name) {
  const ses = session.fromPartition(name);
  ses.setUserAgent(cleanUA());
  // sign-in pages (Google especially) turn away anything that does not look like a normal Chrome
  ses.webRequest.onBeforeSendHeaders((d, cb) => {
    const h = d.requestHeaders;
    for (const k of Object.keys(h)) if (k.toLowerCase() === 'sec-ch-ua') h[k] = chromeBrands();
    cb({ requestHeaders: h });
  });
  ses.webRequest.onBeforeRequest((d, cb) => {
    if (adsOn() && d.resourceType !== 'mainFrame' && ads.isBlocked(d.url)) { blocked++; cb({ cancel: true }); }
    else cb({});
  });
  ses.setPermissionRequestHandler((wc, perm, cb) =>
    cb(['fullscreen', 'media', 'notifications', 'clipboard-sanitized-write', 'pointerLock', 'mediaKeySystem'].includes(perm)));
  ses.on('will-download', (e, item) => {
    const name = item.getFilename(), ext = path.extname(name).slice(1).toLowerCase(), url = item.getURL();
    const risky = RISKY_EXT.has(ext), insecure = /^http:/i.test(url);
    if (risky || insecure) {
      // ask first; the file is held until the answer
      let host = ''; try { host = new URL(url).hostname; } catch (x) { }
      item.setSavePath(path.join(app.getPath('downloads'), name));
      item.pause();
      let detail = 'From: ' + host + '\nSize: ' + (item.getTotalBytes() > 0 ? (item.getTotalBytes() / 1048576).toFixed(1) + ' MB' : 'unknown');
      if (risky) detail += '\n\nThis type of file (.' + ext + ') can install or run software on your computer. Only continue if you trust this site and were expecting this file.';
      if (insecure) detail += '\n\nThis site is not secure (http), so the file could have been changed on its way to you.';
      dialog.showMessageBox(win, { type: 'warning', buttons: ['Download anyway', 'Cancel'], defaultId: 1, cancelId: 1, title: 'Check this download', message: name, detail, noLink: true })
        .then(r => { if (r.response === 0) item.resume(); else item.cancel(); });
    }
    item.once('done', async (ev, state) => {
      send('toast', state === 'completed' ? 'Downloaded ' + name : 'Download ' + state);
      if (state !== 'completed' || !risky) return;
      const f = item.getSavePath(), sha = await sha256File(f);
      let more = '\n\nNot sure about this file? Check its fingerprint on VirusTotal. Only the fingerprint is looked up; the file itself is not uploaded.';
      if (['exe', 'msi'].includes(ext)) more += '\n\nWindows may show a "Windows protected your PC" (SmartScreen) message for programs it does not know yet. That message comes from Windows, not from Storm.';
      const r = await dialog.showMessageBox(win, { type: 'info', buttons: ['Check on VirusTotal', 'Show in folder', 'Close'], defaultId: 2, cancelId: 2, title: 'Downloaded', message: name, detail: 'SHA-256 fingerprint:\n' + (sha || '(could not be calculated)') + more, noLink: true });
      if (r.response === 0 && sha) send('open-tab', 'https://www.virustotal.com/gui/file/' + sha); else if (r.response === 1) shell.showItemInFolder(f);
    });
  });
  return ses;
}
async function applyProxy() {
  const p = (settings().proxy || '').trim();
  for (const n of PARTS) {
    try { await session.fromPartition(n).setProxy(p ? { proxyRules: p } : { mode: 'direct' }); } catch (e) { }
  }
}

// ---------- window ----------
function createWindow() {
  const s = settings();
  win = new BrowserWindow({
    width: 1360, height: 860, minWidth: 820, minHeight: 520, title: 'Storm', show: false,
    backgroundColor: THEMES[themeOf(s)].bg,
    icon: path.join(__dirname, 'renderer', 'icon.png'),
    titleBarStyle: 'hidden',
    titleBarOverlay: { color: THEMES[themeOf(s)].bg, symbolColor: THEMES[themeOf(s)].fg, height: 40 },
    webPreferences: {
      preload: path.join(__dirname, 'preload-ui.js'), webviewTag: true, contextIsolation: true,
      nodeIntegration: false, backgroundThrottling: false
    }
  });
  Menu.setApplicationMenu(null);
  win.once('ready-to-show', () => {
    if (settings().startfull) win.setFullScreen(true); else win.maximize();
    win.show();
  });
  win.on('enter-full-screen', () => send('fs', true));
  win.on('leave-full-screen', () => send('fs', false));
  win.loadFile(path.join(__dirname, 'renderer', 'index.html'));
  win.webContents.on('will-navigate', e => e.preventDefault());
  win.webContents.setWindowOpenHandler(({ url }) => { shell.openExternal(url); return { action: 'deny' }; });
  win.on('closed', () => { win = null; });
}

// guest pages (webviews): new windows -> new tab, shortcuts, context menu
app.on('web-contents-created', (e, wc) => {
  if (wc.getType() !== 'webview') return;
  // sign-in pop-ups must stay connected to the page that opened them, so they open as a real window
  wc.setWindowOpenHandler(({ url }) => {
    if (isAuthUrl(url)) return { action: 'allow', overrideBrowserWindowOptions: { width: 500, height: 720, autoHideMenuBar: true, parent: win, title: 'Sign in' } };
    send('open-tab', url); return { action: 'deny' };
  });
  wc.on('before-input-event', (ev, input) => {
    if (input.type !== 'keyDown') return;
    const c = input.control || input.meta, k = String(input.key).toLowerCase();
    let cmd = null;
    if (c && (k === '+' || k === '=')) cmd = 'zoomin';
    else if (c && k === '-') cmd = 'zoomout';
    else if (c && k === '0') cmd = 'zoom0';
    else if (c && !input.shift) {
      cmd = { t: 'new', w: 'close', l: 'focus', r: 'reload', d: 'bookmark', f: 'find', tab: 'next', j: 'notes', m: 'minimize' }[k] || null;
    } else if (c && input.shift) {
      cmd = { n: 'private', a: 'ai', tab: 'prev' }[k] || null;
    } else if (k === 'f5') cmd = 'reload';
    else if (k === 'f11') cmd = 'fullscreen';
    else if (k === 'escape') cmd = 'esc';
    if (cmd) { ev.preventDefault(); send('cmd', cmd); }
  });
  wc.on('context-menu', (ev, p) => {
    const items = [];
    if (p.linkURL) {
      items.push({ label: 'Open link in new tab', click: () => send('open-tab', p.linkURL) });
      items.push({ label: 'Copy link address', click: () => clipboard.writeText(p.linkURL) });
    }
    if (p.mediaType === 'image' && p.srcURL) {
      items.push({ label: 'Open image in new tab', click: () => send('open-tab', p.srcURL) });
      items.push({ label: 'Copy image address', click: () => clipboard.writeText(p.srcURL) });
    }
    if (p.selectionText) {
      items.push({ role: 'copy' });
      items.push({ label: 'Ask AI about selection', click: () => send('ask-ai', p.selectionText) });
    }
    if (p.isEditable) items.push({ role: 'cut' }, { role: 'paste' }, { role: 'selectAll' });
    if (items.length) items.push({ type: 'separator' });
    items.push({ label: 'Back', enabled: wc.canGoBack(), click: () => wc.goBack() },
      { label: 'Forward', enabled: wc.canGoForward(), click: () => wc.goForward() },
      { label: 'Reload', click: () => wc.reload() },
      { type: 'separator' },
      { label: 'Inspect', click: () => wc.inspectElement(p.x, p.y) });
    Menu.buildFromTemplate(items).popup({ window: win });
  });
});

// ---------- IPC: state ----------
ipcMain.handle('state:get', () => Object.assign({}, data, { aiKeys: undefined }));
ipcMain.on('state:set', (e, k, v) => {
  data[k] = v; persist();
  if (k === 'settings') applyProxy();
});
ipcMain.handle('paths', () => ({ webPreload: pathToFileURL(path.join(__dirname, 'preload-web.js')).href, version: app.getVersion() }));
// ---------- MET: Google Meet recordings ----------
const meetDir = () => { const d = path.join(app.getPath('userData'), 'meet'); fs.mkdirSync(d, { recursive: true }); return d; };
let meetCfg = null;
function mcfg() {
  if (!meetCfg) { try { meetCfg = JSON.parse(fs.readFileSync(path.join(meetDir(), 'config.json'), 'utf8')); } catch (e) { meetCfg = {}; } }
  return Object.assign({ auto: true, video: false, ok: false }, meetCfg);
}
const mIndex = () => { try { return JSON.parse(fs.readFileSync(path.join(meetDir(), 'index.json'), 'utf8')); } catch (e) { return []; } };
const mSave = a => { try { fs.writeFileSync(path.join(meetDir(), 'index.json'), JSON.stringify(a)); } catch (e) { } };
const meetOpen = new Set();
function meetHandle(s) {
  let o; try { o = JSON.parse(s); } catch (e) { return null; }
  const t = o.t, id = String(o.id || '').replace(/[^A-Za-z0-9_\-]/g, '');
  if (t === 'error') return 'error:' + String(o.m || 'Recording failed');
  if (!id) return null;
  if (t === 'start') {
    const ext = String(o.ext || 'webm').replace(/[^a-z0-9]/g, ''), file = id + '.' + ext;
    const a = mIndex(); a.push({ id, file, t: Date.now(), kind: o.kind === 'video' ? 'video' : 'audio', title: String(o.title || 'Meeting').slice(0, 120), dur: 0, live: true }); mSave(a);
    try { fs.writeFileSync(path.join(meetDir(), file), Buffer.alloc(0)); } catch (e) { }
    meetOpen.add(id); return 'start';
  }
  const a = mIndex(), m = a.find(x => x.id === id); if (!m) return null;
  if (t === 'chunk' && meetOpen.has(id)) { try { fs.appendFileSync(path.join(meetDir(), m.file), Buffer.from(String(o.d || ''), 'base64')); } catch (e) { } return null; }
  if (t === 'stop') { m.dur = o.dur | 0; m.live = false; meetOpen.delete(id); mSave(a); return 'stop'; }
  return null;
}
ipcMain.on('meet:cfg', e => { const c = mcfg(); e.returnValue = JSON.stringify({ auto: !!(c.auto && c.ok), video: !!c.video }); });
ipcMain.on('meet:js', e => { try { e.returnValue = fs.readFileSync(path.join(__dirname, 'lib', 'meet-rec.js'), 'utf8'); } catch (x) { e.returnValue = ''; } });
ipcMain.on('meet:msg', (e, s) => {
  let host = ''; try { host = new URL(e.sender.getURL()).hostname; } catch (x) { }
  if (host !== 'meet.google.com') return;
  const r = meetHandle(String(s)); if (!r) return;
  if (r === 'start') send('toast', 'Recording this call on your device');
  else if (r === 'stop') send('toast', 'Recording saved in MET');
  else if (r.startsWith('error:')) send('toast', r.slice(6));
  send('meet:changed');
});
ipcMain.handle('meet:list', () => {
  const a = mIndex(), recs = []; let live = null;
  for (let i = a.length - 1; i >= 0; i--) {
    const m = a[i], f = path.join(meetDir(), m.file);
    let st; try { st = fs.statSync(f); } catch (e) { continue; }
    if (m.live && meetOpen.has(m.id) && !live) live = { t: m.t, title: m.title };
    recs.push(Object.assign({}, m, { size: st.size, url: pathToFileURL(f).href }));
  }
  const c = mcfg(); return { recs, cfg: { auto: !!c.auto, video: !!c.video, ok: !!c.ok }, live };
});
ipcMain.handle('meet:set', (e, o) => {
  const c = mcfg(); ['auto', 'video', 'ok'].forEach(k => { if (typeof o[k] === 'boolean') c[k] = o[k]; });
  meetCfg = c; try { fs.writeFileSync(path.join(meetDir(), 'config.json'), JSON.stringify(c)); } catch (x) { } return true;
});
ipcMain.handle('meet:del', (e, id) => {
  const a = mIndex(), m = a.find(x => x.id === id); if (!m || meetOpen.has(id)) return false;
  try { fs.unlinkSync(path.join(meetDir(), m.file)); } catch (x) { } mSave(a.filter(x => x.id !== id)); return true;
});
ipcMain.handle('meet:show', (e, id) => { const m = mIndex().find(x => x.id === id); if (m) shell.showItemInFolder(path.join(meetDir(), m.file)); return true; });
ipcMain.handle('reader:js', () => { try { return fs.readFileSync(path.join(__dirname, 'lib', 'reader-extract.js'), 'utf8'); } catch (e) { return "''"; } });
ipcMain.handle('clip:url', () => { try { const s = clipboard.readText().trim(); return s.length < 600 && /^https?:\/\/\S+$/i.test(s) ? s : ''; } catch (e) { return ''; } });
// ---------- MUSIC: scan the music folder and read song tags ----------
const AUDIO_EXT = new Set(['.mp3', '.m4a', '.flac', '.ogg', '.opus', '.wav', '.aac', '.wma']);
let mm = null; try { mm = require('music-metadata'); } catch (e) { mm = null; }
let musicFiles = [];
const musicCfgPath = () => path.join(app.getPath('userData'), 'music.json');
const musicCachePath = () => path.join(app.getPath('userData'), 'music-cache.json');
function musicCfg() { try { return JSON.parse(fs.readFileSync(musicCfgPath(), 'utf8')); } catch (e) { return {}; } }
function walkMusic(dir, out, depth) {
  if (depth > 6 || out.length > 20000) return;
  let ents; try { ents = fs.readdirSync(dir, { withFileTypes: true }); } catch (e) { return; }
  for (const e of ents) {
    if (e.name.startsWith('.')) continue;
    const p = path.join(dir, e.name);
    if (e.isDirectory()) walkMusic(p, out, depth + 1); else if (AUDIO_EXT.has(path.extname(e.name).toLowerCase())) out.push(p);
  }
}
async function scanMusic() {
  const c = musicCfg(), dirs = c.folders && c.folders.length ? c.folders : [app.getPath('music')], files = [];
  dirs.forEach(d => walkMusic(d, files, 0));
  let old = {}; try { old = JSON.parse(fs.readFileSync(musicCachePath(), 'utf8')); } catch (e) { }
  const cache = {}, out = new Array(files.length); let i = 0;
  const work = async () => {
    while (i < files.length) {
      const k = i++, f = files[k]; let st; try { st = fs.statSync(f); } catch (e) { continue; }
      const key = f + '|' + st.mtimeMs; let m = old[key];
      if (!m) {
        m = { title: path.basename(f, path.extname(f)), artist: '', album: path.basename(path.dirname(f)), genre: '', dur: 0 };
        if (mm) {
          try {
            const md = await mm.parseFile(f, { duration: true, skipCovers: true }), cm = md.common;
            m = { title: cm.title || m.title, artist: cm.artist || '', album: cm.album || m.album, genre: (cm.genre && cm.genre[0]) || '', dur: Math.round((md.format.duration || 0) * 1000) };
          } catch (e) { }
        } else {
          const mt = /^(.+?)\s+-\s+(.+)$/.exec(m.title); if (mt) { m.artist = mt[1]; m.title = mt[2]; }
          m.genre = path.basename(path.dirname(f));
        }
      }
      cache[key] = m; out[k] = { f, m, added: Math.round(st.mtimeMs / 1000) };
    }
  };
  await Promise.all(Array.from({ length: 6 }, work));
  try { fs.writeFileSync(musicCachePath(), JSON.stringify(cache)); } catch (e) { }
  musicFiles = out.filter(Boolean);
}
ipcMain.handle('music:lib', async () => {
  await scanMusic();
  return { tracks: musicFiles.map((x, i) => [i + 1, x.m.title, x.m.artist, x.m.album, i + 1, x.m.dur, x.m.genre, x.added]), urls: musicFiles.map(x => pathToFileURL(x.f).href) };
});
ipcMain.handle('music:art', async (e, ids) => {
  const out = {};
  for (const id of ids || []) {
    const x = musicFiles[id - 1]; out[id] = ''; if (!x || !mm) continue;
    try {
      const md = await mm.parseFile(x.f, { skipCovers: false, duration: false }), pic = md.common.picture && md.common.picture[0];
      if (pic) { const img = nativeImage.createFromBuffer(Buffer.from(pic.data)); if (!img.isEmpty()) out[id] = 'data:image/jpeg;base64,' + img.resize({ width: 240 }).toJPEG(75).toString('base64'); }
    } catch (e2) { }
  }
  return out;
});
ipcMain.handle('music:folder', async () => {
  const r = await dialog.showOpenDialog(win, { properties: ['openDirectory', 'multiSelections'] });
  if (r.canceled || !r.filePaths.length) return false;
  const c = musicCfg(); c.folders = Array.from(new Set((c.folders || []).concat(r.filePaths)));
  try { fs.writeFileSync(musicCfgPath(), JSON.stringify(c)); } catch (e) { return false; }
  return true;
});
ipcMain.on('music:webjs', e => { try { e.returnValue = fs.readFileSync(path.join(__dirname, 'lib', 'music-web.js'), 'utf8'); } catch (x) { e.returnValue = ''; } });
ipcMain.on('adblock:enabled', e => { e.returnValue = adsOn(); });
ipcMain.on('adblock:js', e => { e.returnValue = ads.JS; });
ipcMain.on('theme:set', (e, t) => {
  const c = THEMES[t === true ? 1 : t === false ? 0 : (t | 0)] || THEMES[0];
  try { if (win) win.setTitleBarOverlay({ color: c.bg, symbolColor: c.fg }); } catch (err) { }
  if (win) win.setBackgroundColor(c.bg);
});
ipcMain.on('win:toggleFull', () => { if (win) win.setFullScreen(!win.isFullScreen()); });
ipcMain.handle('open-external', (e, url) => shell.openExternal(url));
ipcMain.handle('clear-data', async () => {
  for (const n of PARTS) { const s = session.fromPartition(n); await s.clearStorageData(); await s.clearCache(); }
  return true;
});

// ---------- IPC: pictures ----------
const IMG_FILTERS = [{ name: 'Images', extensions: ['jpg', 'jpeg', 'png', 'webp', 'gif', 'bmp'] }];
function saveImage(src, name, maxW) {
  let img = nativeImage.createFromPath(src);
  if (img.isEmpty()) return null;
  if (img.getSize().width > maxW) img = img.resize({ width: maxW, quality: 'best' });
  const dir = path.join(app.getPath('userData'), 'img');
  fs.mkdirSync(dir, { recursive: true });
  const out = path.join(dir, name + '-' + Date.now() + '-' + Math.random().toString(36).slice(2, 6) + '.jpg');
  fs.writeFileSync(out, img.toJPEG(90));
  return pathToFileURL(out).href;
}
ipcMain.handle('img:pick', async (e, name, maxW) => {
  const r = await dialog.showOpenDialog(win, { properties: ['openFile'], filters: IMG_FILTERS });
  if (r.canceled || !r.filePaths[0]) return null;
  return saveImage(r.filePaths[0], name, maxW);
});
ipcMain.handle('img:pickMany', async (e, name, maxW) => {
  const r = await dialog.showOpenDialog(win, { properties: ['openFile', 'multiSelections'], filters: IMG_FILTERS });
  if (r.canceled) return [];
  return r.filePaths.slice(0, 12).map(p => saveImage(p, name, maxW)).filter(Boolean);
});
ipcMain.handle('img:fromBuffer', (e, buf, name, maxW) => {
  try {
    let img = nativeImage.createFromBuffer(Buffer.from(buf));
    if (img.isEmpty()) return null;
    if (img.getSize().width > maxW) img = img.resize({ width: maxW, quality: 'best' });
    const dir = path.join(app.getPath('userData'), 'img'); fs.mkdirSync(dir, { recursive: true });
    const out = path.join(dir, name + '-' + Date.now() + '-' + Math.random().toString(36).slice(2, 6) + '.jpg');
    fs.writeFileSync(out, img.toJPEG(90)); return pathToFileURL(out).href;
  } catch (err) { return null; }
});
ipcMain.handle('img:fromPaths', (e, paths, name, maxW) =>
  (paths || []).filter(p => /\.(jpe?g|png|webp|gif|bmp)$/i.test(p)).slice(0, 12).map(p => saveImage(p, name, maxW)).filter(Boolean));

// ---------- IPC: AI ----------
const PROV = {
  openai: 'https://api.openai.com/v1/chat/completions',
  anthropic: 'https://api.anthropic.com/v1/messages',
  gemini: 'https://generativelanguage.googleapis.com/v1beta/models/',
  xai: 'https://api.x.ai/v1/chat/completions',
  pplx: 'https://api.perplexity.ai/chat/completions'
};
function getKey(id) {
  const v = (data.aiKeys || {})[id];
  if (!v) return '';
  try { return v.startsWith('p:') ? v.slice(2) : safeStorage.decryptString(Buffer.from(v, 'base64')); } catch (e) { return ''; }
}
ipcMain.handle('ai:hasKey', (e, id) => !!getKey(id));
ipcMain.handle('ai:setKey', (e, id, key) => {
  data.aiKeys = data.aiKeys || {};
  if (!key) delete data.aiKeys[id];
  else data.aiKeys[id] = safeStorage.isEncryptionAvailable() ? safeStorage.encryptString(key).toString('base64') : 'p:' + key;
  persist(); return true;
});
ipcMain.handle('ai:ask', async (e, id, model, hist) => {
  const key = getKey(id);
  if (!key) throw new Error('No API key set');
  const sys = 'You are Storm AI, a concise assistant built into a web browser. Answer clearly in plain text; avoid heavy markdown.';
  let url = PROV[id]; const headers = { 'Content-Type': 'application/json' }; let body;
  if (id === 'anthropic') {
    headers['x-api-key'] = key; headers['anthropic-version'] = '2023-06-01';
    body = { model, max_tokens: 1500, system: sys, messages: hist.map(h => ({ role: h.role, content: h.text })) };
  } else if (id === 'gemini') {
    url += model + ':generateContent'; headers['x-goog-api-key'] = key;
    body = { systemInstruction: { parts: [{ text: sys }] }, contents: hist.map(h => ({ role: h.role === 'assistant' ? 'model' : 'user', parts: [{ text: h.text }] })) };
  } else {
    headers.Authorization = 'Bearer ' + key;
    body = { model, messages: [{ role: 'system', content: sys }, ...hist.map(h => ({ role: h.role, content: h.text }))] };
  }
  const r = await fetch(url, { method: 'POST', headers, body: JSON.stringify(body) });
  const raw = await r.text(); let j = null;
  try { j = JSON.parse(raw); } catch (err) { }
  if (!r.ok) {
    const er = j && j.error;
    throw new Error((er && er.message) || (typeof er === 'string' ? er : '') || raw.slice(0, 200) || 'HTTP ' + r.status);
  }
  let out = '';
  if (id === 'anthropic') out = (j.content || []).filter(b => b.type === 'text').map(b => b.text).join('');
  else if (id === 'gemini') out = ((((j.candidates || [])[0] || {}).content || {}).parts || []).map(p => p.text || '').join('');
  else {
    out = (((j.choices || [])[0] || {}).message || {}).content || '';
    if (Array.isArray(j.citations) && j.citations.length) out += '\n\nSources:\n' + j.citations.slice(0, 6).map((c, i) => (i + 1) + '. ' + c).join('\n');
  }
  return out.trim() || '(empty reply)';
});

// ---------- IPC: updates ----------
ipcMain.handle('update:check', async () => {
  const r = await fetch('https://api.github.com/repos/' + REPO + '/releases/latest', { headers: { 'User-Agent': 'Storm-Browser', Accept: 'application/vnd.github+json' } });
  if (!r.ok) throw new Error('HTTP ' + r.status);
  const j = await r.json();
  const asset = (j.assets || []).find(a => /\.exe$/i.test(a.name));
  return { tag: j.tag_name, notes: j.body || '', url: asset ? asset.browser_download_url : null, current: app.getVersion() };
});
ipcMain.handle('update:install', async (e, url) => {
  const dest = path.join(app.getPath('temp'), 'Storm-Update.exe');
  const r = await fetch(url, { redirect: 'follow', headers: { 'User-Agent': 'Storm-Browser' } });
  if (!r.ok) throw new Error('Download failed (' + r.status + ')');
  const total = Number(r.headers.get('content-length')) || 0;
  const out = fs.createWriteStream(dest); const reader = r.body.getReader(); let got = 0, last = -1;
  for (;;) {
    const { done, value } = await reader.read();
    if (done) break;
    out.write(Buffer.from(value)); got += value.length;
    if (total) { const pc = Math.floor(got * 100 / total); if (pc !== last) { last = pc; send('update-progress', pc); } }
  }
  await new Promise(res => out.end(res));
  if (got < 1e6) throw new Error('Bad download');
  spawn(dest, [], { detached: true, stdio: 'ignore' }).unref();
  setTimeout(() => app.quit(), 400);
  return true;
});

// ---------- app ----------
if (!app.requestSingleInstanceLock()) { app.quit(); }
else {
  app.on('second-instance', (e, argv) => {
    if (win) { if (win.isMinimized()) win.restore(); win.focus(); }
    const u = argv.find(a => /^https?:\/\//i.test(a)); if (u) send('open-tab', u);
  });
  app.setAppUserModelId('com.storm.browser.desktop');
  app.whenReady().then(async () => {
    loadData(); blocked = data.blockedTotal || 0;
    PARTS.forEach(setupSession);
    await applyProxy();
    createWindow();
    const u = process.argv.find(a => /^https?:\/\//i.test(a));
    if (u) win.webContents.once('did-finish-load', () => send('open-tab', u));
    setInterval(() => {
      if (blocked !== lastSent) { lastSent = blocked; send('blocked', blocked); data.blockedTotal = blocked; if (blocked % 25 === 0) persist(); }
    }, 1000);
  });
  app.on('before-quit', () => { data.blockedTotal = blocked; try { fs.writeFileSync(dataFile(), JSON.stringify(data)); } catch (e) { } });
  app.on('window-all-closed', () => app.quit());
}
