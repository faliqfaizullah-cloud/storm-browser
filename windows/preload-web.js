'use strict';
// Runs inside every page (webview) before the page's own scripts: ad / tracker cosmetic blocking + YouTube ad removal.
const { webFrame, ipcRenderer } = require('electron');
try {
  if (ipcRenderer.sendSync('adblock:enabled')) webFrame.executeJavaScript(ipcRenderer.sendSync('adblock:js'));
} catch (e) { }
// look like a normal Chrome to sign-in pages
try {
  webFrame.executeJavaScript('(function(){try{var u=navigator.userAgentData;if(!u)return;var m=(/Chrome\\/(\\d+)/.exec(navigator.userAgent)||[])[1]||"126";var b=[{brand:"Chromium",version:m},{brand:"Google Chrome",version:m},{brand:"Not.A/Brand",version:"99"}];var P=Object.getPrototypeOf(u);Object.defineProperty(P,"brands",{configurable:true,get:function(){return b}});var o=P.getHighEntropyValues;P.getHighEntropyValues=function(h){return o.call(this,h).then(function(v){if(v.brands)v.brands=b;if(v.fullVersionList)v.fullVersionList=b.map(function(x){return{brand:x.brand,version:m+".0.0.0"}});return v})}}catch(e){}})();');
} catch (e) { }
// Music: lets the Music screen see and control media playing in this tab
try {
  if (window.top === window) {
    webFrame.executeJavaScript(ipcRenderer.sendSync('music:webjs'));
    window.addEventListener('message', ev => { if (ev.source === window && ev.data && typeof ev.data.__stormWebMsg === 'string') ipcRenderer.sendToHost('storm-web', ev.data.__stormWebMsg); });
  }
} catch (e) { }
// Google Meet: call recorder (MET)
try {
  if (location.hostname === 'meet.google.com') {
    webFrame.executeJavaScript('window.__stormMeetCfg=' + ipcRenderer.sendSync('meet:cfg') + ';' + ipcRenderer.sendSync('meet:js'));
    window.addEventListener('message', ev => { if (ev.source === window && ev.data && typeof ev.data.__stormMeet === 'string') ipcRenderer.send('meet:msg', ev.data.__stormMeet); });
  }
} catch (e) { }
