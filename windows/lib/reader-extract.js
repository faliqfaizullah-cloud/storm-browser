(function () {
  try {
    var BAD = /(comment|share|social|related|promo|advert|sponsor|newsletter|subscribe|cookie|footer|sidebar|breadcrumb|popup|modal|toolbar|recommend|trending)/i;
    var GOOD = /(article|content|post|story|entry|main|body|text)/i;
    var score = new Map(), best = null, bs = 0;
    Array.prototype.forEach.call(document.querySelectorAll('p'), function (p) {
      var t = (p.innerText || '').trim(); if (t.length < 50) return;
      var pr = p.parentElement; if (!pr) return;
      var s = Math.min(t.length, 300) + t.split(',').length * 3;
      score.set(pr, (score.get(pr) || 0) + s);
      var gp = pr.parentElement; if (gp) score.set(gp, (score.get(gp) || 0) + s / 2);
    });
    score.forEach(function (v, el) {
      var ln = 0; Array.prototype.forEach.call(el.querySelectorAll('a'), function (a) { ln += (a.innerText || '').length; });
      var tl = (el.innerText || '').length || 1; v = v * (1 - Math.min(0.9, ln / tl));
      if (v > bs) { bs = v; best = el; }
    });
    if (!best || bs < 120) return '';
    function bad(el) {
      for (var e = el; e && e !== best && e !== document.body; e = e.parentElement) {
        var tag = e.tagName; if (tag === 'NAV' || tag === 'ASIDE' || tag === 'FOOTER' || tag === 'FORM' || tag === 'BUTTON') return true;
        var c = (typeof e.className === 'string' ? e.className : '') + ' ' + (e.id || '');
        if (BAD.test(c) && !GOOD.test(c)) return true;
      }
      return false;
    }
    var out = [], last = '', imgs = 0;
    Array.prototype.forEach.call(best.querySelectorAll('h1,h2,h3,h4,p,li,blockquote,pre,img'), function (el) {
      if (bad(el)) return;
      var tg = el.tagName.toLowerCase();
      if (tg === 'h1') return;
      if (tg === 'img') {
        var src = el.currentSrc || el.src;
        if (src && /^https?:/.test(src) && (el.naturalWidth || 0) >= 240 && imgs < 12) { imgs++; out.push({ t: 'img', x: src }); }
        return;
      }
      var t = tg === 'pre' ? (el.innerText || '').trim() : (el.innerText || el.textContent || '').replace(/\s+/g, ' ').trim();
      if (!t || t === last) return;
      if (tg === 'p' && t.length < 25) return;
      if (tg === 'li' && t.length < 8) return;
      if (tg === 'blockquote' && el.querySelector('p')) return;
      last = t; out.push({ t: tg, x: t.slice(0, 4000) });
    });
    if (out.filter(function (b) { return b.t !== 'img'; }).length < 2) return '';
    function meta(n) { var m = document.querySelector('meta[property="' + n + '"],meta[name="' + n + '"]'); return m ? (m.content || '') : ''; }
    var h1 = document.querySelector('h1');
    var title = meta('og:title') || (h1 && h1.innerText) || document.title || 'Article';
    return JSON.stringify({ title: title.trim().slice(0, 200), site: location.hostname.replace(/^www\./, ''), url: location.href, by: meta('author').slice(0, 80), ts: Date.now(), blocks: out.slice(0, 400) });
  } catch (e) { return ''; }
})()
