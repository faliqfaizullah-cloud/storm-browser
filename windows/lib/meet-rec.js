// Storm MET: records Google Meet calls on this device (audio, optionally a picture of the call).
// Injected at document start on meet.google.com only. Nothing leaves the device.
(function () {
  'use strict';
  if (location.hostname !== 'meet.google.com' || window.__stormRec) return;
  window.__stormRec = 1;
  const cfg = () => window.__stormMeetCfg || { auto: false, video: false };
  const send = o => {
    const s = JSON.stringify(o);
    try {
      if (window.StormMeet && window.StormMeet.postMessage) window.StormMeet.postMessage(s);
      else if (window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.StormMeet) window.webkit.messageHandlers.StormMeet.postMessage(s);
      else window.postMessage({ __stormMeet: s }, '*');
    } catch (e) { }
  };
  const S = { ctx: null, dest: null, rec: null, id: null, t0: 0, q: Promise.resolve(), timer: null, manualStop: false, grace: 0 };
  const srcs = new Map(), localAudio = new Set(), remoteAudio = new Set(), pcs = new Set();
  const inMeeting = () => /^\/[a-z]{3}-[a-z]{4}-[a-z]{3}(\/|$)/.test(location.pathname) || /^\/lookup\//.test(location.pathname);
  const two = n => (n < 10 ? '0' : '') + n;
  const stamp = () => { const d = new Date(); return d.getFullYear() + '-' + two(d.getMonth() + 1) + '-' + two(d.getDate()) + '_' + two(d.getHours()) + two(d.getMinutes()) + two(d.getSeconds()); };
  const b64 = blob => new Promise(res => { const r = new FileReader(); r.onload = () => res(String(r.result).split(',')[1] || ''); r.onerror = () => res(''); r.readAsDataURL(blob); });

  function addAudio(track) {
    if (!S.ctx || srcs.has(track.id)) return;
    try {
      const src = S.ctx.createMediaStreamSource(new MediaStream([track])); src.connect(S.dest); srcs.set(track.id, src);
      track.addEventListener('ended', () => { try { src.disconnect(); } catch (e) { } srcs.delete(track.id); });
    } catch (e) { }
  }
  function pictureStream() {
    const cv = document.createElement('canvas'); cv.width = 960; cv.height = 540; const g = cv.getContext('2d');
    S.timer = setInterval(() => {
      const W = innerWidth || 1, H = innerHeight || 1, k = Math.min(cv.width / W, cv.height / H), ox = (cv.width - W * k) / 2, oy = (cv.height - H * k) / 2;
      g.fillStyle = '#111'; g.fillRect(0, 0, cv.width, cv.height);
      document.querySelectorAll('video').forEach(v => {
        if (v.readyState < 2 || !v.videoWidth) return;
        const r = v.getBoundingClientRect(); if (r.width < 20 || r.height < 20 || r.bottom < 0 || r.top > H || r.right < 0 || r.left > W) return;
        const s = Math.min(r.width / v.videoWidth, r.height / v.videoHeight), w = v.videoWidth * s, h = v.videoHeight * s;
        try { g.drawImage(v, ox + (r.left + (r.width - w) / 2) * k, oy + (r.top + (r.height - h) / 2) * k, w * k, h * k); } catch (e) { }
      });
    }, 100);
    return cv.captureStream ? cv.captureStream(10) : null;
  }
  function start() {
    if (S.rec) return;
    const AC = window.AudioContext || window.webkitAudioContext;
    if (!AC || !window.MediaRecorder) { send({ t: 'error', m: 'Recording is not supported on this device' }); return; }
    S.ctx = new AC(); try { S.ctx.resume(); } catch (e) { }
    S.dest = S.ctx.createMediaStreamDestination(); srcs.clear();
    localAudio.forEach(addAudio); remoteAudio.forEach(addAudio);
    let stream = S.dest.stream, kind = 'audio';
    if (cfg().video) { const v = pictureStream(); if (v && v.getVideoTracks().length) { stream = new MediaStream(v.getVideoTracks().concat(S.dest.stream.getAudioTracks())); kind = 'video'; } }
    const list = kind === 'video' ? ['video/webm;codecs=vp8,opus', 'video/webm', 'video/mp4'] : ['audio/webm;codecs=opus', 'audio/webm', 'audio/mp4'];
    const mime = list.find(m => MediaRecorder.isTypeSupported(m));
    if (!mime) { send({ t: 'error', m: 'No supported recording format' }); cleanup(); return; }
    const ext = mime.indexOf('mp4') >= 0 ? (kind === 'video' ? 'mp4' : 'm4a') : 'webm';
    S.id = 'Meet-' + stamp(); S.t0 = Date.now();
    try { S.rec = new MediaRecorder(stream, { mimeType: mime, audioBitsPerSecond: 64000, videoBitsPerSecond: 900000 }); } catch (e) { send({ t: 'error', m: 'Could not start recording' }); cleanup(); return; }
    const id = S.id, t0 = S.t0;
    S.rec.ondataavailable = e => { if (e.data && e.data.size) S.q = S.q.then(() => b64(e.data)).then(d => { if (d) send({ t: 'chunk', id, d }); }); };
    S.rec.onstop = () => { S.q = S.q.then(() => send({ t: 'stop', id, dur: Math.round((Date.now() - t0) / 1000) })); cleanup(); };
    send({ t: 'start', id, kind, ext, mime, title: (document.title || 'Meeting').replace(/\s*[-–|]\s*Google Meet.*$/i, '').replace(/^Meet\s*[-–]\s*/i, '').trim() || 'Meeting' });
    S.rec.start(4000); S.manualStop = false; paint();
  }
  function cleanup() {
    clearInterval(S.timer); S.timer = null;
    try { if (S.ctx) S.ctx.close(); } catch (e) { }
    S.ctx = null; S.dest = null; S.rec = null; srcs.clear(); paint();
  }
  function stop(manual) { if (manual) S.manualStop = true; if (S.rec && S.rec.state !== 'inactive') { try { S.rec.stop(); } catch (e) { cleanup(); } } }
  window.__stormRecStop = () => stop(true);
  function maybe() {
    if (cfg().auto && !S.rec && !S.manualStop && inMeeting() && Array.from(pcs).some(pc => pc.connectionState === 'connected')) start();
  }

  // hooks: microphone + incoming call audio
  const md = navigator.mediaDevices;
  if (md && md.getUserMedia) {
    const og = md.getUserMedia.bind(md);
    md.getUserMedia = async function (c) {
      const s = await og(c);
      try { s.getAudioTracks().forEach(t => { localAudio.add(t); t.addEventListener('ended', () => localAudio.delete(t)); if (S.rec) addAudio(t); }); } catch (e) { }
      return s;
    };
  }
  function hook(pc) {
    pcs.add(pc);
    pc.addEventListener('track', ev => {
      const tr = ev.track;
      if (tr && tr.kind === 'audio') { remoteAudio.add(tr); tr.addEventListener('ended', () => remoteAudio.delete(tr)); if (S.rec) addAudio(tr); }
      maybe();
    });
    pc.addEventListener('connectionstatechange', maybe);
  }
  ['RTCPeerConnection', 'webkitRTCPeerConnection'].forEach(n => {
    const O = window[n]; if (!O) return;
    window[n] = new Proxy(O, { construct(t, a, nt) { const pc = Reflect.construct(t, a, nt); try { hook(pc); } catch (e) { } return pc; } });
  });

  // watchdog: stop when the call ends or the page goes away
  setInterval(() => {
    if (!S.rec) { maybe(); return; }
    const live = Array.from(pcs).some(pc => pc.connectionState !== 'closed' && pc.connectionState !== 'failed');
    if (!live || !inMeeting()) { if (++S.grace >= 3) { S.grace = 0; stop(false); } } else S.grace = 0;
  }, 3000);
  window.addEventListener('pagehide', () => stop(false));
  document.addEventListener('click', () => { if (S.ctx && S.ctx.state === 'suspended') S.ctx.resume(); }, true);

  // visible recording badge (everyone on this device can see when recording is on)
  let badge = null;
  function paint() {
    if (!document.documentElement) return;
    if (!badge) {
      badge = document.createElement('div');
      badge.style.cssText = 'position:fixed;top:8px;left:50%;transform:translateX(-50%);z-index:2147483647;padding:5px 12px;border-radius:14px;font:700 12px/1.2 sans-serif;color:#fff;cursor:pointer;user-select:none;box-shadow:0 1px 6px rgba(0,0,0,.4)';
      badge.addEventListener('click', e => { e.stopPropagation(); if (S.rec) stop(true); else { S.manualStop = false; start(); } });
      (document.body || document.documentElement).appendChild(badge);
    }
    if (!inMeeting()) { badge.style.display = 'none'; return; }
    badge.style.display = 'block';
    if (S.rec) { const s = Math.floor((Date.now() - S.t0) / 1000); badge.style.background = '#d11'; badge.textContent = '● REC ' + two(Math.floor(s / 60)) + ':' + two(s % 60) + ' · tap to stop'; }
    else { badge.style.background = 'rgba(30,30,30,.82)'; badge.textContent = '○ Not recording · tap to record'; }
  }
  setInterval(paint, 1000);
})();
