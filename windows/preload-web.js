'use strict';
// Runs inside every page (webview) before the page's own scripts: ad / tracker cosmetic blocking + YouTube ad removal.
const { webFrame, ipcRenderer } = require('electron');
try {
  if (ipcRenderer.sendSync('adblock:enabled')) webFrame.executeJavaScript(ipcRenderer.sendSync('adblock:js'));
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
