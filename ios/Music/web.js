// Storm Music: lets the Music screen see and control audio/video playing in a browser tab (YouTube, Spotify web, SoundCloud...).
(function () {
  'use strict';
  if (window.top !== window || window.__stormWeb) return;
  var handlers = {}, meta = null, last = '';
  try {
    var MS = window.MediaSession && window.MediaSession.prototype;
    if (MS) {
      var oh = MS.setActionHandler;
      MS.setActionHandler = function (a, h) { handlers[a] = h; return oh.apply(this, arguments); };
      var d = Object.getOwnPropertyDescriptor(MS, 'metadata');
      if (d && d.set) Object.defineProperty(MS, 'metadata', { configurable: true, enumerable: d.enumerable, get: function () { return d.get.call(this); }, set: function (v) { meta = v; return d.set.call(this, v); } });
    }
  } catch (e) { }
  function media() {
    var l = document.querySelectorAll('video,audio'), best = null;
    for (var i = 0; i < l.length; i++) {
      var m = l[i]; if (!m.currentSrc && !m.src && !m.srcObject) continue;
      var dur = m.duration; if (isFinite(dur) && dur < 20 && m.loop) continue;
      if (!m.paused && !m.ended) return m;
      if (m.currentTime > 0 && (!best || (isFinite(dur) && dur > (best.duration || 0)))) best = m;
    }
    return best;
  }
  function art() {
    try { var a = meta && meta.artwork; if (a && a.length) { var b = a[a.length - 1]; for (var i = 0; i < a.length; i++) { var s = parseInt(String(a[i].sizes || '0').split('x')[0], 10) || 0; var bs = parseInt(String(b.sizes || '0').split('x')[0], 10) || 0; if (s >= bs) b = a[i]; } return b.src || ''; } } catch (e) { }
    return '';
  }
  function info() {
    var m = media(); if (!m) return null;
    var t = meta && meta.title ? meta.title : document.title.replace(/\s*[-|]\s*(YouTube|Spotify|SoundCloud).*$/i, '');
    return { title: String(t || '').slice(0, 160), artist: String(meta && meta.artist || '').slice(0, 120), art: art(), playing: !m.paused && !m.ended, pos: m.currentTime || 0, dur: isFinite(m.duration) ? m.duration : 0, host: location.hostname };
  }
  function send(s) {
    try {
      if (window.StormWeb && window.StormWeb.postMessage) window.StormWeb.postMessage(s);
      else if (window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.StormWeb) window.webkit.messageHandlers.StormWeb.postMessage(s);
      else window.postMessage({ __stormWebMsg: s }, '*');
    } catch (e) { }
  }
  function post() {
    try {
      var i = info(), s = i ? JSON.stringify(i) : 'null';
      if (i || s !== last) { last = s; send(s); }
    } catch (e) { }
  }
  setInterval(post, 1000);
  function click(sel) { var e = document.querySelector(sel); if (e) { e.click(); return true; } return false; }
  window.__stormWeb = {
    cmd: function (c, v) {
      var m = media();
      try {
        switch (c) {
          case 'toggle': if (m) { if (m.paused) m.play(); else m.pause(); } break;
          case 'play': if (m) m.play(); break;
          case 'pause': if (m) m.pause(); break;
          case 'next':
            if (handlers.nexttrack) { handlers.nexttrack({ action: 'nexttrack' }); break; }
            if (click('.ytp-next-button,.next-button,.skipControl__next,[data-testid="control-button-skip-forward"],button[aria-label="Next"],button[title="Next"]')) break;
            if (m && isFinite(m.duration)) m.currentTime = Math.max(0, m.duration - 0.2); break;
          case 'prev':
            if (handlers.previoustrack) { handlers.previoustrack({ action: 'previoustrack' }); break; }
            if (click('.previous-button,.skipControl__previous,[data-testid="control-button-skip-back"],button[aria-label="Previous"],button[title="Previous"]')) break;
            if (m) m.currentTime = 0; break;
          case 'f10': if (m) m.currentTime = Math.min((m.duration || 1e9), m.currentTime + 10); break;
          case 'b10': if (m) m.currentTime = Math.max(0, m.currentTime - 10); break;
          case 'seek': if (m && isFinite(v)) m.currentTime = v; break;
          case 'seek0': if (m) m.currentTime = 0; break;
          case 'rate': if (m && isFinite(v) && v > 0) m.playbackRate = v; break;
        }
      } catch (e) { }
      post();
    }
  };
})();
