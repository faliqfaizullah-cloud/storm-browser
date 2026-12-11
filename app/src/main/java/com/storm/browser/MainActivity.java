package com.storm.browser;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RenderEffect;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.provider.Settings;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.style.URLSpan;
import android.text.util.Linkify;
import android.util.Patterns;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.URLUtil;
import android.webkit.WebChromeClient;
import android.webkit.PermissionRequest;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.core.content.FileProvider;
import com.wireguard.android.backend.GoBackend;
import com.wireguard.android.backend.Tunnel;
import com.wireguard.config.Config;
import androidx.webkit.ScriptHandler;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.security.MessageDigest;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import androidx.core.content.ContextCompat;
import androidx.webkit.WebSettingsCompat;
import java.util.List;
import java.text.SimpleDateFormat;
import java.security.KeyStore;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class MainActivity extends Activity {
    static final int ORANGE = 0xFFFF5500, LIME = 0xFFC8F23C, BLUE = 0xFF4A4DFF, DARKTXT = 0xFF111111,
        WHITE = 0xFFFFFFFF, PINK = 0xFFFF4FA3, PURPLE = 0xFF8E6BFF, YELLOW = 0xFFFFC928;
    static final int[] NCOL = {LIME, YELLOW, ORANGE, BLUE, PINK, WHITE};
    static final int[] ACC = {ORANGE, BLUE, LIME, PINK, PURPLE, YELLOW};
    static final String DESKTOP_UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
    static final String[][] ENGINES = {
        {"DuckDuckGo", "https://duckduckgo.com/?q="}, {"Google", "https://www.google.com/search?q="},
        {"Brave", "https://search.brave.com/search?q="}, {"Bing", "https://www.bing.com/search?q="}};
    static final String[] ADS = {"doubleclick.net", "googlesyndication.com", "googleadservices.com", "googletagservices.com", "adservice.google.com",
        "2mdn.net", "google-analytics.com", "googletagmanager.com", "adtrafficquality.google", "fundingchoicesmessages.google.com",
        "moatads.com", "adnxs.com", "adsrvr.org", "criteo.com", "criteo.net", "taboola.com", "outbrain.com", "scorecardresearch.com",
        "quantserve.com", "quantcount.com", "rubiconproject.com", "pubmatic.com", "openx.net", "casalemedia.com", "smartadserver.com",
        "amazon-adsystem.com", "advertising.com", "adform.net", "bidswitch.net", "contextweb.com", "lijit.com", "sovrn.com",
        "indexww.com", "yieldmo.com", "teads.tv", "sharethrough.com", "33across.com", "media.net", "revcontent.com", "mgid.com",
        "zedo.com", "adcolony.com", "applovin.com", "unityads.unity3d.com", "mopub.com", "inmobi.com", "vungle.com", "chartboost.com",
        "ironsrc.com", "popads.net", "propellerads.com", "exoclick.com", "juicyads.com", "trafficjunky.com", "adsterra.com",
        "clickadu.com", "onclickads.net", "adskeeper.com", "hotjar.com", "mixpanel.com", "ads.youtube.com", "ads.tiktok.com",
        "analytics.tiktok.com", "ads.twitter.com", "static.ads-twitter.com", "analytics.twitter.com", "ads.linkedin.com",
        "px.ads.linkedin.com", "snap.licdn.com", "ads.pinterest.com", "ct.pinterest.com", "an.facebook.com", "pixel.facebook.com",
        "adsafeprotected.com", "doubleverify.com", "serving-sys.com", "flashtalking.com", "innovid.com", "spotxchange.com",
        "springserve.com", "tremorhub.com", "tapad.com", "bluekai.com", "krxd.net", "demdex.net", "rlcdn.com", "agkn.com",
        "adition.com", "adroll.com", "bat.bing.com", "clarity.ms", "an.yandex.ru", "everesttech.net", "mathtag.com", "w55c.net",
        "bttrack.com", "bidr.io", "adgrx.com", "sitescout.com", "stickyadstv.com", "freewheel.tv", "fwmrm.net", "btloader.com",
        "pubmine.com", "ezoic.net", "adsymptotic.com", "smaato.net", "admob.com", "rfihub.com", "turn.com", "yieldlab.net"};
    static final String[] PATS = {"/pagead/", "/adsbygoogle", "/api/stats/ads", "/ptracking", "/pcs/activeview", "/gampad/ads", "/get_midroll_", "adformat=",
        "/doubleclick/", "googleads.", "pubads.", "/prebid", "/adview?", "/adserver/", "/adserve", "/ad-delivery", "/advertising/",
        "/adframe", "/adsense/", "/ads/ga-audiences", "/ad_status.js", "/ads.js", "/adblock.js"};
    static final HashSet<String> ADSET = new HashSet<>();
    static { for (String h : ADS) ADSET.add(h); }
    static final String ADS_CSS = "ins.adsbygoogle,.adsbygoogle,[id^=\"google_ads_\"],[id^=\"div-gpt-ad\"],[id*=\"google_ads_iframe\"],iframe[src*=\"doubleclick.net\"],iframe[src*=\"googlesyndication.com\"],iframe[id^=\"aswift\"],[class*=\"ad-slot\"],[class*=\"adslot\"],[class*=\"ad-banner\"],[class*=\"adbanner\"],[class*=\"ad-container\"],[class*=\"ads-container\"],[class*=\"advert\"],[id*=\"advert\"],[id^=\"ad-\"],[id^=\"ads-\"],[class^=\"ad-\"],[class^=\"ads-\"],a[href*=\"doubleclick.net\"],ytd-ad-slot-renderer,ytd-in-feed-ad-layout-renderer,ytd-display-ad-renderer,ytd-promoted-sparkles-web-renderer,ytd-promoted-video-renderer,ytd-banner-promo-renderer,ytd-statement-banner-renderer,ytd-video-masthead-ad-v3-renderer,ytd-primetime-promo-renderer,#masthead-ad,#player-ads,.video-ads,.ytp-ad-module,.ytp-ad-overlay-container,.ytp-ad-image-overlay,.ytp-ad-player-overlay,ytm-promoted-sparkles-web-renderer,ytm-promoted-video-renderer,ytm-companion-ad-renderer,ytm-ad-slot-renderer,ytm-in-feed-ad-layout-renderer,ytm-display-ad-renderer,ad-slot-renderer,ytm-statement-banner-renderer,ytm-mealbar-promo-renderer,.ytm-ad-slot{display:none!important;}";
    static final String ADS_JS = "(function(){if(window.__stormAds)return;window.__stormAds=1;"
        + "var css=" + JSONObject.quote(ADS_CSS) + ";"
        + "function put(){var r=document.head||document.documentElement;if(!r){setTimeout(put,10);return;}var s=document.createElement('style');s.textContent=css;r.appendChild(s);}put();"
        + "if(!/(^|\\.)youtube(-nocookie)?\\.com$/.test(location.hostname))return;"
        + "function strip(o){if(!o||typeof o!=='object')return o;['adPlacements','playerAds','adSlots'].forEach(function(k){if(k in o){try{delete o[k];}catch(e){o[k]=[];}}});return o;}"
        + "var jp=JSON.parse;JSON.parse=function(){var r=jp.apply(this,arguments);try{strip(r);if(r&&r.playerResponse)strip(r.playerResponse);}catch(e){}return r;};"
        + "try{var rj=Response.prototype.json;Response.prototype.json=function(){return rj.apply(this,arguments).then(function(d){try{strip(d);if(d&&d.playerResponse)strip(d.playerResponse);}catch(e){}return d;});};}catch(e){}"
        + "try{var ipr;Object.defineProperty(window,'ytInitialPlayerResponse',{configurable:true,get:function(){return ipr;},set:function(v){try{strip(v);}catch(e){}ipr=v;}});}catch(e){}"
        + "setInterval(function(){try{var p=document.querySelector('.html5-video-player');var ad=p&&p.classList.contains('ad-showing');var v=document.querySelector('video.html5-main-video')||document.querySelector('video');"
        + "if(ad&&v){if(!v.__sa){v.__sa=1;v.__m=v.muted;v.__r=v.playbackRate;}v.muted=true;if(isFinite(v.duration)&&v.duration>0&&v.currentTime<v.duration-0.1)v.currentTime=v.duration;try{v.playbackRate=16;}catch(e){}"
        + "var b=document.querySelector('.ytp-ad-skip-button,.ytp-ad-skip-button-modern,.ytp-skip-ad-button');if(b)b.click();}"
        + "else if(v&&v.__sa){v.__sa=0;v.muted=v.__m;try{v.playbackRate=v.__r||1;}catch(e){}}"
        + "var c=document.querySelector('.ytp-ad-overlay-close-button');if(c)c.click();}catch(e){}},250);"
        + "})();";
    static final String[][] QUICK = {
        {"Google", "https://www.google.com"}, {"YouTube", "https://m.youtube.com"},
        {"Wikipedia", "https://en.m.wikipedia.org"}, {"GitHub", "https://github.com"},
        {"Brave", "https://search.brave.com"}, {"Reddit", "https://www.reddit.com"}};

    static class Tab {
        boolean min; float bx = -1, by; int wi = -1; ScriptHandler adHandle; WebView web; String title = "New tab", url = ""; boolean priv, desktop; Bitmap thumb; String mp; long mpAt; Tab opener;
    }

    static final String MEDIA_JS = "(function(){if(window.__stormMedia)return;window.__stormMedia=1;"
        + "function rep(){var m=document.querySelectorAll('video,audio'),p=false;for(var i=0;i<m.length;i++){if(!m[i].paused&&!m[i].ended&&m[i].readyState>2)p=true;}try{StormMedia.state(p,document.title);}catch(e){}}"
        + "['play','playing','pause','ended','emptied'].forEach(function(ev){document.addEventListener(ev,function(){setTimeout(rep,150);},true);});"
        + "window.__stormCmd=function(c){var m=document.querySelectorAll('video,audio');for(var i=0;i<m.length;i++){if(c=='pause'&&!m[i].paused)m[i].pause();if(c=='play'&&m[i].paused&&m[i].currentTime>0)m[i].play();}};"
        + "%SPOOF%})();";
    static final String SPOOF_JS = "try{Object.defineProperty(document,'hidden',{configurable:true,get:function(){return false;}});Object.defineProperty(document,'visibilityState',{configurable:true,get:function(){return 'visible';}});document.addEventListener('visibilitychange',function(e){e.stopImmediatePropagation();},true);}catch(e){}";
    static MainActivity inst;

    // WebView that keeps running (audio/video) when the app is in the background
    static class SWebView extends WebView {
        static volatile boolean keep = true;
        SWebView(Context c) { super(c); }
        @Override protected void onWindowVisibilityChanged(int v) { if (keep && v != View.VISIBLE) return; super.onWindowVisibilityChanged(v); }
    }

    static class Nav { LinearLayout cell; ImageView ic; TextView lb; }

    int PAPER = 0xFFF0EEE9, INK = 0xFF111111;
    FrameLayout notesPanel;
    View hint;
    long revealAt;
    boolean zoneStart;
    boolean notesOpen, noteEditing, swipeOk, swiping, swipeClose, hapticOn = true;
    float nsx, nsy; long nst;
    String[] curNote; EditText noteTitle, noteBody;
    HorizontalScrollView noteLinkScroll; LinearLayout noteLinkRow;
    final Runnable noteSave = () -> saveCurrentNote();
    boolean oled, mini, mediaOn;
    final AtomicInteger blocked = new AtomicInteger();
    String mediaTitle = "Playing";
    SharedPreferences sp;
    FrameLayout wrapper, content, switcher, library, home;
    LinearLayout dock, navRow;
    ProgressBar bar;
    TextView addrLabel, pillText, goText;
    FrameLayout goCell;
    EditText urlField;
    Nav nBack, nFwd, nHome, nTabs, nMenu;
    Ripples ripples;
    ArrayList<Tab> tabs = new ArrayList<>();
    int cur = -1, topInset, botInset, LW;
    boolean blockAds = true, editing, swPriv, imeUp, barsShown = true, rippleOn = true, blurOn = true, autoHide = true;
    float dx0, dy0, dScale = .8f; long dt0;
    Typeface TF_D, TF_L;
    Bitmap homeBg;
    String cua;
    FrameLayout bubbleLayer;
    Bitmap wallBmp; String wallKey;
    GoBackend vpnBackend; Tunnel vpnTunnel; boolean vpnUp, vpnBusy; long vpnSince; String libMode = ""; TextView vpnSessTv;
    final Bitmap[] scBmp = new Bitmap[QUICK.length];
    View blurTarget; float blurLvl;
    final Handler hnd = new Handler(Looper.getMainLooper());
    final Object lock = new Object();
    final ExecutorService io = Executors.newSingleThreadExecutor();
    final Runnable hideRun = () -> {
        if (switcher.getVisibility() != View.VISIBLE && library.getVisibility() != View.VISIBLE) hideBars();
    };
    final Runnable blurDecay = new Runnable() {
        @Override public void run() {
            View t = blurTarget; if (t == null) return;
            blurLvl *= .76f;
            if (blurLvl < 1f) { clearBlur(t); blurTarget = null; blurLvl = 0; return; }
            setBlur(t, blurLvl); hnd.postDelayed(this, 16);
        }
    };
    View customView;
    WebChromeClient.CustomViewCallback customCb;

    // ================= helpers =================
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + .5f); }

    int on(int fill) {
        if (fill == BLUE || fill == PURPLE) return WHITE;
        if (fill == INK) return PAPER;
        if (fill == PAPER) return INK;
        return DARKTXT;
    }

    int ia(int a) { return (a << 24) | (INK & 0xFFFFFF); }
    int pageBg(boolean priv) { return priv && !oled ? INK : PAPER; }
    int pageFg(boolean priv) { return priv && !oled ? PAPER : INK; }
    int[] qfill() { return mini ? new int[]{tint(LIME), tint(BLUE), INK, tint(YELLOW), tint(ORANGE), PAPER} : new int[]{LIME, BLUE, INK, WHITE, ORANGE, PAPER}; }

    String n2(int n) { return String.format(Locale.US, "%02d", n); }

    GradientDrawable box(int fill, int stroke) {
        GradientDrawable g = new GradientDrawable(); g.setColor(fill); if (stroke != 0) g.setStroke(LW, stroke); return g;
    }

    TextView D(String s, float size, int color) {
        TextView t = new TextView(this); t.setText(mini ? s : s.toUpperCase()); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(TF_D); t.setTextScaleX(dScale); t.setIncludeFontPadding(false); t.setLineSpacing(0, mini ? 1f : .86f);
        t.setLetterSpacing(mini ? 0f : -.02f); return t;
    }

    TextView L(String s, float size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(TF_L); t.setAllCaps(!mini); t.setIncludeFontPadding(false); t.setLetterSpacing(mini ? .02f : .04f); return t;
    }

    View vline(int c) { View v = new View(this); v.setBackgroundColor(c); return v; }
    LinearLayout.LayoutParams vlp() { return new LinearLayout.LayoutParams(LW, -1); }
    LinearLayout.LayoutParams hlp() { return new LinearLayout.LayoutParams(-1, LW); }

    void hap(int type) {
        if (!hapticOn || wrapper == null) return;
        try { wrapper.performHapticFeedback(type, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING | HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING); }
        catch (Throwable e) { }
    }
    void tick() { hap(HapticFeedbackConstants.KEYBOARD_TAP); }
    void softTick() { hap(Build.VERSION.SDK_INT >= 23 ? HapticFeedbackConstants.CONTEXT_CLICK : HapticFeedbackConstants.KEYBOARD_TAP); }
    void confirmH() { hap(Build.VERSION.SDK_INT >= 30 ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.LONG_PRESS); }
    void rejectH() { hap(Build.VERSION.SDK_INT >= 30 ? HapticFeedbackConstants.REJECT : HapticFeedbackConstants.LONG_PRESS); }

    void press(View v) {
        v.setOnTouchListener((x, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) { tick(); x.animate().setStartDelay(0).scaleX(.96f).scaleY(.96f).setDuration(70).start(); }
            else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL)
                x.animate().setStartDelay(0).scaleX(1f).scaleY(1f).setDuration(120).start();
            return false;
        });
    }

    void slide(View v, int i) {
        v.setAlpha(0f); v.setTranslationX(-dp(36));
        v.animate().alpha(1f).translationX(0).setStartDelay(Math.min(i, 9) * 55L).setDuration(300)
            .setInterpolator(new DecelerateInterpolator(2f)).start();
    }

    void showOverlay(View v) {
        v.animate().cancel(); v.setVisibility(View.VISIBLE); v.setAlpha(1f);
        v.setTranslationY(getResources().getDisplayMetrics().heightPixels);
        v.animate().setStartDelay(0).translationY(0).setDuration(340).setInterpolator(new DecelerateInterpolator(2.2f)).start();
    }

    void hideOverlay(final View v) {
        v.animate().setStartDelay(0).translationY(getResources().getDisplayMetrics().heightPixels).setDuration(260)
            .setInterpolator(new AccelerateInterpolator(1.4f))
            .withEndAction(() -> { v.setVisibility(View.GONE); v.setTranslationY(0); }).start();
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
    AlertDialog.Builder dlg() { return new AlertDialog.Builder(this, oled ? android.R.style.Theme_Material_Dialog_Alert : android.R.style.Theme_Material_Light_Dialog_Alert); }
    int eng() { return sp.getInt("se", 0); }
    int soft(int c) {
        float t = .4f; int r = (int) (((c >> 16) & 255) * (1 - t) + 255 * t), g = (int) (((c >> 8) & 255) * (1 - t) + 255 * t), b = (int) ((c & 255) * (1 - t) + 255 * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
    int tint(int c) { return mini ? soft(c) : c; }
    int accentColor() { return tint(ACC[Math.min(ACC.length - 1, Math.max(0, sp.getInt("acc", 0)))]); }

    String hostOf(String u) {
        try { String h = Uri.parse(u).getHost(); if (h == null) return u; return h.startsWith("www.") ? h.substring(4) : h; }
        catch (Exception e) { return u; }
    }

    String fix(String s) {
        s = s.trim();
        if (s.contains("://") || s.startsWith("about:") || s.startsWith("file:")) return s;
        if (s.contains(".") && !s.contains(" ")) return "https://" + s;
        return ENGINES[eng()][1] + Uri.encode(s);
    }

    ArrayList<String[]> read(String k) {
        ArrayList<String[]> l = new ArrayList<>();
        synchronized (lock) {
            try {
                JSONArray a = new JSONArray(sp.getString(k, "[]"));
                for (int i = 0; i < a.length(); i++) {
                    JSONArray e = a.getJSONArray(i); String[] r = new String[e.length()];
                    for (int j = 0; j < r.length; j++) r[j] = e.getString(j);
                    l.add(r);
                }
            } catch (Exception e) { }
        }
        return l;
    }

    void write(String k, ArrayList<String[]> l) {
        synchronized (lock) {
            JSONArray a = new JSONArray();
            for (String[] e : l) { JSONArray x = new JSONArray(); for (String s : e) x.put(s); a.put(x); }
            sp.edit().putString(k, a.toString()).apply();
        }
    }

    void addHistory(final String title, final String url) {
        if (url == null || url.startsWith("about:")) return;
        io.execute(() -> {
            synchronized (lock) {
                ArrayList<String[]> l = read("hist");
                for (int i = l.size() - 1; i >= 0; i--) if (l.get(i)[1].equals(url)) l.remove(i);
                l.add(0, new String[]{title == null ? url : title, url, String.valueOf(System.currentTimeMillis())});
                while (l.size() > 300) l.remove(l.size() - 1);
                write("hist", l);
            }
        });
    }

    void loadFonts() {
        if (mini) { TF_D = Typeface.create("sans-serif-light", Typeface.NORMAL); dScale = 1f; TF_L = Typeface.create("sans-serif-medium", Typeface.NORMAL); return; }
        try { TF_D = Typeface.createFromAsset(getAssets(), "fonts/display.ttf"); dScale = 1f; }
        catch (Throwable e) { TF_D = Typeface.create("sans-serif-black", Typeface.NORMAL); dScale = .8f; }
        TF_L = Typeface.create("sans-serif-condensed", Typeface.BOLD);
    }

    // ================= lifecycle =================
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = getSharedPreferences("storm", MODE_PRIVATE);
        blockAds = sp.getBoolean("ads", true); rippleOn = sp.getBoolean("ripple", true);
        blurOn = sp.getBoolean("mblur", true); autoHide = sp.getBoolean("autohide", true); hapticOn = sp.getBoolean("haptic", true);
        blocked.set(sp.getInt("blk_total", 0)); loadAch();
        int th = sp.contains("theme") ? sp.getInt("theme", 0) : (sp.getBoolean("oled", false) ? 1 : 0);
        oled = th == 1; mini = th == 2;
        PAPER = oled ? 0xFF000000 : mini ? 0xFFFFFFFF : 0xFFF0EEE9; INK = oled ? 0xFFF2F2F2 : mini ? 0xFF1C1C1E : 0xFF111111;
        SWebView.keep = sp.getBoolean("bgplay", true); inst = this;
        LW = mini ? Math.max(1, dp(1) / 2) : Math.max(2, dp(1)); loadFonts();
        getWindow().setStatusBarColor(Color.TRANSPARENT); getWindow().setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) getWindow().setNavigationBarContrastEnforced(false);
        topInset = dp(28); botInset = 0;
        wrapper = new FrameLayout(this); wrapper.setBackgroundColor(PAPER);
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        else {
            int f = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            if (!oled) f |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26 && !oled) f |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            wrapper.setSystemUiVisibility(f);
        }
        content = new FrameLayout(this); content.setBackgroundColor(PAPER);
        wrapper.addView(content, contentLp());
        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100); bar.setProgressTintList(ColorStateList.valueOf(INK)); bar.setVisibility(View.INVISIBLE);
        wrapper.addView(bar, barLp());
        dock = buildDock();
        wrapper.addView(dock, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        hint = new View(this);
        GradientDrawable hg = new GradientDrawable(); hg.setColor(INK); hg.setCornerRadius(dp(3)); hg.setStroke(LW, PAPER);
        hint.setBackground(hg); hint.setVisibility(View.GONE);
        wrapper.addView(hint, hintLp());
        bubbleLayer = new FrameLayout(this); bubbleLayer.setClipChildren(false);
        wrapper.addView(bubbleLayer, new FrameLayout.LayoutParams(-1, -1));
        library = new FrameLayout(this); library.setVisibility(View.GONE);
        wrapper.addView(library, new FrameLayout.LayoutParams(-1, -1));
        switcher = new FrameLayout(this); switcher.setVisibility(View.GONE);
        wrapper.addView(switcher, new FrameLayout.LayoutParams(-1, -1));
        notesPanel = new FrameLayout(this); notesPanel.setVisibility(View.GONE); notesPanel.setClickable(true);
        wrapper.addView(notesPanel, new FrameLayout.LayoutParams(-1, -1));
        ripples = new Ripples(); wrapper.addView(ripples, new FrameLayout.LayoutParams(-1, -1));
        wrapper.setOnApplyWindowInsetsListener((v, ins) -> {
            boolean ime; int oldTop = topInset;
            if (Build.VERSION.SDK_INT >= 30) {
                topInset = ins.getInsets(WindowInsets.Type.systemBars()).top;
                botInset = Math.max(ins.getInsets(WindowInsets.Type.systemBars()).bottom, ins.getInsets(WindowInsets.Type.ime()).bottom);
                ime = ins.isVisible(WindowInsets.Type.ime());
            } else {
                topInset = ins.getSystemWindowInsetTop(); botInset = ins.getSystemWindowInsetBottom(); ime = botInset > dp(150);
            }
            content.setLayoutParams(contentLp()); bar.setLayoutParams(barLp()); hint.setLayoutParams(hintLp()); dock.setPadding(0, 0, 0, botInset); notesPanel.setPadding(0, 0, 0, botInset);
            if (gamesLayer != null) gamesLayer.setPadding(0, topInset, 0, botInset);
            if (mapsLayer != null) mapsLayer.setPadding(0, topInset, 0, botInset);
            if (metLayer != null) metLayer.setPadding(0, topInset, 0, botInset);
            if (rdLayer != null) rdLayer.setPadding(0, topInset, 0, botInset);
            if (muLayer != null) muLayer.setPadding(0, topInset, 0, botInset);
            if ("ai".equals(libMode)) library.setPadding(0, 0, 0, botInset);
            if (editing && imeUp && !ime) endEdit();
            imeUp = ime;
            if (oldTop != topInset) { Tab ct = cur(); if (ct != null && ct.url.isEmpty()) buildHome(ct.priv, false); }
            return ins;
        });
        setContentView(wrapper);
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) c.setSystemBarsAppearance(oled ? 0 : (WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS),
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        }
        wrapper.requestApplyInsets();
        home = new FrameLayout(this);
        handle(getIntent());
        playOpening();
        hnd.postDelayed(() -> maybeIntro(), 1700);
        hnd.postDelayed(() -> achSyncAds(), 3000);
        cleanUpdates();
        if (sp.getBoolean("autoupd", true) && System.currentTimeMillis() - sp.getLong("lastcheck", 0) > 12 * 3600 * 1000L)
            hnd.postDelayed(() -> checkUpdate(false), 3500);
    }

    FrameLayout.LayoutParams hintLp() {
        FrameLayout.LayoutParams l = new FrameLayout.LayoutParams(dp(48), dp(6), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        l.bottomMargin = botInset + dp(8); return l;
    }

    FrameLayout.LayoutParams contentLp() { FrameLayout.LayoutParams l = new FrameLayout.LayoutParams(-1, -1); l.topMargin = topInset; return l; }
    FrameLayout.LayoutParams barLp() { FrameLayout.LayoutParams l = new FrameLayout.LayoutParams(-1, dp(4), Gravity.TOP); l.topMargin = topInset; return l; }

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); handle(i); }

    void handle(Intent i) {
        Uri d = i == null ? null : i.getData();
        if (tabs.isEmpty()) restoreTabs();
        if (d != null) newTab(d.toString(), false);
    }

    void restoreTabs() {
        ArrayList<String[]> l = read("tabs");
        if (l.isEmpty()) { newTab(null, false); return; }
        for (String[] e : l) { Tab t = new Tab(); t.title = e[0]; t.url = e[1]; t.min = e.length > 2 && "1".equals(e[2]); tabs.add(t); }
        cur = Math.min(sp.getInt("tabcur", 0), tabs.size() - 1); ensureVisibleCur(); refreshBubbles();
    }

    void saveTabs() {
        ArrayList<String[]> l = new ArrayList<>(); int ci = 0;
        for (Tab t : tabs) { if (t.priv) continue; if (t == cur()) ci = l.size(); l.add(new String[]{t.title, t.url, t.min ? "1" : "0"}); }
        write("tabs", l); sp.edit().putInt("tabcur", ci).apply();
    }

    @Override protected void onPause() {
        super.onPause(); CookieManager.getInstance().flush(); saveTabs(); sp.edit().putInt("blk_total", blocked.get()).apply();
        if (sp.getBoolean("bgplay", true) && !mediaOn) {
            AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            if (am != null && am.isMusicActive()) { mediaOn = true; startMedia(mediaTitle, true); }
        }
    }

    @Override protected void onDestroy() {
        for (Tab t : tabs) if (t.web != null) t.web.destroy();
        if (gamesWv != null) gamesWv.destroy();
        if (mapsWv != null) mapsWv.destroy();
        if (metWv != null) metWv.destroy();
        if (rdWv != null) rdWv.destroy();
        if (muWv != null) muWv.destroy();
        if (meetStore != null) meetStore.closeAll();
        stopService(new Intent(this, MeetService.class));
        stopLoc(); stopService(new Intent(this, NavService.class)); if (tts != null) tts.shutdown();
        inst = null; hnd.removeCallbacks(mediaStop);
        try { stopService(new Intent(this, MediaService.class)); } catch (Throwable e) { }
        io.shutdown(); super.onDestroy();
    }

    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        int a = e.getActionMasked(); float x = e.getRawX(), y = e.getRawY();
        int W = getResources().getDisplayMetrics().widthPixels;
        if (a == MotionEvent.ACTION_DOWN) {
            if (rippleOn) { int[] l = new int[2]; ripples.getLocationOnScreen(l); ripples.spawn(x - l[0], y - l[1]); }
            boolean onB = bubbleHit(x, y);
            if (barsShown && !editing) scheduleHide();
            if (!onB && barsShown && autoHide && !editing && !notesOpen) {
                Tab ct0 = cur();
                boolean ov0 = introShown || gamesOpen || mapsOpen || metOpen || rdOpen || muOpen || switcher.getVisibility() == View.VISIBLE || library.getVisibility() == View.VISIBLE || customView != null;
                if (ct0 != null && !ct0.url.isEmpty() && !ov0) { int[] dl = new int[2]; dock.getLocationOnScreen(dl); if (y < dl[1]) hideBars(); }
            }
            nsx = x; nsy = y; nst = e.getEventTime(); swiping = false;
            zoneStart = y > getResources().getDisplayMetrics().heightPixels * .62f;
            Tab t = cur(); boolean onWeb = t != null && !t.url.isEmpty();
            boolean ov = introShown || gamesOpen || mapsOpen || metOpen || rdOpen || muOpen || switcher.getVisibility() == View.VISIBLE || library.getVisibility() == View.VISIBLE || customView != null || editing;
            if (notesOpen) { swipeOk = !noteEditing; swipeClose = true; }
            else { swipeOk = !ov && !onB && x > dp(32) && (!onWeb || x < W * .4f); swipeClose = false; }
            if (onB) zoneStart = false;
        } else if (a == MotionEvent.ACTION_MOVE && zoneStart && !barsShown && !editing && !notesOpen) {
            float up = nsy - y;
            Tab ct = cur();
            boolean free = !gamesOpen && !mapsOpen && !metOpen && !rdOpen && !muOpen && !introShown && switcher.getVisibility() != View.VISIBLE && library.getVisibility() != View.VISIBLE && customView == null;
            if (free && ct != null && !ct.url.isEmpty() && up > dp(48) && Math.abs(x - nsx) < up * .8f) {
                zoneStart = false; softTick(); showBars();
            }
        }
        if (a == MotionEvent.ACTION_MOVE && swipeOk && !swiping) {
            float dx = x - nsx, dy = y - nsy;
            boolean go = swipeClose ? (-dx > dp(22) && Math.abs(dy) < -dx * .6f) : (dx > dp(22) && Math.abs(dy) < dx * .6f);
            if (go) {
                swiping = true;
                MotionEvent c = MotionEvent.obtain(e); c.setAction(MotionEvent.ACTION_CANCEL); super.dispatchTouchEvent(c); c.recycle();
                if (!swipeClose) prepareNotes();
                softTick();
            } else if (Math.abs(dy) > dp(18)) swipeOk = false;
        }
        if (swiping) {
            float dx = x - nsx;
            if (a == MotionEvent.ACTION_MOVE) {
                notesPanel.setTranslationX(swipeClose ? Math.max(-W, Math.min(0, dx)) : Math.max(-W, Math.min(0, -W + dx)));
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                swiping = false;
                boolean fast = e.getEventTime() - nst < 260 && Math.abs(dx) > dp(60);
                boolean open = swipeClose ? !(dx < -W * .3f || (fast && dx < 0)) : (dx > W * .3f || (fast && dx > 0));
                setNotes(open);
            }
            return true;
        }
        return super.dispatchTouchEvent(e);
    }

    @Override public void onBackPressed() {
        if (introShown) { finishIntro(); return; }
        if (muOpen) { muWv.evaluateJavascript("(window.stormBack?window.stormBack():0)", v -> { if (!"1".equals(v)) closeMusic(); }); return; }
        if (closeFind()) return;
        if (rdOpen) { rdWv.evaluateJavascript("(window.stormBack?window.stormBack():0)", v -> { if (!"1".equals(v)) closeReader(); }); return; }
        if (metOpen) { closeMet(); return; }
        if (mapsOpen) { mapsWv.evaluateJavascript("(window.stormBack?window.stormBack():0)", v -> { if (!"1".equals(v)) closeMaps(); }); return; }
        if (gamesOpen) { gamesWv.evaluateJavascript("(window.stormBack?window.stormBack():0)", v -> { if (!"1".equals(v)) closeGames(); }); return; }
        if (customView != null) { hideCustom(); return; }
        if (notesOpen) { if (noteEditing) { saveCurrentNote(); buildNotesList(); } else setNotes(false); return; }
        if (switcher.getVisibility() == View.VISIBLE) { hideOverlay(switcher); return; }
        if (library.getVisibility() == View.VISIBLE) { hideOverlay(library); return; }
        if (editing) { endEdit(); return; }
        Tab t = cur();
        if (t != null && !t.url.isEmpty()) { goBack(); return; }
        if (tabs.size() > 1) { closeTab(cur); return; }
        super.onBackPressed();
    }

    // ================= bottom dock: address cell + tab bar =================
    Nav mkNav(int res, String label, View.OnClickListener l) {
        Nav n = new Nav();
        n.cell = new LinearLayout(this); n.cell.setOrientation(LinearLayout.VERTICAL); n.cell.setGravity(Gravity.CENTER);
        n.ic = new ImageView(this); n.ic.setImageResource(res); n.ic.setColorFilter(INK);
        n.cell.addView(n.ic, new LinearLayout.LayoutParams(dp(24), dp(24)));
        n.lb = L(label, 10, INK); n.lb.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.topMargin = dp(4);
        n.cell.addView(n.lb, lp);
        n.cell.setOnClickListener(l); press(n.cell);
        return n;
    }

    void setNav(Nav n, boolean filled) {
        n.cell.setBackgroundColor(filled ? INK : 0); n.ic.setColorFilter(filled ? PAPER : INK); n.lb.setTextColor(filled ? PAPER : INK);
    }

    LinearLayout buildDock() {
        LinearLayout d = new LinearLayout(this); d.setOrientation(LinearLayout.VERTICAL); d.setBackgroundColor(PAPER);
        d.addView(vline(INK), hlp());
        LinearLayout row = new LinearLayout(this);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL); col.setGravity(Gravity.CENTER_VERTICAL);
        col.setPadding(dp(14), dp(6), dp(10), dp(6)); col.setOnClickListener(v -> startEdit());
        addrLabel = L("Address", 9, ia(0x99)); col.addView(addrLabel);
        FrameLayout slot = new FrameLayout(this);
        pillText = L("", 18, INK); pillText.setSingleLine(true); pillText.setEllipsize(TextUtils.TruncateAt.END);
        pillText.setOnClickListener(v -> startEdit());
        slot.addView(pillText, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER_VERTICAL));
        urlField = new EditText(this); urlField.setBackground(null); urlField.setPadding(0, 0, 0, 0); urlField.setSingleLine(true);
        urlField.setTypeface(TF_L); urlField.setTextSize(18); urlField.setTextColor(INK); urlField.setHint("TYPE OR PASTE");
        urlField.setHintTextColor(ia(0x66)); urlField.setSelectAllOnFocus(true); urlField.setImeOptions(EditorInfo.IME_ACTION_GO);
        urlField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        urlField.setOnEditorActionListener((v, a, e) -> { load(v.getText().toString()); return true; });
        urlField.setOnFocusChangeListener((v, f) -> { if (!f) endEdit(); });
        urlField.setVisibility(View.GONE);
        slot.addView(urlField, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER_VERTICAL));
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, -2); sl.topMargin = dp(3);
        col.addView(slot, sl);
        row.addView(col, new LinearLayout.LayoutParams(0, dp(58), 1f));
        goCell = new FrameLayout(this); goCell.setBackgroundColor(INK);
        goText = L("\u21BB", 20, PAPER); goText.setGravity(Gravity.CENTER);
        goCell.addView(goText, new FrameLayout.LayoutParams(-1, -1));
        goCell.setOnClickListener(v -> {
            if (editing) { load(urlField.getText().toString()); return; }
            Tab t = cur(); if (t == null || t.url.isEmpty() || t.web == null) return;
            if (bar.getVisibility() == View.VISIBLE) t.web.stopLoading(); else t.web.reload();
        });
        press(goCell);
        row.addView(goCell, new LinearLayout.LayoutParams(dp(72), dp(58)));
        d.addView(row);
        d.addView(vline(INK), hlp());

        navRow = new LinearLayout(this);
        nBack = mkNav(R.drawable.ic_back, "Back", v -> goBack());
        nFwd = mkNav(R.drawable.ic_fwd, "Fwd", v -> { Tab t = cur(); if (t != null && t.web != null && t.web.canGoForward()) t.web.goForward(); });
        nHome = mkNav(R.drawable.ic_home, "Home", v -> { Tab t = cur(); if (t != null) { t.url = ""; showCurrent(); } });
        nTabs = mkNav(R.drawable.ic_layers, "Tabs", v -> openSwitcher(false));
        nMenu = mkNav(R.drawable.ic_menu, "Menu", v -> openMenu());
        nTabs.cell.setOnLongClickListener(v -> { hap(HapticFeedbackConstants.LONG_PRESS); minimizeTab(cur()); return true; });
        Nav[] all = {nBack, nFwd, nHome, nTabs, nMenu};
        for (int i = 0; i < all.length; i++) {
            navRow.addView(all[i].cell, new LinearLayout.LayoutParams(0, dp(62), 1f));
            if (i < all.length - 1) navRow.addView(vline(INK), vlp());
        }
        d.addView(navRow);
        return d;
    }

    void startEdit() {
        if (editing) return;
        Tab t = cur(); if (t == null) return;
        editing = true; hnd.removeCallbacks(hideRun); revealDock();
        urlField.setText(t.url); addrLabel.setText("Type or paste");
        pillText.setVisibility(View.GONE); urlField.setVisibility(View.VISIBLE); navRow.setVisibility(View.GONE);
        goText.setText("GO"); goText.setTextSize(16);
        urlField.requestFocus(); urlField.selectAll();
        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(urlField, InputMethodManager.SHOW_IMPLICIT);
    }

    void endEdit() {
        if (!editing) return;
        editing = false;
        urlField.setVisibility(View.GONE); pillText.setVisibility(View.VISIBLE); navRow.setVisibility(View.VISIBLE);
        goText.setText("\u21BB"); goText.setTextSize(20);
        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(urlField.getWindowToken(), 0);
        urlField.clearFocus(); Tab t = cur(); setUrlText(t == null ? "" : t.url); scheduleHide();
    }

    void setUrlText(String u) {
        Tab t = cur(); boolean priv = t != null && t.priv;
        if (u == null || u.isEmpty()) { pillText.setText("Search or enter URL"); pillText.setAlpha(.5f); addrLabel.setText(priv ? "Private" : "Address"); }
        else { pillText.setText(hostOf(u)); pillText.setAlpha(1f); addrLabel.setText((priv ? "Private \u00B7 " : "") + (u.startsWith("https") ? "Secure" : "Address")); }
        if (vpnUp) addrLabel.setText(addrLabel.getText() + " \u00B7 VPN");
        goCell.setBackgroundColor(priv ? PURPLE : INK);
        if (!editing) urlField.setText(u);
    }

    // ---- auto-hide dock ----
    void revealDock() {
        if (barsShown) return;
        barsShown = true; revealAt = System.currentTimeMillis(); dock.setVisibility(View.VISIBLE); hint.setVisibility(View.GONE);
        dock.animate().setStartDelay(0).translationY(0).setDuration(260).setInterpolator(new DecelerateInterpolator(2f)).start();
    }

    void hideSoon() { hnd.removeCallbacks(hideRun); hnd.postDelayed(hideRun, 350); }

    void showBars() { hnd.removeCallbacks(hideRun); revealDock(); scheduleHide(); }

    void scheduleHide() {
        hnd.removeCallbacks(hideRun);
        Tab t = cur();
        if (autoHide && t != null && !t.url.isEmpty() && !editing) hnd.postDelayed(hideRun, 3000);
    }

    void hideBars() {
        if (!barsShown || editing) return;
        barsShown = false;
        dock.animate().setStartDelay(0).translationY(dock.getHeight() + dp(4)).setDuration(240).setInterpolator(new AccelerateInterpolator())
            .withEndAction(() -> { if (!barsShown) { dock.setVisibility(View.INVISIBLE); hint.setVisibility(View.VISIBLE); } }).start();
    }

    // ================= shared page parts =================
    View header(int fg, String tag, View.OnClickListener l) {
        LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
        TextView b = D("Storm", 24, fg); b.setTextScaleX(mini ? 1f : dScale * 1.3f);
        r.addView(b, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView t = L(tag, 13, Color.luminance(fg) > .5f ? DARKTXT : WHITE); t.setBackgroundColor(fg); t.setPadding(dp(16), dp(9), dp(16), dp(9));
        t.setOnClickListener(l); press(t); r.addView(t);
        return r;
    }

    LinearLayout.LayoutParams top(int dpv) { LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(-1, -2); l.topMargin = dp(dpv); return l; }

    // ================= home =================
    /** frosted-glass card background: translucent fill, light edge, rounded corners */
    GradientDrawable glassBg(int tint, boolean dark, int radiusDp) {
        int top, bot, stroke;
        if (tint != 0) { top = (tint & 0xFFFFFF) | 0xC0000000; bot = (tint & 0xFFFFFF) | 0x8C000000; stroke = 0xA6FFFFFF; }
        else if (dark) { top = 0x30FFFFFF; bot = 0x12FFFFFF; stroke = 0x4DFFFFFF; }
        else { top = 0x99FFFFFF; bot = 0x47FFFFFF; stroke = 0xC0FFFFFF; }
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{top, bot});
        g.setCornerRadius(dp(radiusDp)); g.setStroke(Math.max(1, dp(1)), stroke);
        return g;
    }

    GradientDrawable pillBg(int color) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(14)); return g; }

    /** soft, blurred colour orbs that sit behind the glass cards at the top of Home */
    class AuroraView extends View {
        final Paint ap = new Paint(Paint.ANTI_ALIAS_FLAG); final int c1, c2, c3; final boolean dk;
        AuroraView(Context c, int accent, boolean dark) {
            super(c); dk = dark; float[] h = new float[3]; Color.colorToHSV(accent, h);
            c1 = accent; c2 = Color.HSVToColor(new float[]{(h[0] + 140) % 360, 0.62f, 1f}); c3 = Color.HSVToColor(new float[]{(h[0] + 250) % 360, 0.5f, 1f});
        }
        void orb(Canvas c, float x, float y, float r, int col, int alpha) {
            int rgb = col & 0xFFFFFF;
            ap.setShader(new RadialGradient(x, y, r, new int[]{rgb | (alpha << 24), rgb | ((alpha * 45 / 100) << 24), rgb}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            c.drawCircle(x, y, r, ap);
        }
        @Override protected void onDraw(Canvas c) {
            int w = getWidth(), h = getHeight();
            orb(c, w * 0.82f, h * 0.15f, w * 0.64f, c1, dk ? 0xA0 : 0x96);
            orb(c, w * 0.10f, h * 0.36f, w * 0.56f, c2, dk ? 0x88 : 0x78);
            orb(c, w * 0.80f, h * 0.64f, w * 0.52f, c3, dk ? 0x74 : 0x68);
        }
    }

    void buildHome(boolean priv, boolean anim) {
        home.removeAllViews();
        final Bitmap wbm = priv ? null : wallBitmap(cur());
        final boolean wall = wbm != null;
        final int fg = wall ? WHITE : pageFg(priv), bgc = wall ? 0xFF111111 : pageBg(priv), acc = priv ? PURPLE : accentColor();
        final int cf = wall ? 0x66000000 : 0;
        final boolean darkUi = wall || (Color.red(bgc) * 0.299 + Color.green(bgc) * 0.587 + Color.blue(bgc) * 0.114) < 110;
        home.setBackgroundColor(wall ? 0xFF000000 : bgc);
        if (wall) {
            ImageView wiv = new ImageView(this); wiv.setImageBitmap(wbm); wiv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            home.addView(wiv, new FrameLayout.LayoutParams(-1, -1));
            View dimv = new View(this); dimv.setBackgroundColor(Color.argb(sp.getInt("wall_dim", 35) * 255 / 100, 0, 0, 0));
            home.addView(dimv, new FrameLayout.LayoutParams(-1, -1));
        }
        final AuroraView aurora = new AuroraView(this, acc, darkUi);
        if (!wall) home.addView(aurora, new FrameLayout.LayoutParams(-1, dp(560)));
        ScrollView sv = new ScrollView(this); sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(10), dp(16), botInset + dp(210));
        final ScrollView svf = sv;
        sv.getViewTreeObserver().addOnScrollChangedListener(() -> aurora.setTranslationY(-svf.getScrollY() * 0.45f));
        int idx = 0;
        View hd = header(fg, "Menu", v -> openMenu()); col.addView(hd); if (anim) slide(hd, idx++);
        TextView title = D(priv ? "Private\nSession" : "Quick\nAccess", 66, fg); col.addView(title, top(10)); if (anim) slide(title, idx++);

        // VPN banner (frosted glass; tinted with the accent when connected)
        {
            int vtx = vpnUp ? on(acc) : fg, vpt = vpnUp ? acc : (wall ? 0xFF111111 : bgc);
            LinearLayout vb = new LinearLayout(this); vb.setBackground(glassBg(vpnUp ? acc : 0, darkUi, 18)); vb.setClipToOutline(true); vb.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout vl = new LinearLayout(this); vl.setOrientation(LinearLayout.VERTICAL); vl.setPadding(dp(16), dp(12), dp(8), dp(12));
            String vh = vpnHost();
            vl.addView(L(hasVpn() ? "VPN \u00B7 " + (vh.isEmpty() ? "server" : vh) : "VPN \u00B7 tap to set up", 11, vtx));
            vl.addView(D(vpnBusy ? "Working" : (vpnUp ? "Connected" : "VPN off"), 34, vtx), top(4));
            vb.addView(vl, new LinearLayout.LayoutParams(0, -2, 1f));
            FrameLayout vBox = new FrameLayout(this); vBox.setBackground(pillBg(vtx));
            TextView vT = D(vpnUp ? "On" : "Off", 40, vpt); vT.setGravity(Gravity.CENTER);
            vBox.addView(vT, new FrameLayout.LayoutParams(-1, -1));
            LinearLayout.LayoutParams vob = new LinearLayout.LayoutParams(dp(100), dp(60)); vob.setMargins(dp(14), dp(8), dp(14), dp(8));
            vb.addView(vBox, vob);
            vb.setOnClickListener(v -> vpnToggle());
            vb.setOnLongClickListener(v -> { hap(HapticFeedbackConstants.LONG_PRESS); openVpnScreen(); return true; });
            press(vb);
            col.addView(vb, top(14)); if (anim) slide(vb, idx++);
        }
        // status banner (frosted glass)
        int bt = fg, bpt = wall ? 0xFF111111 : bgc;
        LinearLayout ban = new LinearLayout(this); ban.setBackground(glassBg(0, darkUi, 18)); ban.setClipToOutline(true); ban.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout bl = new LinearLayout(this); bl.setOrientation(LinearLayout.VERTICAL); bl.setPadding(dp(16), dp(12), dp(8), dp(12));
        bl.addView(L(priv ? "History" : "Ad block \u00B7 " + blocked.get() + " blocked", 11, bt));
        LinearLayout.LayoutParams bt1 = new LinearLayout.LayoutParams(-2, -2); bt1.topMargin = dp(4);
        bl.addView(D(priv ? "Not saved" : (blockAds ? "Protected" : "Exposed"), 38, bt), bt1);
        ban.addView(bl, new LinearLayout.LayoutParams(0, -2, 1f));
        FrameLayout onBox = new FrameLayout(this); onBox.setBackground(pillBg(bt));
        TextView onT = D(priv ? "Off" : (blockAds ? "On" : "Off"), 40, bpt); onT.setGravity(Gravity.CENTER);
        onBox.addView(onT, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout.LayoutParams ob = new LinearLayout.LayoutParams(dp(100), dp(60)); ob.setMargins(dp(14), dp(8), dp(14), dp(8));
        ban.addView(onBox, ob);
        if (!priv) ban.setOnClickListener(v -> { confirmH(); blockAds = !blockAds; sp.edit().putBoolean("ads", blockAds).apply(); applyAdsAll(); buildHome(false, false); });
        press(ban);
        col.addView(ban, top(14)); if (anim) slide(ban, idx++);

        // hero card
        FrameLayout hero = new FrameLayout(this); hero.setBackground(glassBg(acc, darkUi, 22)); hero.setClipToOutline(true);
        Bitmap bg = priv ? null : loadBg();
        if (bg != null) {
            ImageView iv = new ImageView(this); iv.setImageBitmap(bg); iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            hero.addView(iv, new FrameLayout.LayoutParams(-1, -1));
            View ov = new View(this); ov.setBackgroundColor((acc & 0xFFFFFF) | 0x8C000000); hero.addView(ov, new FrameLayout.LayoutParams(-1, -1));
        }
        int hf = on(acc);
        TextView num = D("01", 30, hf); FrameLayout.LayoutParams np = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
        np.setMargins(0, dp(14), dp(16), 0); hero.addView(num, np);
        ImageView arrow = new ImageView(this); arrow.setImageResource(R.drawable.ic_arrow);
        arrow.setColorFilter((acc == LIME || acc == YELLOW) ? DARKTXT : WHITE);
        FrameLayout.LayoutParams ap = new FrameLayout.LayoutParams(dp(130), dp(130), Gravity.BOTTOM | Gravity.END);
        ap.setMargins(0, 0, dp(-14), dp(-14)); hero.addView(arrow, ap);
        LinearLayout ht = new LinearLayout(this); ht.setOrientation(LinearLayout.VERTICAL);
        ht.addView(D("Search", 76, hf)); LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-2, -2); hl.topMargin = dp(6);
        ht.addView(L("Tap to type an address", 12, hf), hl);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START); hp.setMargins(dp(16), 0, 0, dp(16));
        hero.addView(ht, hp);
        hero.setOnClickListener(v -> startEdit()); press(hero);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, dp(220)); hlp.topMargin = dp(14);
        col.addView(hero, hlp); if (anim) slide(hero, idx++);
        if (!priv) {
            boolean gin = googleSignedIn();
            LinearLayout acBox = new LinearLayout(this); acBox.setGravity(Gravity.CENTER_VERTICAL); acBox.setBackground(glassBg(0, darkUi, 18)); acBox.setClipToOutline(true);
            LinearLayout acT = new LinearLayout(this); acT.setOrientation(LinearLayout.VERTICAL); acT.setPadding(dp(14), dp(10), dp(8), dp(10));
            acT.addView(L("Google account", 10, fg));
            acT.addView(D(gin ? "Signed in" : "Sign in", 26, fg), top(4));
            acBox.addView(acT, new LinearLayout.LayoutParams(0, -2, 1f));
            acBox.addView(vline(fg), new LinearLayout.LayoutParams(LW, dp(64)));
            FrameLayout acG = new FrameLayout(this); acG.setBackgroundColor(fg);
            TextView acGt = D("G", 34, bgc); acGt.setGravity(Gravity.CENTER); acG.addView(acGt, new FrameLayout.LayoutParams(-1, -1));
            acBox.addView(acG, new LinearLayout.LayoutParams(dp(72), dp(64)));
            acBox.setOnClickListener(v -> googleAccount()); press(acBox);
            col.addView(acBox, top(14)); if (anim) slide(acBox, idx++);
        }
        {
            LinearLayout aiB = new LinearLayout(this); aiB.setGravity(Gravity.CENTER_VERTICAL); aiB.setBackground(box(cf, fg));
            LinearLayout aiT = new LinearLayout(this); aiT.setOrientation(LinearLayout.VERTICAL); aiT.setPadding(dp(14), dp(10), dp(8), dp(10));
            aiT.addView(L("AI assistant \u00B7 " + AIS[aiSel()][0], 10, fg));
            aiT.addView(D("Ask anything", 26, fg), top(4));
            aiB.addView(aiT, new LinearLayout.LayoutParams(0, -2, 1f));
            aiB.addView(vline(fg), new LinearLayout.LayoutParams(LW, dp(64)));
            FrameLayout aiG = new FrameLayout(this); aiG.setBackgroundColor(acc);
            TextView aiGt = D("AI", 30, on(acc)); aiGt.setGravity(Gravity.CENTER); aiG.addView(aiGt, new FrameLayout.LayoutParams(-1, -1));
            aiB.addView(aiG, new LinearLayout.LayoutParams(dp(72), dp(64)));
            aiB.setOnClickListener(v -> openAi()); press(aiB);
            col.addView(aiB, top(14)); if (anim) slide(aiB, idx++);
        }
        {
            LinearLayout gmB = new LinearLayout(this); gmB.setGravity(Gravity.CENTER_VERTICAL); gmB.setBackground(box(cf, fg));
            LinearLayout gmT = new LinearLayout(this); gmT.setOrientation(LinearLayout.VERTICAL); gmT.setPadding(dp(14), dp(10), dp(8), dp(10));
            gmT.addView(L("Mini games \u00B7 works offline", 10, fg));
            gmT.addView(D("Play now", 26, fg), top(4));
            gmB.addView(gmT, new LinearLayout.LayoutParams(0, -2, 1f));
            gmB.addView(vline(fg), new LinearLayout.LayoutParams(LW, dp(64)));
            FrameLayout gmG = new FrameLayout(this); gmG.setBackgroundColor(fg);
            TextView gmGt = D("Play", 20, bgc); gmGt.setGravity(Gravity.CENTER); gmG.addView(gmGt, new FrameLayout.LayoutParams(-1, -1));
            gmB.addView(gmG, new LinearLayout.LayoutParams(dp(72), dp(64)));
            gmB.setOnClickListener(v -> openGames()); press(gmB);
            col.addView(gmB, top(14)); if (anim) slide(gmB, idx++);
        }
        {
            LinearLayout mpB = new LinearLayout(this); mpB.setGravity(Gravity.CENTER_VERTICAL); mpB.setBackground(box(cf, fg));
            LinearLayout mpT = new LinearLayout(this); mpT.setOrientation(LinearLayout.VERTICAL); mpT.setPadding(dp(14), dp(10), dp(8), dp(10));
            mpT.addView(L("Maps \u00B7 routes & voice navigation", 10, fg));
            mpT.addView(D("Go places", 26, fg), top(4));
            mpB.addView(mpT, new LinearLayout.LayoutParams(0, -2, 1f));
            mpB.addView(vline(fg), new LinearLayout.LayoutParams(LW, dp(64)));
            FrameLayout mpG = new FrameLayout(this); mpG.setBackgroundColor(acc);
            TextView mpGt = D("Map", 20, on(acc)); mpGt.setGravity(Gravity.CENTER); mpG.addView(mpGt, new FrameLayout.LayoutParams(-1, -1));
            mpB.addView(mpG, new LinearLayout.LayoutParams(dp(72), dp(64)));
            mpB.setOnClickListener(v -> openMaps()); press(mpB);
            col.addView(mpB, top(14)); if (anim) slide(mpB, idx++);
        }
        {
            LinearLayout mtB = new LinearLayout(this); mtB.setGravity(Gravity.CENTER_VERTICAL); mtB.setBackground(box(cf, fg));
            LinearLayout mtT = new LinearLayout(this); mtT.setOrientation(LinearLayout.VERTICAL); mtT.setPadding(dp(14), dp(10), dp(8), dp(10));
            mtT.addView(L("MET \u00B7 Google Meet, recorded", 10, fg));
            mtT.addView(D("Meet now", 26, fg), top(4));
            mtB.addView(mtT, new LinearLayout.LayoutParams(0, -2, 1f));
            mtB.addView(vline(fg), new LinearLayout.LayoutParams(LW, dp(64)));
            FrameLayout mtG = new FrameLayout(this); mtG.setBackgroundColor(acc);
            TextView mtGt = D("MET", 20, on(acc)); mtGt.setGravity(Gravity.CENTER); mtG.addView(mtGt, new FrameLayout.LayoutParams(-1, -1));
            mtB.addView(mtG, new LinearLayout.LayoutParams(dp(72), dp(64)));
            mtB.setOnClickListener(v -> openMet()); press(mtB);
            col.addView(mtB, top(14)); if (anim) slide(mtB, idx++);
        }
        {
            LinearLayout muB = new LinearLayout(this); muB.setGravity(Gravity.CENTER_VERTICAL); muB.setBackground(box(cf, fg));
            LinearLayout muT = new LinearLayout(this); muT.setOrientation(LinearLayout.VERTICAL); muT.setPadding(dp(14), dp(10), dp(8), dp(10));
            muT.addView(L("Music \u00B7 your songs & web players", 10, fg));
            muT.addView(D("Spin it", 26, fg), top(4));
            muB.addView(muT, new LinearLayout.LayoutParams(0, -2, 1f));
            muB.addView(vline(fg), new LinearLayout.LayoutParams(LW, dp(64)));
            FrameLayout muG = new FrameLayout(this); muG.setBackgroundColor(acc);
            TextView muGt = D("Play", 20, on(acc)); muGt.setGravity(Gravity.CENTER); muG.addView(muGt, new FrameLayout.LayoutParams(-1, -1));
            muB.addView(muG, new LinearLayout.LayoutParams(dp(72), dp(64)));
            muB.setOnClickListener(v -> openMusic()); press(muB);
            col.addView(muB, top(14)); if (anim) slide(muB, idx++);
        }
        final String clip = priv ? null : clipUrl();
        if (clip != null) {
            LinearLayout clB = new LinearLayout(this); clB.setGravity(Gravity.CENTER_VERTICAL); clB.setBackground(box(cf, fg));
            LinearLayout clT = new LinearLayout(this); clT.setOrientation(LinearLayout.VERTICAL); clT.setPadding(dp(14), dp(10), dp(8), dp(10));
            clT.addView(L("Copied link \u00B7 tap to open", 10, fg));
            String hst = Uri.parse(clip).getHost(); clT.addView(D(hst == null ? clip : hst.replaceFirst("^www\\.", ""), 22, fg), top(4));
            clB.addView(clT, new LinearLayout.LayoutParams(0, -2, 1f));
            clB.addView(vline(fg), new LinearLayout.LayoutParams(LW, dp(64)));
            FrameLayout clG = new FrameLayout(this); clG.setBackgroundColor(acc);
            TextView clGt = D("Go", 20, on(acc)); clGt.setGravity(Gravity.CENTER); clG.addView(clGt, new FrameLayout.LayoutParams(-1, -1));
            clB.addView(clG, new LinearLayout.LayoutParams(dp(72), dp(64)));
            clB.setOnClickListener(v -> { sp.edit().putString("clip_seen", clip).apply(); load(clip); }); press(clB);
            col.addView(clB, top(14)); if (anim) slide(clB, idx++);
        }
        {
            LinearLayout awB = new LinearLayout(this); awB.setGravity(Gravity.CENTER_VERTICAL); awB.setBackground(box(cf, fg));
            LinearLayout awT = new LinearLayout(this); awT.setOrientation(LinearLayout.VERTICAL); awT.setPadding(dp(14), dp(10), dp(8), dp(10));
            awT.addView(L("Achievements \u00B7 easy to earn", 10, fg));
            awT.addView(D("Awards", 26, fg), top(4));
            awB.addView(awT, new LinearLayout.LayoutParams(0, -2, 1f));
            awB.addView(vline(fg), new LinearLayout.LayoutParams(LW, dp(64)));
            FrameLayout awG = new FrameLayout(this); awG.setBackgroundColor(acc);
            TextView awGt = D(achDoneCount() + "/" + ACH.length, 20, on(acc)); awGt.setGravity(Gravity.CENTER); awG.addView(awGt, new FrameLayout.LayoutParams(-1, -1));
            awB.addView(awG, new LinearLayout.LayoutParams(dp(72), dp(64)));
            awB.setOnClickListener(v -> openAchievements()); press(awB);
            col.addView(awB, top(14)); if (anim) slide(awB, idx++);
        }

        // shortcuts
        LinearLayout sh = new LinearLayout(this);
        sh.addView(L("Shortcuts", 12, fg), new LinearLayout.LayoutParams(0, -2, 1f)); sh.addView(L(n2(QUICK.length), 12, fg));
        col.addView(sh, top(20));
        LinearLayout row = null;
        for (int i = 0; i < QUICK.length; i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this); LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, dp(118)); rp.topMargin = dp(8);
                col.addView(row, rp);
            }
            final String url = QUICK[i][1]; int fill = qfill()[i]; int tc = on(fill);
            int stroke = (fill == PAPER || fill == WHITE) ? INK : (fill == INK && priv && !oled ? PAPER : 0);
            FrameLayout c = new FrameLayout(this); c.setBackground(box(fill, stroke));
            final int si = i;
            Bitmap pic = loadSc(i);
            if (pic != null) {
                ImageView pv = new ImageView(this); pv.setImageBitmap(pic); pv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                c.addView(pv, new FrameLayout.LayoutParams(-1, -1));
                View ov = new View(this);
                ov.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{(fill & 0xFFFFFF) | 0x30000000, (fill & 0xFFFFFF) | 0xCC000000}));
                c.addView(ov, new FrameLayout.LayoutParams(-1, -1));
            }
            TextView cn = L(n2(i + 2), 12, tc); FrameLayout.LayoutParams cnp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START);
            cnp.setMargins(dp(12), dp(10), 0, 0); c.addView(cn, cnp);
            TextView nm = D(QUICK[i][0], 28, tc); FrameLayout.LayoutParams nmp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
            nmp.setMargins(dp(12), 0, 0, dp(10)); c.addView(nm, nmp);
            ImageView ar = new ImageView(this); ar.setImageResource(R.drawable.ic_arrow); ar.setColorFilter(tc);
            FrameLayout.LayoutParams arp = new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.TOP | Gravity.END); arp.setMargins(0, dp(10), dp(10), 0);
            c.addView(ar, arp);
            ImageView pb2 = new ImageView(this); pb2.setImageResource(R.drawable.ic_image); pb2.setColorFilter(tc);
            pb2.setPadding(dp(5), dp(5), dp(5), dp(5)); pb2.setBackground(box((tc & 0xFFFFFF) | 0x22000000, (tc & 0xFFFFFF) | 0x88000000));
            pb2.setOnClickListener(v -> pickSc(si)); press(pb2);
            FrameLayout.LayoutParams pbp = new FrameLayout.LayoutParams(dp(30), dp(30), Gravity.TOP | Gravity.END); pbp.setMargins(0, dp(8), dp(46), 0);
            c.addView(pb2, pbp);
            c.setOnClickListener(v -> load(url)); press(c);
            c.setOnLongClickListener(v -> { hap(HapticFeedbackConstants.LONG_PRESS); scMenu(si); return true; });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f); if (i % 2 == 1) lp.leftMargin = dp(8);
            row.addView(c, lp); if (anim) slide(c, idx++);
        }

        // data grid
        LinearLayout grid = new LinearLayout(this); grid.setBackground(box(cf, fg));
        String[][] info = {{"Tabs", n2(tabs.size())}, {"Saved", n2(read("bm").size())}, {"History", n2(read("hist").size())}, {"Notes", n2(read("notes").size())}};
        for (int i = 0; i < 4; i++) {
            final int k = i;
            LinearLayout cell = new LinearLayout(this); cell.setOrientation(LinearLayout.VERTICAL); cell.setPadding(dp(12), dp(10), dp(8), dp(10));
            cell.addView(L(info[i][0], 10, fg)); LinearLayout.LayoutParams vl = new LinearLayout.LayoutParams(-2, -2); vl.topMargin = dp(4);
            cell.addView(D(info[i][1], 28, fg), vl);
            cell.setOnClickListener(v -> { if (k == 0) openSwitcher(false); else if (k == 3) openNotes(); else openLibrary(k == 2); }); press(cell);
            grid.addView(cell, new LinearLayout.LayoutParams(0, -2, 1f));
            if (i < 3) grid.addView(vline(fg), vlp());
        }
        col.addView(grid, top(14)); if (anim) slide(grid, idx++);
        TextView foot = L("No trackers \u00B7 No clutter \u00B7 " + Calendar.getInstance().get(Calendar.YEAR), 10, fg); foot.setAlpha(.6f);
        foot.setGravity(Gravity.CENTER); col.addView(foot, top(18));
        sv.addView(col); attachMotion(sv, col);
        home.addView(sv, new FrameLayout.LayoutParams(-1, -1));
        View frost = new View(this); frost.setClickable(false);
        int fr = wall ? 0 : (bgc & 0xFFFFFF);
        frost.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{fr | 0xD8000000, fr | 0x66000000, fr}));
        home.addView(frost, new FrameLayout.LayoutParams(-1, topInset + dp(30)));
    }

    // ================= tabs =================
    Tab cur() { return cur >= 0 && cur < tabs.size() ? tabs.get(cur) : null; }
    WebView web(Tab t) { if (t.web == null) { t.web = makeWeb(t); if (!t.url.isEmpty()) t.web.loadUrl(t.url); } return t.web; }

    void newTab(String url, boolean priv) {
        Tab t = new Tab(); t.priv = priv; tabs.add(t);
        if (priv) ach("private", 1);
        achSet("tabs3", tabs.size());
        select(tabs.size() - 1);
        if (url != null) load(url);
        if (switcher.getVisibility() == View.VISIBLE) hideOverlay(switcher);
    }

    void select(int i) {
        Tab p = cur(); if (p != null) snap(p);
        cur = i; showCurrent();
        content.setTranslationX(dp(40)); content.setAlpha(.4f);
        content.animate().setStartDelay(0).translationX(0).alpha(1f).setDuration(240).setInterpolator(new DecelerateInterpolator(2f)).start();
    }

    void showCurrent() {
        Tab t = cur(); content.removeAllViews();
        if (t.url.isEmpty()) { buildHome(t.priv, true); content.addView(home, new FrameLayout.LayoutParams(-1, -1)); setUrlText(""); }
        else { content.addView(web(t), new FrameLayout.LayoutParams(-1, -1)); setUrlText(t.url); }
        content.setBackgroundColor(t.url.isEmpty() ? pageBg(t.priv) : PAPER);
        bar.setVisibility(View.INVISIBLE); refreshUI();
        if (t.url.isEmpty() || !autoHide) showBars(); else hideSoon();
    }

    void refreshUI() {
        Tab t = cur(); if (t == null) return;
        nTabs.lb.setText("Tabs " + countTabs(t.priv));
        nBack.cell.setAlpha(!t.url.isEmpty() ? 1f : .3f);
        nFwd.cell.setAlpha(!t.url.isEmpty() && t.web != null && t.web.canGoForward() ? 1f : .3f);
        setNav(nHome, t.url.isEmpty());
        bar.setProgressTintList(ColorStateList.valueOf(t.priv ? PURPLE : accentColor()));
    }

    int countTabs(boolean priv) { int n = 0; for (Tab x : tabs) if (x.priv == priv) n++; return n; }

    void load(String raw) {
        if (raw == null || raw.trim().isEmpty()) return;
        Tab t = cur(); String u = fix(raw);
        t.url = u; if (t.web != null) t.web.loadUrl(u); else web(t); showCurrent(); endEdit();
    }

    void goBack() {
        Tab t = cur();
        if (t.web != null && t.web.canGoBack()) t.web.goBack(); else { t.url = ""; showCurrent(); }
    }

    void closeTab(int i) {
        Tab t = tabs.remove(i);
        if (!t.priv && t.url != null && t.url.startsWith("http")) { closedUrls.remove(t.url); closedUrls.push(t.url); while (closedUrls.size() > 10) closedUrls.removeLast(); }
        if (t.web != null) { ViewGroup p = (ViewGroup) t.web.getParent(); if (p != null) p.removeView(t.web); t.web.destroy(); }
        if (tabs.isEmpty()) { cur = -1; newTab(null, false); }
        else { if (i < cur) cur--; if (cur >= tabs.size()) cur = tabs.size() - 1; ensureVisibleCur(); }
        refreshBubbles();
    }

    void snap(Tab t) {
        try {
            if (t.web == null || t.url.isEmpty() || t.web.getWidth() == 0) return;
            Bitmap b = Bitmap.createBitmap(t.web.getWidth() / 3, t.web.getHeight() / 3, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b); c.scale(1 / 3f, 1 / 3f); t.web.draw(c); t.thumb = b;
        } catch (Throwable e) { }
    }

    // ================= tab switcher =================
    void openSwitcher(boolean priv) {
        endEdit(); Tab c = cur(); if (c != null) snap(c);
        swPriv = priv; buildSwitcher(); showOverlay(switcher);
    }

    void buildSwitcher() {
        switcher.removeAllViews();
        final int bgc = pageBg(swPriv), fg = pageFg(swPriv), acc = swPriv ? PURPLE : accentColor();
        switcher.setBackgroundColor(bgc);
        ScrollView sv = new ScrollView(this); sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), topInset + dp(10), dp(16), dp(110) + botInset);
        col.addView(header(fg, "Done", v -> hideOverlay(switcher)));
        LinearLayout tr = new LinearLayout(this); tr.setGravity(Gravity.BOTTOM);
        tr.addView(D(swPriv ? "Private" : "Tabs", 72, fg), new LinearLayout.LayoutParams(0, -2, 1f));
        tr.addView(D(n2(countTabs(swPriv)), 72, acc));
        col.addView(tr, top(10));
        LinearLayout seg = new LinearLayout(this); seg.setBackground(box(0, fg));
        for (int m = 0; m < 2; m++) {
            final boolean mode = m == 1; boolean sel = mode == swPriv;
            TextView c = L((mode ? "Private " : "Tabs ") + countTabs(mode), 14, sel ? bgc : fg); c.setGravity(Gravity.CENTER);
            c.setBackgroundColor(sel ? fg : 0); c.setOnClickListener(v -> { swPriv = mode; buildSwitcher(); }); press(c);
            seg.addView(c, new LinearLayout.LayoutParams(0, dp(46), 1f));
            if (m == 0) seg.addView(vline(fg), vlp());
        }
        col.addView(seg, top(14));
        ArrayList<Integer> idx = new ArrayList<>();
        for (int i = 0; i < tabs.size(); i++) if (tabs.get(i).priv == swPriv) idx.add(i);
        if (idx.isEmpty()) {
            TextView e = D(swPriv ? "No private\ntabs" : "No tabs", 40, fg); e.setAlpha(.35f); col.addView(e, top(40));
        }
        for (int k = 0; k < idx.size(); k += 2) {
            LinearLayout row = new LinearLayout(this);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, dp(240)); rp.topMargin = dp(10);
            for (int j = k; j < k + 2; j++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f); if (j % 2 == 1) lp.leftMargin = dp(10);
                if (j < idx.size()) { View c = tabCard(idx.get(j), j + 1, fg, bgc, acc); row.addView(c, lp); slide(c, j); }
                else row.addView(new View(this), lp);
            }
            col.addView(row, rp);
        }
        sv.addView(col); attachMotion(sv, col);
        switcher.addView(sv, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout bb = new LinearLayout(this); bb.setOrientation(LinearLayout.VERTICAL); bb.setBackgroundColor(bgc);
        bb.addView(vline(fg), hlp());
        LinearLayout br = new LinearLayout(this);
        TextView done = L("Done", 15, fg), nw = L("+ New", 15, on(acc)), all = L("Close all", 15, fg);
        done.setOnClickListener(v -> hideOverlay(switcher));
        nw.setOnClickListener(v -> { newTab(null, swPriv); startEdit(); });
        all.setOnClickListener(v -> {
            for (int i = tabs.size() - 1; i >= 0; i--) if (tabs.get(i).priv == swPriv) closeTab(i);
            if (switcher.getVisibility() == View.VISIBLE) buildSwitcher();
        });
        nw.setBackgroundColor(acc);
        TextView[] cs = {done, nw, all};
        for (int i = 0; i < 3; i++) {
            cs[i].setGravity(Gravity.CENTER); press(cs[i]);
            br.addView(cs[i], new LinearLayout.LayoutParams(0, dp(58), 1f));
            if (i < 2) br.addView(vline(fg), vlp());
        }
        bb.addView(br); bb.setPadding(0, 0, 0, botInset);
        switcher.addView(bb, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
    }

    View tabCard(final int i, int pos, int fg, int bgc, int acc) {
        Tab t = tabs.get(i);
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL);
        f.setBackground(box(swPriv && !oled ? 0xFF1E1E1E : (oled ? 0xFF0E0E0E : WHITE), fg));
        boolean sel = i == cur;
        FrameLayout tp = new FrameLayout(this); tp.setBackgroundColor(sel ? acc : fg);
        TextView pn = L(n2(pos), 12, sel ? on(acc) : bgc); FrameLayout.LayoutParams pp = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER_VERTICAL | Gravity.START);
        pp.leftMargin = dp(10); tp.addView(pn, pp);
        TextView x = L("\u2715", 13, sel ? on(acc) : bgc); x.setGravity(Gravity.CENTER);
        x.setOnClickListener(v -> { rejectH(); closeTab(i); if (switcher.getVisibility() == View.VISIBLE) buildSwitcher(); });
        tp.addView(x, new FrameLayout.LayoutParams(dp(34), -1, Gravity.END));
        if (!t.url.isEmpty() && !t.min) {
            TextView mn = L("\u2013", 16, sel ? on(acc) : bgc); mn.setGravity(Gravity.CENTER);
            mn.setOnClickListener(v -> { minimizeTab(tabs.get(i)); if (switcher.getVisibility() == View.VISIBLE) buildSwitcher(); });
            FrameLayout.LayoutParams mp = new FrameLayout.LayoutParams(dp(34), -1, Gravity.END); mp.rightMargin = dp(34);
            tp.addView(mn, mp);
        }
        f.addView(tp, new LinearLayout.LayoutParams(-1, dp(32)));
        ImageView iv = new ImageView(this); iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (t.thumb != null) iv.setImageBitmap(t.thumb); else iv.setBackgroundColor(oled || swPriv ? 0xFF1A1A1A : 0xFFE4E1DA);
        f.addView(iv, new LinearLayout.LayoutParams(-1, 0, 1f));
        f.addView(vline(fg), hlp());
        TextView title = L((t.min ? "\u2197 floating \u00B7 " : "") + (t.url.isEmpty() ? (t.priv ? "Private tab" : "New tab") : t.title), 12, fg);
        title.setSingleLine(true); title.setEllipsize(TextUtils.TruncateAt.END); title.setPadding(dp(10), dp(10), dp(10), dp(10));
        f.addView(title);
        f.setOnClickListener(v -> { Tab tt = tabs.get(i); hideOverlay(switcher); if (tt.min) restoreTab(tt); else select(i); }); press(f);
        return f;
    }

    // ================= library: bookmarks & history =================
    void openLibrary(boolean hist) { endEdit(); buildLibrary(hist); if (library.getVisibility() != View.VISIBLE) showOverlay(library); }

    void buildLibrary(final boolean hist) {
        library.removeAllViews(); libMode = ""; library.setPadding(0, 0, 0, 0); library.setBackgroundColor(PAPER);
        ScrollView sv = new ScrollView(this); sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), topInset + dp(10), dp(16), botInset + dp(40));
        col.addView(header(INK, "Done", v -> hideOverlay(library)));
        col.addView(D(hist ? "History" : "Bookmarks", 60, INK), top(10));
        final LinearLayout list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        if (hist) {
            LinearLayout sb = new LinearLayout(this); sb.setBackground(box(0, INK)); sb.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout sc = new LinearLayout(this); sc.setOrientation(LinearLayout.VERTICAL); sc.setPadding(dp(12), dp(6), dp(8), dp(6));
            sc.addView(L("Search", 9, ia(0x99)));
            final EditText q = new EditText(this); q.setBackground(null); q.setPadding(0, 0, 0, 0); q.setSingleLine(true);
            q.setTypeface(TF_L); q.setTextSize(17); q.setTextColor(INK); q.setHint("TYPE TO FILTER"); q.setHintTextColor(ia(0x66));
            q.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) { fillHistory(list, s.toString()); }
                @Override public void afterTextChanged(Editable s) { }
            });
            sc.addView(q, new LinearLayout.LayoutParams(-1, -2));
            sb.addView(sc, new LinearLayout.LayoutParams(0, -2, 1f)); sb.addView(vline(INK), new LinearLayout.LayoutParams(LW, dp(54)));
            TextView clr = L("Clear", 14, PAPER); clr.setBackgroundColor(INK); clr.setGravity(Gravity.CENTER);
            clr.setOnClickListener(v -> dlg().setTitle("Clear history?")
                .setPositiveButton("Clear", (d, w) -> { sp.edit().remove("hist").apply(); fillHistory(list, q.getText().toString()); })
                .setNegativeButton("Cancel", null).show());
            sb.addView(clr, new LinearLayout.LayoutParams(dp(84), dp(54)));
            col.addView(sb, top(14));
        } else {
            final Tab t = cur();
            if (t != null && !t.url.isEmpty() && !t.priv) {
                TextView add = L("+ Add this page", 16, PAPER); add.setBackgroundColor(INK); add.setGravity(Gravity.CENTER);
                add.setOnClickListener(v -> { ArrayList<String[]> l = read("bm"); l.add(0, new String[]{t.title, t.url}); write("bm", l); ach("bookmark", 1); buildLibrary(false); });
                press(add); col.addView(add, new LinearLayout.LayoutParams(-1, dp(54)) {{ topMargin = dp(14); }});
            }
        }
        col.addView(list, top(14));
        if (hist) fillHistory(list, ""); else fillBookmarks(list);
        sv.addView(col); attachMotion(sv, col);
        library.addView(sv, new FrameLayout.LayoutParams(-1, -1));
    }

    void fillBookmarks(final LinearLayout list) {
        list.removeAllViews();
        final ArrayList<String[]> l = read("bm");
        if (l.isEmpty()) { TextView e = D("Nothing\nsaved yet", 34, INK); e.setAlpha(.35f); list.addView(e); return; }
        LinearLayout p = new LinearLayout(this); p.setOrientation(LinearLayout.VERTICAL); p.setBackground(box(0, INK));
        for (int i = 0; i < l.size(); i++) {
            final int idx = i; final String[] e = l.get(i);
            LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
            TextView num = L(n2(i + 1), 12, INK); num.setGravity(Gravity.CENTER); r.addView(num, new LinearLayout.LayoutParams(dp(44), -2));
            LinearLayout mid = new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL); mid.setPadding(0, dp(12), dp(8), dp(12));
            TextView ti = D(e[0], 20, INK); ti.setSingleLine(true); ti.setEllipsize(TextUtils.TruncateAt.END); mid.addView(ti);
            TextView ho = L(hostOf(e[1]), 11, ia(0x99)); ho.setSingleLine(true); LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-2, -2); hl.topMargin = dp(4);
            mid.addView(ho, hl); r.addView(mid, new LinearLayout.LayoutParams(0, -2, 1f));
            TextView x = L("\u2715", 14, PAPER); x.setBackgroundColor(INK); x.setGravity(Gravity.CENTER);
            x.setOnClickListener(v -> { l.remove(idx); write("bm", l); fillBookmarks(list); });
            r.addView(x, new LinearLayout.LayoutParams(dp(52), dp(64)));
            r.setOnClickListener(v -> { hideOverlay(library); load(e[1]); }); press(r);
            p.addView(r); if (i < l.size() - 1) p.addView(vline(INK), hlp());
        }
        list.addView(p);
    }

    void fillHistory(final LinearLayout list, String filter) {
        list.removeAllViews();
        ArrayList<String[]> l = read("hist");
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        long today = c.getTimeInMillis(), yest = today - 86400000L;
        String f = filter.toLowerCase(), last = ""; int n = 0;
        for (final String[] e : l) {
            if (!f.isEmpty() && !(e[0].toLowerCase().contains(f) || e[1].toLowerCase().contains(f))) continue;
            long ts = 0; try { if (e.length > 2) ts = Long.parseLong(e[2]); } catch (Exception x) { }
            String g = ts >= today ? "Today" : ts >= yest ? "Yesterday" : "Earlier";
            if (!g.equals(last)) {
                TextView h = L(g, 12, PAPER); h.setBackgroundColor(INK); h.setPadding(dp(12), dp(7), dp(12), dp(7));
                list.addView(h, top(n == 0 ? 0 : 14)); last = g;
            }
            n++;
            LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL); r.setBackground(box(0, INK));
            TextView num = L(n2(n), 12, INK); num.setGravity(Gravity.CENTER); r.addView(num, new LinearLayout.LayoutParams(dp(44), -2));
            LinearLayout mid = new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL); mid.setPadding(0, dp(10), dp(10), dp(10));
            TextView ti = D(e[0], 19, INK); ti.setSingleLine(true); ti.setEllipsize(TextUtils.TruncateAt.END); mid.addView(ti);
            TextView ho = L(hostOf(e[1]), 11, ia(0x99)); ho.setSingleLine(true); LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-2, -2); hl.topMargin = dp(3);
            mid.addView(ho, hl); r.addView(mid, new LinearLayout.LayoutParams(0, -2, 1f));
            r.setOnClickListener(v -> { hideOverlay(library); load(e[1]); });
            r.setOnLongClickListener(v -> {
                ArrayList<String[]> all = read("hist");
                for (int i = all.size() - 1; i >= 0; i--) if (all.get(i)[1].equals(e[1])) all.remove(i);
                write("hist", all); list.removeView(r); return true;
            });
            press(r); LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2); rp.topMargin = -LW; list.addView(r, rp);
        }
        if (n == 0) { TextView e = D("Nothing\nhere yet", 34, INK); e.setAlpha(.35f); list.addView(e); }
    }

    // ================= menu & settings =================
    LinearLayout panel(int stroke) { LinearLayout p = new LinearLayout(this); p.setOrientation(LinearLayout.VERTICAL); p.setBackground(box(0, stroke)); return p; }

    void addRow(LinearLayout p, boolean last, int num, String name, String state, View.OnClickListener l) {
        LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
        TextView n = L(n2(num), 12, INK); n.setGravity(Gravity.CENTER); r.addView(n, new LinearLayout.LayoutParams(dp(44), -2));
        r.addView(D(name, 26, INK), new LinearLayout.LayoutParams(0, -2, 1f));
        if (state != null) {
            boolean onS = state.equals("On");
            TextView s = L(state, 13, onS ? PAPER : INK); s.setGravity(Gravity.CENTER); s.setBackgroundColor(onS ? INK : 0);
            s.setPadding(dp(12), dp(8), dp(12), dp(8));
            if (!onS) s.setBackground(box(0, INK));
            LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-2, -2); sl.rightMargin = dp(12); r.addView(s, sl);
        } else {
            ImageView a = new ImageView(this); a.setImageResource(R.drawable.ic_arrow); a.setColorFilter(INK);
            LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(dp(22), dp(22)); al.rightMargin = dp(14); r.addView(a, al);
        }
        r.setOnClickListener(l); press(r);
        p.addView(r, new LinearLayout.LayoutParams(-1, dp(62)));
        if (!last) p.addView(vline(INK), hlp());
    }

    void openMenu() { endEdit(); buildMenu(); if (library.getVisibility() != View.VISIBLE) showOverlay(library); }

    void buildMenu() {
        library.removeAllViews(); libMode = ""; library.setPadding(0, 0, 0, 0); library.setBackgroundColor(PAPER);
        final Tab t = cur();
        ScrollView sv = new ScrollView(this); sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), topInset + dp(10), dp(16), botInset + dp(40));
        col.addView(header(INK, "Done", v -> hideOverlay(library)));
        col.addView(D("Menu", 80, INK), top(10));
        LinearLayout p = panel(INK);
        addRow(p, false, 1, "New tab", null, v -> { hideOverlay(library); newTab(null, false); startEdit(); });
        addRow(p, false, 2, "Private tab", null, v -> { hideOverlay(library); newTab(null, true); startEdit(); });
        addRow(p, false, 3, "Notes", null, v -> { hideOverlay(library); openNotes(); });
        addRow(p, false, 4, "VPN", vpnUp ? "On" : "Off", v -> buildVpn());
        addRow(p, false, 5, "AI assistant", null, v -> buildAi());
        addRow(p, false, 6, "Minimize tab", null, v -> { hideOverlay(library); minimizeTab(cur()); });
        addRow(p, false, 7, "Games", null, v -> { hideOverlay(library); hnd.postDelayed(() -> openGames(), 300); });
        addRow(p, false, 8, "Maps", null, v -> { hideOverlay(library); hnd.postDelayed(() -> openMaps(), 300); });
        addRow(p, false, 9, "MET", null, v -> { hideOverlay(library); hnd.postDelayed(() -> openMet(), 300); });
        addRow(p, false, 10, "Music", null, v -> { hideOverlay(library); hnd.postDelayed(() -> openMusic(), 300); });
        addRow(p, false, 11, "Awards", achDoneCount() + "/" + ACH.length, v -> buildAchievements());
        addRow(p, false, 12, "Bookmarks", null, v -> { buildLibrary(false); });
        addRow(p, false, 13, "History", null, v -> { buildLibrary(true); });
        addRow(p, false, 14, "Add bookmark", null, v -> {
            if (t.url.isEmpty() || t.priv) { toast("Open a normal page first"); return; }
            ArrayList<String[]> l = read("bm"); l.add(0, new String[]{t.title, t.url}); write("bm", l); toast("Bookmarked"); ach("bookmark", 1);
        });
        addRow(p, false, 15, "Share page", null, v -> {
            if (t.url.isEmpty()) { toast("Open a page first"); return; }
            Intent s = new Intent(Intent.ACTION_SEND); s.setType("text/plain"); s.putExtra(Intent.EXTRA_TEXT, t.url);
            startActivity(Intent.createChooser(s, "Share"));
        });
        addRow(p, false, 16, "Reader mode", null, v -> { hideOverlay(library); hnd.postDelayed(() -> openReader(), 300); });
        addRow(p, false, 17, "Find in page", null, v -> { hideOverlay(library); hnd.postDelayed(() -> openFind(), 300); });
        addRow(p, false, 18, "Save as PDF", null, v -> { hideOverlay(library); hnd.postDelayed(() -> printPage(), 300); });
        addRow(p, false, 19, "Reopen closed tab", closedUrls.isEmpty() ? null : String.valueOf(closedUrls.size()), v -> {
            if (closedUrls.isEmpty()) { toast("No closed tabs"); return; }
            hideOverlay(library); newTab(closedUrls.pop(), false);
        });
        addRow(p, false, 20, "Desktop site", t.desktop ? "On" : "Off", v -> {
            t.desktop = !t.desktop;
            if (t.web != null) { t.web.getSettings().setUserAgentString(t.desktop ? DESKTOP_UA : chromeUA()); if (!t.url.isEmpty()) t.web.reload(); }
            buildMenu();
        });
        addRow(p, false, 21, "Ad block", blockAds ? "On" : "Off", v -> { blockAds = !blockAds; sp.edit().putBoolean("ads", blockAds).apply(); applyAdsAll(); buildMenu(); });
        addRow(p, false, 22, "Settings", null, v -> buildSettings());
        addRow(p, true, 23, "Clear data", null, v -> {
            CookieManager.getInstance().removeAllCookies(null); WebStorage.getInstance().deleteAllData();
            for (Tab x : tabs) if (x.web != null) x.web.clearCache(true);
            sp.edit().remove("hist").apply(); toast("Cleared");
        });
        col.addView(p, top(14));
        sv.addView(col); attachMotion(sv, col);
        library.addView(sv, new FrameLayout.LayoutParams(-1, -1));
    }

    TextView sectionLabel(String s) { TextView l = L(s, 12, INK); l.setPadding(0, dp(22), 0, dp(8)); return l; }

    void buildSettings() {
        library.removeAllViews(); libMode = ""; library.setPadding(0, 0, 0, 0); library.setBackgroundColor(PAPER);
        final int acc = accentColor();
        ScrollView sv = new ScrollView(this); sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), topInset + dp(10), dp(16), botInset + dp(40));
        col.addView(header(INK, "Back", v -> buildMenu()));
        col.addView(D("Settings", 64, INK), top(10));

        col.addView(sectionLabel("Wallpaper (home page)"));
        final ArrayList<String> wl = wallList(); final int wsel = sp.getInt("wall_sel", -1); final boolean wshuf = sp.getBoolean("wall_shuf", false);
        HorizontalScrollView wscroll = new HorizontalScrollView(this); wscroll.setHorizontalScrollBarEnabled(false);
        LinearLayout wrow = new LinearLayout(this);
        for (int i = 0; i < wl.size(); i++) {
            final int k = i;
            FrameLayout th = new FrameLayout(this);
            ImageView tiv = new ImageView(this); tiv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Bitmap tb = decodeImg(new File(getFilesDir(), wl.get(i)), 240); if (tb != null) tiv.setImageBitmap(tb);
            th.addView(tiv, new FrameLayout.LayoutParams(-1, -1));
            GradientDrawable ring = box(0, INK); if (k == wsel && !wshuf) ring.setStroke(LW * 3, acc);
            th.setForeground(ring);
            TextView tx = L("\u2715", 11, PAPER); tx.setBackgroundColor(INK); tx.setGravity(Gravity.CENTER);
            tx.setOnClickListener(v -> {
                ArrayList<String> l = wallList(); if (k >= l.size()) return;
                new File(getFilesDir(), l.get(k)).delete(); l.remove(k); saveWalls(l);
                int sel = sp.getInt("wall_sel", -1); if (sel == k) sel = -1; else if (sel > k) sel--;
                sp.edit().putInt("wall_sel", sel).apply(); wallKey = null; rejectH(); rebuildHome(); buildSettings();
            });
            th.addView(tx, new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.TOP | Gravity.END));
            th.setOnClickListener(v -> {
                sp.edit().putInt("wall_sel", k).putBoolean("wall_shuf", false).apply(); wallKey = null; confirmH(); rebuildHome(); buildSettings();
            });
            press(th);
            LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(dp(84), dp(84)); tl.rightMargin = dp(8); wrow.addView(th, tl);
        }
        TextView addT = D("+", 34, INK); addT.setGravity(Gravity.CENTER); addT.setBackground(box(0, INK));
        addT.setOnClickListener(v -> pickWalls()); press(addT);
        wrow.addView(addT, new LinearLayout.LayoutParams(dp(84), dp(84)));
        wscroll.addView(wrow); col.addView(wscroll, new LinearLayout.LayoutParams(-1, -2));
        col.addView(slider("Darken", "wall_dim", 85, 35), top(14));
        col.addView(slider("Blur", "wall_blur", 24, 0), top(8));
        LinearLayout wp = panel(INK);
        addRow(wp, false, 1, "Add pictures", null, v -> pickWalls());
        addRow(wp, false, 2, "Shuffle wallpapers", wshuf ? "On" : "Off", v -> {
            sp.edit().putBoolean("wall_shuf", !sp.getBoolean("wall_shuf", false)).apply(); wallKey = null; confirmH(); rebuildHome(); buildSettings();
        });
        addRow(wp, true, 3, "No wallpaper", null, v -> {
            sp.edit().putInt("wall_sel", -1).putBoolean("wall_shuf", false).apply(); wallKey = null; toast("Wallpaper off"); rebuildHome(); buildSettings();
        });
        col.addView(wp, top(12));

        col.addView(sectionLabel("Hero card photo"));
        LinearLayout ph = new LinearLayout(this); ph.setBackground(box(0, INK));
        TextView choose = L("Choose photo", 14, on(acc)); choose.setBackgroundColor(acc);
        TextView reset = L("Reset", 14, INK);
        TextView[] pc = {choose, reset};
        choose.setOnClickListener(v -> pickBg());
        reset.setOnClickListener(v -> { new File(getFilesDir(), "home_bg.jpg").delete(); homeBg = null; Tab ct = cur(); if (ct != null && ct.url.isEmpty()) buildHome(ct.priv, false); toast("Photo reset"); });
        for (int i = 0; i < 2; i++) { pc[i].setGravity(Gravity.CENTER); press(pc[i]); ph.addView(pc[i], new LinearLayout.LayoutParams(0, dp(52), 1f)); if (i == 0) ph.addView(vline(INK), vlp()); }
        col.addView(ph, new LinearLayout.LayoutParams(-1, -2));

        col.addView(sectionLabel("Accent colour"));
        LinearLayout sw = new LinearLayout(this);
        for (int i = 0; i < ACC.length; i++) {
            final int k = i; boolean sel = i == sp.getInt("acc", 0);
            TextView c = D(sel ? "\u2713" : "", 22, on(ACC[i])); c.setGravity(Gravity.CENTER);
            GradientDrawable g = box(ACC[i], INK); if (sel) g.setStroke(LW * 3, INK);
            c.setBackground(g); press(c);
            c.setOnClickListener(v -> { ach("accent", 1); sp.edit().putInt("acc", k).apply(); refreshUI(); Tab ct = cur(); if (ct != null && ct.url.isEmpty()) buildHome(ct.priv, false); buildSettings(); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1f); lp.rightMargin = i < ACC.length - 1 ? dp(6) : 0;
            sw.addView(c, lp);
        }
        col.addView(sw, new LinearLayout.LayoutParams(-1, -2));

        col.addView(sectionLabel("Account"));
        LinearLayout acp = panel(INK);
        addRow(acp, false, 1, "Google account", googleSignedIn() ? "Signed in" : "Sign in", v -> googleAccount());
        addRow(acp, true, 2, "AI keys", null, v -> buildAiKeys());
        col.addView(acp, new LinearLayout.LayoutParams(-1, -2));

        col.addView(sectionLabel("Behaviour"));
        LinearLayout p = panel(INK);
        addRow(p, false, 1, "Touch ripple", sp.getBoolean("ripple", true) ? "On" : "Off", v -> toggle("ripple"));
        addRow(p, false, 2, "Motion blur", sp.getBoolean("mblur", true) ? "On" : "Off", v -> toggle("mblur"));
        addRow(p, false, 3, "Hide bar on pages", sp.getBoolean("autohide", true) ? "On" : "Off", v -> toggle("autohide"));
        addRow(p, false, 4, "Background play", sp.getBoolean("bgplay", true) ? "On" : "Off", v -> toggle("bgplay"));
        addRow(p, false, 5, "Theme", oled ? "OLED" : mini ? "Minimal" : "Light", v -> {
            int th2 = ((oled ? 1 : mini ? 2 : 0) + 1) % 3;
            if (th2 == 1) ach("theme", 1); if (th2 == 2) ach("minimal", 1);
            sp.edit().putInt("theme", th2).putBoolean("oled", th2 == 1).apply(); recreate();
        });
        addRow(p, false, 6, "Dark pages", sp.getBoolean("darkpages", true) ? "On" : "Off", v -> toggle("darkpages"));
        addRow(p, false, 7, "Haptics", sp.getBoolean("haptic", true) ? "On" : "Off", v -> toggle("haptic"));
        addRow(p, false, 8, "Search engine", ENGINES[eng()][0], v -> { sp.edit().putInt("se", (eng() + 1) % ENGINES.length).apply(); buildSettings(); });
        addRow(p, false, 9, "Float on restore", new String[]{"Ask", "Always", "Never"}[sp.getInt("min_mode", 0) % 3], v -> { sp.edit().putInt("min_mode", (sp.getInt("min_mode", 0) + 1) % 3).apply(); buildSettings(); });
        addRow(p, false, 10, "Auto update check", sp.getBoolean("autoupd", true) ? "On" : "Off", v -> toggle("autoupd"));
        addRow(p, false, 11, "Check for updates", "v" + appVersion(), v -> checkUpdate(true));
        addRow(p, true, 12, "Replay intro", null, v -> { hideOverlay(library); hnd.postDelayed(() -> showIntro(false), 350); });
        col.addView(p, new LinearLayout.LayoutParams(-1, -2));
        sv.addView(col); attachMotion(sv, col);
        library.addView(sv, new FrameLayout.LayoutParams(-1, -1));
    }

    void toggle(String key) {
        confirmH();
        sp.edit().putBoolean(key, !sp.getBoolean(key, true)).apply();
        rippleOn = sp.getBoolean("ripple", true); blurOn = sp.getBoolean("mblur", true); autoHide = sp.getBoolean("autohide", true); hapticOn = sp.getBoolean("haptic", true);
        confirmH();
        SWebView.keep = sp.getBoolean("bgplay", true);
        if (!autoHide) { hnd.removeCallbacks(hideRun); revealDock(); }
        buildSettings();
    }

    // ================= notes (swipe right to open) =================
    long pl(String v) { try { return Long.parseLong(v); } catch (Exception e) { return 0; } }

    String when(String ts) { long t = pl(ts); return t == 0 ? "" : new SimpleDateFormat("MMM d \u00B7 h:mm a", Locale.getDefault()).format(new Date(t)); }

    void openNotes() { endEdit(); prepareNotes(); setNotes(true); }

    void prepareNotes() {
        int W = getResources().getDisplayMetrics().widthPixels;
        buildNotesList(); notesPanel.setVisibility(View.VISIBLE); if (!notesOpen) notesPanel.setTranslationX(-W);
    }

    void setNotes(boolean open) {
        int W = getResources().getDisplayMetrics().widthPixels;
        notesPanel.animate().cancel();
        if (open) {
            notesOpen = true; notesPanel.setVisibility(View.VISIBLE);
            notesPanel.animate().setStartDelay(0).translationX(0).setDuration(280).setInterpolator(new DecelerateInterpolator(2f)).start();
            confirmH();
        } else {
            saveCurrentNote(); notesOpen = false;
            ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(notesPanel.getWindowToken(), 0);
            notesPanel.animate().setStartDelay(0).translationX(-W).setDuration(240).setInterpolator(new AccelerateInterpolator())
                .withEndAction(() -> { if (!notesOpen) { notesPanel.setVisibility(View.GONE); noteEditing = false; } }).start();
            softTick();
        }
    }

    void buildNotesList() {
        notesPanel.removeAllViews(); noteEditing = false; curNote = null; noteTitle = null; noteBody = null;
        notesPanel.setBackgroundColor(PAPER);
        ScrollView sv = new ScrollView(this); sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), topInset + dp(10), dp(16), dp(60));
        col.addView(header(INK, "Close", v -> setNotes(false)));
        final ArrayList<String[]> l = read("notes");
        Collections.sort(l, (x, y) -> {
            int px = "1".equals(x[4]) ? 1 : 0, py = "1".equals(y[4]) ? 1 : 0;
            return px != py ? py - px : Long.compare(pl(y[5]), pl(x[5]));
        });
        LinearLayout tr = new LinearLayout(this); tr.setGravity(Gravity.BOTTOM);
        tr.addView(D("Notes", 72, INK), new LinearLayout.LayoutParams(0, -2, 1f));
        tr.addView(D(n2(l.size()), 72, accentColor()));
        col.addView(tr, top(10));
        LinearLayout ar = new LinearLayout(this); ar.setBackground(box(0, INK));
        TextView nw = L("+ New note", 15, PAPER), pg = L("+ This page", 15, INK);
        nw.setBackgroundColor(INK); nw.setGravity(Gravity.CENTER); pg.setGravity(Gravity.CENTER);
        nw.setOnClickListener(v -> buildNoteEditor(null));
        pg.setOnClickListener(v -> {
            Tab t = cur(); if (t == null || t.url.isEmpty()) { toast("Open a page first"); return; }
            String id = String.valueOf(System.currentTimeMillis());
            ArrayList<String[]> all = read("notes");
            all.add(0, new String[]{id, t.title, t.url, "0", "0", id}); write("notes", all);
            confirmH(); buildNotesList();
        });
        press(nw); press(pg);
        ar.addView(nw, new LinearLayout.LayoutParams(0, dp(52), 1f)); ar.addView(vline(INK), vlp());
        ar.addView(pg, new LinearLayout.LayoutParams(0, dp(52), 1f));
        col.addView(ar, top(14));
        if (l.isEmpty()) {
            TextView e = D("No notes\nyet", 40, INK); e.setAlpha(.35f); col.addView(e, top(36));
            TextView h = L("Swipe right anywhere to open notes", 12, INK); h.setAlpha(.6f); col.addView(h, top(10));
        }
        int idx = 0;
        for (final String[] n : l) {
            int fill = NCOL[(int) (pl(n[3]) % NCOL.length)], tc = on(fill);
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(14));
            c.setBackground(box(fill, (fill == WHITE || fill == PAPER) ? INK : 0));
            LinearLayout tp = new LinearLayout(this);
            tp.addView(L(when(n[5]), 11, tc), new LinearLayout.LayoutParams(0, -2, 1f));
            if (!noteImgs(n).isEmpty()) { TextView pc = L(noteImgs(n).size() + " pic  ", 11, tc); tp.addView(pc); }
            if ("1".equals(n[4])) tp.addView(L("\u2605 Pinned", 11, tc));
            c.addView(tp);
            TextView ti = D(n[1].isEmpty() ? "Untitled" : n[1], 28, tc); ti.setSingleLine(true); ti.setEllipsize(TextUtils.TruncateAt.END);
            c.addView(ti, top(6));
            if (!n[2].isEmpty()) {
                TextView bd = L(n[2].replace("\n", " "), 13, tc); bd.setMaxLines(2); bd.setEllipsize(TextUtils.TruncateAt.END); bd.setAlpha(.85f);
                c.addView(bd, top(6));
            }
            c.setOnClickListener(v -> buildNoteEditor(n)); press(c);
            c.setOnLongClickListener(v -> {
                hap(HapticFeedbackConstants.LONG_PRESS);
                dlg().setTitle("Delete note?").setPositiveButton("Delete", (d, w) -> {
                    ArrayList<String[]> all = read("notes");
                    for (String im0 : noteImgs(n)) new File(getFilesDir(), im0).delete();
                    for (int i = all.size() - 1; i >= 0; i--) if (all.get(i)[0].equals(n[0])) all.remove(i);
                    write("notes", all); rejectH(); buildNotesList();
                }).setNegativeButton("Cancel", null).show();
                return true;
            });
            col.addView(c, top(10)); slide(c, idx++);
        }
        sv.addView(col); attachMotion(sv, col);
        notesPanel.addView(sv, new FrameLayout.LayoutParams(-1, -1));
    }

    // ================= note pictures & links =================
    ArrayList<String> noteImgs(String[] n) {
        ArrayList<String> l = new ArrayList<>();
        if (n.length > 6 && n[6] != null && !n[6].isEmpty()) for (String x : n[6].split("\\|")) if (!x.isEmpty()) l.add(x);
        return l;
    }

    String[] normNote(String[] n) {
        if (n.length >= 7) return n;
        String[] r = java.util.Arrays.copyOf(n, 7); r[6] = ""; return r;
    }

    void refreshNoteLinks(int tc) {
        if (noteLinkRow == null || noteBody == null) return;
        noteLinkRow.removeAllViews();
        java.util.LinkedHashSet<String> urls = new java.util.LinkedHashSet<>();
        java.util.regex.Matcher m = Patterns.WEB_URL.matcher(noteBody.getText());
        while (m.find() && urls.size() < 8) urls.add(m.group());
        for (final String u : urls) {
            String label = u.replaceFirst("(?i)^https?://(www\\.)?", ""); if (label.length() > 34) label = label.substring(0, 34) + "\u2026";
            TextView c = L("\u2192 " + label, 12, tc); c.setBackground(box(0, tc)); c.setPadding(dp(12), dp(9), dp(12), dp(9)); c.setSingleLine(true);
            c.setOnClickListener(v -> openNoteLink(u)); press(c);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.rightMargin = dp(8); lp.topMargin = dp(6); noteLinkRow.addView(c, lp);
        }
        noteLinkScroll.setVisibility(urls.isEmpty() ? View.GONE : View.VISIBLE);
    }

    void openNoteLink(String url) {
        final String u = url.matches("(?i)^[a-z][a-z0-9+.-]*://.*") ? url : "http://" + url;
        saveCurrentNote(); ach("note_link", 1); setNotes(false);
        hnd.postDelayed(() -> newTab(u, false), 330);
    }

    void showNoteImage(String file) {
        Bitmap b = decodeImg(new File(getFilesDir(), file), 2000); if (b == null) return;
        final android.app.Dialog d = new android.app.Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        ImageView iv = new ImageView(this); iv.setImageBitmap(b); iv.setScaleType(ImageView.ScaleType.FIT_CENTER); iv.setBackgroundColor(Color.BLACK);
        iv.setOnClickListener(v -> d.dismiss()); d.setContentView(iv); d.show();
    }

    void pickNoteImages() {
        Intent it = new Intent(Intent.ACTION_GET_CONTENT); it.setType("image/*"); it.addCategory(Intent.CATEGORY_OPENABLE);
        it.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(Intent.createChooser(it, "Add pictures to note"), 95);
    }

    void addNoteImages(ArrayList<Uri> us) {
        final String[] n = curNote; if (n == null || us.isEmpty() || n.length < 7) return;
        saveCurrentNote();
        final int total = Math.min(us.size(), 8); final AtomicInteger left = new AtomicInteger(total);
        for (int i = 0; i < total; i++) {
            final String name = "note_" + n[0] + "_" + System.currentTimeMillis() + "_" + i + ".jpg";
            saveImage(us.get(i), name, 1600, () -> {
                ArrayList<String> l = noteImgs(n); l.add(name); n[6] = TextUtils.join("|", l);
                if (left.decrementAndGet() == 0) {
                    n[5] = String.valueOf(System.currentTimeMillis()); persistNote(n); ach("note_pic", 1);
                    toast(total > 1 ? total + " pictures added" : "Picture added");
                    if (noteEditing && notesOpen && curNote == n) buildNoteEditor(n);
                }
            });
        }
    }

    void buildNoteEditor(String[] note) {
        final boolean isNew = note == null;
        final String[] n = isNew ? new String[]{String.valueOf(System.currentTimeMillis()), "", "", "0", "0", String.valueOf(System.currentTimeMillis()), ""} : normNote(note);
        curNote = n; noteEditing = true;
        final int fill = NCOL[(int) (pl(n[3]) % NCOL.length)], tc = on(fill);
        notesPanel.removeAllViews(); notesPanel.setBackgroundColor(fill);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), topInset + dp(10), dp(16), 0);
        col.addView(header(tc, "Done", v -> { saveCurrentNote(); buildNotesList(); }));
        TextWatcher tw = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { hnd.removeCallbacks(noteSave); hnd.postDelayed(noteSave, 600); }
            @Override public void afterTextChanged(Editable s) { }
        };
        noteTitle = new EditText(this); noteTitle.setBackground(null); noteTitle.setPadding(0, 0, 0, 0);
        noteTitle.setTypeface(TF_D); noteTitle.setTextScaleX(dScale); noteTitle.setTextSize(44); noteTitle.setTextColor(tc);
        noteTitle.setIncludeFontPadding(false); noteTitle.setLineSpacing(0, mini ? 1f : .86f); noteTitle.setAllCaps(!mini);
        noteTitle.setHint("TITLE"); noteTitle.setHintTextColor((tc & 0xFFFFFF) | 0x55000000); noteTitle.setText(n[1]);
        noteTitle.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        noteTitle.addTextChangedListener(tw);
        col.addView(noteTitle, top(14));
        LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(-1, LW); ll.topMargin = dp(12); col.addView(vline(tc), ll);
        L(when(n[5]), 11, tc);
        TextView dt = L(when(n[5]) + ("1".equals(n[4]) ? "  \u2605 pinned" : ""), 11, tc); dt.setAlpha(.7f); col.addView(dt, top(8));
        noteBody = new EditText(this); noteBody.setBackground(null); noteBody.setPadding(0, dp(10), 0, dp(10)); noteBody.setGravity(Gravity.TOP);
        noteBody.setTypeface(Typeface.create("sans-serif-condensed", Typeface.NORMAL)); noteBody.setTextSize(19); noteBody.setTextColor(tc);
        noteBody.setHint("WRITE SOMETHING\u2026"); noteBody.setHintTextColor((tc & 0xFFFFFF) | 0x55000000); noteBody.setText(n[2]);
        noteBody.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        noteBody.addTextChangedListener(tw);
        noteBody.setLinkTextColor(tc);
        Linkify.addLinks(noteBody.getText(), Linkify.WEB_URLS);
        noteBody.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                for (URLSpan us : s.getSpans(0, s.length(), URLSpan.class)) s.removeSpan(us);
                Linkify.addLinks(s, Linkify.WEB_URLS); refreshNoteLinks(tc);
            }
        });
        final float[] dn = new float[2]; final long[] dtm = new long[1];
        noteBody.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) { dn[0] = e.getX(); dn[1] = e.getY(); dtm[0] = e.getEventTime(); }
            else if (e.getAction() == MotionEvent.ACTION_UP && e.getEventTime() - dtm[0] < 300 && Math.abs(e.getX() - dn[0]) < dp(10) && Math.abs(e.getY() - dn[1]) < dp(10)) {
                int off = noteBody.getOffsetForPosition(e.getX(), e.getY());
                URLSpan[] sp2 = noteBody.getText().getSpans(off, off, URLSpan.class);
                if (sp2.length > 0) { openNoteLink(sp2[0].getURL()); return true; }
            }
            return false;
        });
        col.addView(noteBody, new LinearLayout.LayoutParams(-1, 0, 1f));
        noteLinkScroll = new HorizontalScrollView(this); noteLinkScroll.setHorizontalScrollBarEnabled(false);
        noteLinkRow = new LinearLayout(this); noteLinkScroll.addView(noteLinkRow);
        col.addView(noteLinkScroll, new LinearLayout.LayoutParams(-1, -2));
        refreshNoteLinks(tc);
        ArrayList<String> imgs = noteImgs(n);
        if (!imgs.isEmpty()) {
            HorizontalScrollView ihs = new HorizontalScrollView(this); ihs.setHorizontalScrollBarEnabled(false);
            LinearLayout ir = new LinearLayout(this);
            for (final String im : imgs) {
                FrameLayout th = new FrameLayout(this); th.setBackground(box(0, tc));
                ImageView iv = new ImageView(this); iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Bitmap tb = decodeImg(new File(getFilesDir(), im), 240); if (tb != null) iv.setImageBitmap(tb);
                th.addView(iv, new FrameLayout.LayoutParams(-1, -1));
                TextView xb = L("\u2715", 11, WHITE); xb.setBackgroundColor(0xCC000000); xb.setGravity(Gravity.CENTER);
                xb.setOnClickListener(v -> {
                    new File(getFilesDir(), im).delete(); ArrayList<String> l2 = noteImgs(n); l2.remove(im); n[6] = TextUtils.join("|", l2);
                    saveCurrentNote(); rejectH(); buildNoteEditor(n);
                });
                th.addView(xb, new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.TOP | Gravity.END));
                th.setOnClickListener(v -> showNoteImage(im)); press(th);
                LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(dp(88), dp(88)); tl.rightMargin = dp(8); tl.topMargin = dp(8); ir.addView(th, tl);
            }
            ihs.addView(ir); col.addView(ihs, new LinearLayout.LayoutParams(-1, -2));
        }
        col.addView(vline(tc), hlp());
        LinearLayout bar2 = new LinearLayout(this);
        String[] labels = {"1".equals(n[4]) ? "Unpin" : "Pin", "Colour", "Photo", "Share", "Delete"};
        for (int i = 0; i < 5; i++) {
            final int k = i;
            TextView c = L(labels[i], 13, tc); c.setGravity(Gravity.CENTER); press(c);
            c.setOnClickListener(v -> {
                saveCurrentNote();
                if (k == 0) { n[4] = "1".equals(n[4]) ? "0" : "1"; confirmH(); persistNote(n); buildNoteEditor(n); }
                else if (k == 1) { n[3] = String.valueOf((pl(n[3]) + 1) % NCOL.length); persistNote(n); buildNoteEditor(n); }
                else if (k == 2) { pickNoteImages(); }
                else if (k == 3) {
                    Intent s = new Intent(Intent.ACTION_SEND); s.setType("text/plain");
                    s.putExtra(Intent.EXTRA_TEXT, (n[1].isEmpty() ? "" : n[1] + "\n\n") + n[2]); startActivity(Intent.createChooser(s, "Share note"));
                } else {
                    dlg().setTitle("Delete note?").setPositiveButton("Delete", (d, w) -> {
                        ArrayList<String[]> all = read("notes");
                        for (String im0 : noteImgs(n)) new File(getFilesDir(), im0).delete();
                        for (int j = all.size() - 1; j >= 0; j--) if (all.get(j)[0].equals(n[0])) all.remove(j);
                        write("notes", all); rejectH(); buildNotesList();
                    }).setNegativeButton("Cancel", null).show();
                }
            });
            bar2.addView(c, new LinearLayout.LayoutParams(0, dp(56), 1f));
            if (i < 4) bar2.addView(vline(tc), vlp());
        }
        col.addView(bar2);
        notesPanel.addView(col, new FrameLayout.LayoutParams(-1, -1));
        if (isNew) {
            noteTitle.requestFocus();
            ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(noteTitle, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    void persistNote(String[] n) {
        ArrayList<String[]> l = read("notes"); int at = -1;
        for (int i = 0; i < l.size(); i++) if (l.get(i)[0].equals(n[0])) at = i;
        if (n[1].isEmpty() && n[2].trim().isEmpty() && noteImgs(n).isEmpty()) { if (at >= 0) { l.remove(at); write("notes", l); } return; }
        if (at >= 0) l.set(at, n); else l.add(0, n);
        write("notes", l);
    }

    void saveCurrentNote() {
        hnd.removeCallbacks(noteSave);
        if (!noteEditing || curNote == null || noteTitle == null || noteBody == null) return;
        String t = noteTitle.getText().toString().trim(), b = noteBody.getText().toString();
        if (!t.equals(curNote[1]) || !b.equals(curNote[2])) curNote[5] = String.valueOf(System.currentTimeMillis());
        curNote[1] = t; curNote[2] = b; persistNote(curNote);
        if (!t.isEmpty() || !b.trim().isEmpty()) ach("note", 1);
    }

    // ================= AI assistants (ChatGPT, Claude, Gemini, Grok, Perplexity) =================
    // {name, id, default model, endpoint, web url, key page}
    static final String[][] AIS = {
        {"ChatGPT", "openai", "gpt-4o-mini", "https://api.openai.com/v1/chat/completions", "https://chatgpt.com/?q=", "https://platform.openai.com/api-keys"},
        {"Claude", "anthropic", "claude-sonnet-5-5", "https://api.anthropic.com/v1/messages", "https://claude.ai/new?q=", "https://console.anthropic.com/settings/keys"},
        {"Gemini", "gemini", "gemini-2.5-flash", "https://generativelanguage.googleapis.com/v1beta/models/", "https://gemini.google.com/app", "https://aistudio.google.com/apikey"},
        {"Grok", "xai", "grok-3-mini", "https://api.x.ai/v1/chat/completions", "https://grok.com/?q=", "https://console.x.ai"},
        {"Perplexity", "pplx", "sonar", "https://api.perplexity.ai/chat/completions", "https://www.perplexity.ai/search?q=", "https://www.perplexity.ai/settings/api"}};
    final ArrayList<String[]> aiLog = new ArrayList<>();
    LinearLayout aiList; ScrollView aiScroll; EditText aiInput;
    boolean aiBusy, aiUsePage;

    int aiSel() { return Math.min(AIS.length - 1, Math.max(0, sp.getInt("ai_sel", 0))); }
    boolean aiHasKey(int i) { return !dec(sp.getString("ai_key_" + AIS[i][1], "")).isEmpty(); }

    // API keys are encrypted with a key that lives in the Android Keystore
    String enc(String plain) {
        try {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore"); ks.load(null);
            if (!ks.containsAlias("storm_ai")) {
                KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
                kg.init(new KeyGenParameterSpec.Builder("storm_ai", KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
                kg.generateKey();
            }
            SecretKey k = (SecretKey) ks.getKey("storm_ai", null);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE, k);
            byte[] iv = c.getIV(), ct = c.doFinal(plain.getBytes("UTF-8"));
            return Base64.encodeToString(iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(ct, Base64.NO_WRAP);
        } catch (Exception e) { return "p:" + plain; }
    }

    String dec(String s) {
        if (s == null || s.isEmpty()) return "";
        try {
            if (s.startsWith("p:")) return s.substring(2);
            String[] p = s.split(":");
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore"); ks.load(null);
            SecretKey k = (SecretKey) ks.getKey("storm_ai", null);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, k, new GCMParameterSpec(128, Base64.decode(p[0], Base64.NO_WRAP)));
            return new String(c.doFinal(Base64.decode(p[1], Base64.NO_WRAP)), "UTF-8");
        } catch (Exception e) { return ""; }
    }

    String aiRequest(int pi, ArrayList<String[]> hist) throws Exception {
        String id = AIS[pi][1]; String key = dec(sp.getString("ai_key_" + id, ""));
        if (key.isEmpty()) throw new Exception("No API key for " + AIS[pi][0]);
        String model = sp.getString("ai_model_" + id, AIS[pi][2]); if (model.trim().isEmpty()) model = AIS[pi][2];
        String sys = "You are Storm AI, a concise assistant built into a mobile web browser. Answer clearly in plain text; avoid heavy markdown.";
        String url = AIS[pi][3]; JSONObject body = new JSONObject(); JSONArray ms = new JSONArray();
        HttpURLConnection c;
        if (id.equals("anthropic")) {
            body.put("model", model.trim()); body.put("max_tokens", 1500); body.put("system", sys);
            for (String[] h : hist) { JSONObject m = new JSONObject(); m.put("role", h[0]); m.put("content", h[1]); ms.put(m); }
            body.put("messages", ms);
        } else if (id.equals("gemini")) {
            url = url + model.trim() + ":generateContent";
            body.put("systemInstruction", new JSONObject().put("parts", new JSONArray().put(new JSONObject().put("text", sys))));
            for (String[] h : hist) {
                JSONObject m = new JSONObject(); m.put("role", h[0].equals("assistant") ? "model" : "user");
                m.put("parts", new JSONArray().put(new JSONObject().put("text", h[1]))); ms.put(m);
            }
            body.put("contents", ms);
        } else {
            body.put("model", model.trim());
            ms.put(new JSONObject().put("role", "system").put("content", sys));
            for (String[] h : hist) { JSONObject m = new JSONObject(); m.put("role", h[0]); m.put("content", h[1]); ms.put(m); }
            body.put("messages", ms);
        }
        c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod("POST"); c.setDoOutput(true); c.setConnectTimeout(15000); c.setReadTimeout(90000);
        c.setRequestProperty("Content-Type", "application/json");
        if (id.equals("anthropic")) { c.setRequestProperty("x-api-key", key.trim()); c.setRequestProperty("anthropic-version", "2023-06-01"); }
        else if (id.equals("gemini")) c.setRequestProperty("x-goog-api-key", key.trim());
        else c.setRequestProperty("Authorization", "Bearer " + key.trim());
        c.getOutputStream().write(body.toString().getBytes("UTF-8"));
        int code = c.getResponseCode();
        InputStream is = code < 400 ? c.getInputStream() : c.getErrorStream();
        BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8")); StringBuilder sb = new StringBuilder(); String ln;
        while ((ln = br.readLine()) != null) sb.append(ln); br.close();
        String raw = sb.toString();
        if (code >= 400) {
            String msg = "HTTP " + code;
            try { Object er = new JSONObject(raw).opt("error"); msg = er instanceof JSONObject ? ((JSONObject) er).optString("message", raw) : (er != null ? er.toString() : raw); } catch (Exception x) { }
            throw new Exception(msg);
        }
        JSONObject j = new JSONObject(raw); StringBuilder out = new StringBuilder();
        if (id.equals("anthropic")) {
            JSONArray a = j.getJSONArray("content");
            for (int i = 0; i < a.length(); i++) { JSONObject b = a.getJSONObject(i); if ("text".equals(b.optString("type"))) out.append(b.optString("text")); }
        } else if (id.equals("gemini")) {
            JSONArray parts = j.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts");
            for (int i = 0; i < parts.length(); i++) out.append(parts.getJSONObject(i).optString("text"));
        } else {
            out.append(j.getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content"));
            JSONArray cit = j.optJSONArray("citations");
            if (cit != null && cit.length() > 0) { out.append("\n\nSources:"); for (int i = 0; i < cit.length() && i < 6; i++) out.append("\n").append(i + 1).append(". ").append(cit.optString(i)); }
        }
        String r = out.toString().trim();
        return r.isEmpty() ? "(empty reply)" : r;
    }

    void openAi() { endEdit(); buildAi(); if (library.getVisibility() != View.VISIBLE) showOverlay(library); }

    TextView chip(String label, boolean filled, View.OnClickListener l) {
        TextView c = L(label, 13, filled ? PAPER : INK); c.setBackgroundColor(filled ? INK : 0); c.setGravity(Gravity.CENTER);
        c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setOnClickListener(l); press(c); return c;
    }

    void buildAi() {
        ach("ai", 1);
        library.removeAllViews(); libMode = "ai"; library.setPadding(0, 0, 0, botInset); library.setBackgroundColor(PAPER);
        final int pi = aiSel();
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(16), topInset + dp(10), dp(16), dp(8));
        root.addView(header(INK, "Done", v -> {
            endEdit(); ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(wrapper.getWindowToken(), 0);
            hideOverlay(library);
        }));
        root.addView(D("Ask AI", 56, INK), top(8));

        HorizontalScrollView hs = new HorizontalScrollView(this); hs.setHorizontalScrollBarEnabled(false);
        LinearLayout pr = new LinearLayout(this); pr.setBackground(box(0, INK));
        for (int i = 0; i < AIS.length; i++) {
            final int k = i;
            pr.addView(chip(AIS[i][0] + (aiHasKey(i) ? "" : " \u00B7 no key"), i == pi, v -> { sp.edit().putInt("ai_sel", k).apply(); buildAi(); }));
            if (i < AIS.length - 1) pr.addView(vline(INK), vlp());
        }
        hs.addView(pr); root.addView(hs, top(12));

        HorizontalScrollView qs = new HorizontalScrollView(this); qs.setHorizontalScrollBarEnabled(false);
        LinearLayout qr = new LinearLayout(this); qr.setBackground(box(0, INK));
        String[] ql = {"Summarize page", "Key points", "Explain selection", "Translate page", "Ask on web", "Clear chat", "API keys"};
        for (int i = 0; i < ql.length; i++) {
            final int k = i;
            qr.addView(chip(ql[i], false, v -> {
                if (k == 0) aiPage("Summarize this web page in 5 short bullet points.", false);
                else if (k == 1) aiPage("List the key facts, names, numbers and dates from this page.", false);
                else if (k == 2) aiPage("Explain the following selected text in simple terms.", true);
                else if (k == 3) aiPage("Translate the main content of this page into English, keeping it brief.", false);
                else if (k == 4) aiWeb();
                else if (k == 5) { aiLog.clear(); buildAi(); }
                else buildAiKeys();
            }));
            if (i < ql.length - 1) qr.addView(vline(INK), vlp());
        }
        qs.addView(qr); root.addView(qs, top(8));

        aiScroll = new ScrollView(this); aiScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        aiList = new LinearLayout(this); aiList.setOrientation(LinearLayout.VERTICAL); aiList.setPadding(0, dp(10), 0, dp(10));
        aiScroll.addView(aiList);
        root.addView(aiScroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        if (aiLog.isEmpty()) {
            TextView e = D("Ask\nanything", 44, INK); e.setAlpha(.3f); aiList.addView(e, top(20));
            TextView h = L("Pick a provider above, then type a question or tap a quick action. Add your own API key under API keys.", 12, INK);
            h.setAlpha(.6f); aiList.addView(h, top(10));
        }
        for (String[] m : aiLog) addAiBubble(m[0].equals("user"), m[1], !m[0].equals("user"));

        LinearLayout in = new LinearLayout(this); in.setBackground(box(0, INK)); in.setGravity(Gravity.CENTER_VERTICAL);
        final TextView pg = chip("Page", aiUsePage, null);
        pg.setOnClickListener(v -> { aiUsePage = !aiUsePage; pg.setBackgroundColor(aiUsePage ? INK : 0); pg.setTextColor(aiUsePage ? PAPER : INK); confirmH(); });
        in.addView(pg); in.addView(vline(INK), new LinearLayout.LayoutParams(LW, dp(48)));
        aiInput = new EditText(this); aiInput.setBackground(null); aiInput.setPadding(dp(12), dp(8), dp(8), dp(8)); aiInput.setTypeface(TF_L);
        aiInput.setTextSize(16); aiInput.setTextColor(INK); aiInput.setHint("ASK " + AIS[pi][0].toUpperCase()); aiInput.setHintTextColor(ia(0x66));
        aiInput.setMaxLines(4); aiInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        in.addView(aiInput, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView send = L("Send", 14, PAPER); send.setBackgroundColor(INK); send.setGravity(Gravity.CENTER); send.setOnClickListener(v -> aiSubmit()); press(send);
        in.addView(send, new LinearLayout.LayoutParams(dp(76), dp(52)));
        root.addView(in, top(8));
        library.addView(root, new FrameLayout.LayoutParams(-1, -1));
    }

    void aiSubmit() {
        String q = aiInput == null ? "" : aiInput.getText().toString().trim();
        if (q.isEmpty()) return;
        aiInput.setText("");
        if (aiUsePage) aiPage(q, false); else aiSend(q, q);
    }

    View addAiBubble(boolean user, String text, boolean actions) {
        LinearLayout row = new LinearLayout(this); row.setGravity(user ? Gravity.END : Gravity.START);
        LinearLayout b = new LinearLayout(this); b.setOrientation(LinearLayout.VERTICAL);
        int fg = user ? PAPER : INK;
        if (user) b.setBackgroundColor(INK); else b.setBackground(box(0, INK));
        if (!user) { TextView nm = L(AIS[aiSel()][0], 10, INK); nm.setAlpha(.6f); nm.setPadding(dp(12), dp(8), dp(12), 0); b.addView(nm); }
        final TextView t = new TextView(this); t.setText(text); t.setTextSize(16); t.setTextColor(fg);
        t.setTypeface(Typeface.create("sans-serif-condensed", Typeface.NORMAL)); t.setTextIsSelectable(true); t.setLineSpacing(0, 1.1f);
        t.setPadding(dp(12), dp(user ? 10 : 6), dp(12), dp(10)); b.addView(t);
        if (actions) {
            b.addView(vline(INK), hlp());
            LinearLayout ar = new LinearLayout(this);
            TextView cp = chip("Copy", false, v -> {
                ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("ai", t.getText())); toast("Copied"); confirmH();
            });
            TextView sv = chip("Save note", false, v -> {
                String id = String.valueOf(System.currentTimeMillis()); ArrayList<String[]> all = read("notes");
                all.add(0, new String[]{id, "AI \u00B7 " + AIS[aiSel()][0], t.getText().toString(), "0", "0", id}); write("notes", all);
                toast("Saved to Notes"); confirmH();
            });
            cp.setPadding(dp(12), dp(8), dp(12), dp(8)); sv.setPadding(dp(12), dp(8), dp(12), dp(8));
            ar.addView(cp); ar.addView(vline(INK), vlp()); ar.addView(sv); b.addView(ar);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(user ? -2 : -1, -2); lp.topMargin = dp(8);
        if (user) lp.leftMargin = dp(40); else lp.rightMargin = dp(8);
        row.addView(b, lp);
        aiList.addView(row, new LinearLayout.LayoutParams(-1, -2));
        aiScroll.post(() -> aiScroll.fullScroll(View.FOCUS_DOWN));
        return row;
    }

    void aiSend(final String shown, final String full) {
        if (aiBusy) { toast("Still thinking\u2026"); return; }
        final int pi = aiSel();
        if (!aiHasKey(pi)) { toast("Add your " + AIS[pi][0] + " API key first"); buildAiKeys(); return; }
        aiBusy = true;
        if (aiList == null || !"ai".equals(libMode)) { buildAi(); }
        aiList.removeAllViews();
        final String[] entry = {"user", shown, full}; aiLog.add(entry);
        for (String[] m : aiLog) addAiBubble(m[0].equals("user"), m[1], !m[0].equals("user"));
        final View think = addAiBubble(false, "Thinking\u2026", false);
        final ArrayList<String[]> hist = new ArrayList<>();
        int from = Math.max(0, aiLog.size() - 10);
        while (from < aiLog.size() && !aiLog.get(from)[0].equals("user")) from++;
        for (int i = from; i < aiLog.size(); i++) hist.add(new String[]{aiLog.get(i)[0], aiLog.get(i)[2]});
        confirmH();
        io.execute(() -> {
            String out; boolean err = false;
            try { out = aiRequest(pi, hist); } catch (Exception e) { err = true; out = e.getMessage() == null ? "Request failed" : e.getMessage(); }
            final String reply = out; final boolean failed = err;
            runOnUiThread(() -> {
                aiBusy = false;
                if (failed) aiLog.remove(entry); else aiLog.add(new String[]{"assistant", reply, reply});
                if ("ai".equals(libMode) && aiList != null) {
                    aiList.removeView(think);
                    if (failed) addAiBubble(false, "\u26A0 " + reply, false);
                    else addAiBubble(false, reply, true);
                }
                if (failed) rejectH(); else softTick();
            });
        });
    }

    void aiPage(final String instr, final boolean selection) {
        Tab t = cur();
        if (t == null || t.url.isEmpty() || t.web == null) { toast("Open a web page first"); return; }
        t.web.evaluateJavascript("(function(){return JSON.stringify({s:String(window.getSelection()),t:document.title,u:location.href,b:(document.body?document.body.innerText:'').slice(0,12000)});})()", v -> {
            try {
                String js = (String) new JSONTokener(v).nextValue(); JSONObject o = new JSONObject(js);
                String sel = o.optString("s");
                if (selection && sel.trim().isEmpty()) { toast("Select some text on the page first, then try again"); return; }
                String text = selection ? sel : o.optString("b");
                aiSend(instr, instr + "\n\nPage: " + o.optString("t") + "\n" + o.optString("u") + "\n\n" + text);
            } catch (Exception e) { toast("Couldn't read this page"); }
        });
    }

    // free route: open the provider's own website with the question
    void aiWeb() {
        int pi = aiSel(); String q = aiInput == null ? "" : aiInput.getText().toString().trim();
        if (q.isEmpty() && !aiLog.isEmpty()) for (String[] m : aiLog) if (m[0].equals("user")) q = m[1];
        if (!q.isEmpty()) ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("prompt", q));
        String base = AIS[pi][4];
        openInTab(base.endsWith("=") && !q.isEmpty() ? base + Uri.encode(q) : (base.endsWith("=") ? base.substring(0, base.indexOf('?')) : base));
        if (!q.isEmpty()) toast("Prompt copied \u2014 paste it if the site doesn't fill it in");
    }

    void buildAiKeys() {
        library.removeAllViews(); libMode = "aikeys"; library.setPadding(0, 0, 0, 0); library.setBackgroundColor(PAPER);
        ScrollView sv = new ScrollView(this); sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), topInset + dp(10), dp(16), botInset + dp(40));
        col.addView(header(INK, "Back", v -> buildAi()));
        col.addView(D("AI keys", 64, INK), top(10));
        LinearLayout p = panel(INK);
        for (int i = 0; i < AIS.length; i++) { final int k = i; addRow(p, i == AIS.length - 1, i + 1, AIS[i][0], aiHasKey(i) ? "Key set" : "No key", v -> keyDialog(k)); }
        col.addView(p, top(14));
        TextView help = L("Storm talks directly to each provider with your own API key \u2014 nothing goes through our servers. Keys are encrypted on this phone. Each provider bills usage to your account. Tap a provider to add or change its key and model.", 12, INK);
        help.setAlpha(.75f); help.setLineSpacing(0, 1.15f); col.addView(help, top(18));
        sv.addView(col); library.addView(sv, new FrameLayout.LayoutParams(-1, -1));
    }

    void keyDialog(final int i) {
        final String id = AIS[i][1];
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(22), dp(10), dp(22), 0);
        final EditText key = new EditText(this); key.setHint(aiHasKey(i) ? "API key (leave blank to keep)" : "API key");
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD); key.setSingleLine(true);
        final EditText model = new EditText(this); model.setHint("Model"); model.setSingleLine(true);
        model.setText(sp.getString("ai_model_" + id, AIS[i][2]));
        box.addView(key); box.addView(model);
        dlg().setTitle(AIS[i][0]).setView(box)
            .setPositiveButton("Save", (d, w) -> {
                String k = key.getText().toString().trim();
                SharedPreferences.Editor ed = sp.edit();
                if (!k.isEmpty()) ed.putString("ai_key_" + id, enc(k));
                ed.putString("ai_model_" + id, model.getText().toString().trim()).apply();
                toast("Saved"); buildAiKeys();
            })
            .setNegativeButton("Remove key", (d, w) -> { sp.edit().remove("ai_key_" + id).apply(); toast("Key removed"); buildAiKeys(); })
            .setNeutralButton("Get key", (d, w) -> openInTab(AIS[i][5])).show();
    }

    // ================= VPN (WireGuard, bring your own server / config) =================
    String vpnConfig() { return sp.getString("vpn_conf", ""); }
    boolean hasVpn() { return !vpnConfig().isEmpty(); }

    String vpnHost() {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?im)^\\s*Endpoint\\s*=\\s*(\\[[^\\]]+\\]|[^\\s:]+)").matcher(vpnConfig());
        return m.find() ? m.group(1) : "";
    }

    String hms(long ms) { long s = Math.max(0, ms / 1000); return String.format(Locale.US, "%02d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60); }

    void vpnInit() {
        if (vpnBackend == null) {
            vpnBackend = new GoBackend(getApplicationContext());
            vpnTunnel = new Tunnel() {
                @Override public String getName() { return "storm"; }
                @Override public void onStateChange(Tunnel.State s) { }
            };
        }
    }

    void openVpnScreen() { endEdit(); buildVpn(); if (library.getVisibility() != View.VISIBLE) showOverlay(library); }

    void vpnToggle() {
        if (vpnBusy) return;
        if (!hasVpn()) { toast("Add a WireGuard config first"); openVpnScreen(); return; }
        if (vpnUp) { vpnSet(false); return; }
        Intent i = android.net.VpnService.prepare(this);
        if (i != null) { startActivityForResult(i, 88); return; }
        vpnSet(true);
    }

    void vpnSet(final boolean up) {
        vpnBusy = true; vpnChanged(); toast(up ? "Connecting\u2026" : "Disconnecting\u2026");
        io.execute(() -> {
            try {
                vpnInit();
                if (up) {
                    Config cfg = Config.parse(new ByteArrayInputStream(vpnConfig().getBytes("UTF-8")));
                    vpnBackend.setState(vpnTunnel, Tunnel.State.UP, cfg);
                } else vpnBackend.setState(vpnTunnel, Tunnel.State.DOWN, null);
                runOnUiThread(() -> { vpnUp = up; vpnSince = up ? System.currentTimeMillis() : 0; vpnBusy = false; confirmH(); vpnChanged(); });
            } catch (Exception e) {
                final String m = e.getMessage();
                runOnUiThread(() -> { vpnBusy = false; rejectH(); toast("VPN failed: " + (m == null ? "check your config" : m)); vpnChanged(); });
            }
        });
    }

    void vpnChanged() {
        Tab t = cur();
        if (t != null) { setUrlText(t.url); if (t.url.isEmpty()) buildHome(t.priv, false); }
        if (library.getVisibility() == View.VISIBLE && "vpn".equals(libMode)) buildVpn();
    }

    boolean validWg(String txt) {
        try { Config.parse(new ByteArrayInputStream(txt.getBytes("UTF-8"))); return true; } catch (Exception e) { return false; }
    }

    void saveVpnConfig(final String txt) {
        io.execute(() -> {
            if (!validWg(txt)) { runOnUiThread(() -> { rejectH(); toast("That isn't a valid WireGuard config"); }); return; }
            sp.edit().putString("vpn_conf", txt).apply();
            runOnUiThread(() -> { toast("Config saved"); confirmH(); vpnChanged(); });
        });
    }

    void importVpn(final Uri u) {
        io.execute(() -> {
            try {
                InputStream in = getContentResolver().openInputStream(u); java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                byte[] b = new byte[4096]; int n; while ((n = in.read(b)) > 0 && bo.size() < 65536) bo.write(b, 0, n); in.close();
                saveVpnConfig(bo.toString("UTF-8"));
            } catch (Exception e) { runOnUiThread(() -> toast("Couldn't read that file")); }
        });
    }

    void pasteVpn() {
        final EditText et = new EditText(this); et.setHint("[Interface]\nPrivateKey = \u2026\nAddress = \u2026\n\n[Peer]\n\u2026");
        et.setMinLines(8); et.setGravity(Gravity.TOP); et.setTextSize(13);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        dlg().setTitle("Paste WireGuard config").setView(et)
            .setPositiveButton("Save", (d, w) -> saveVpnConfig(et.getText().toString()))
            .setNegativeButton("Cancel", null).show();
    }

    final Runnable vpnTick = new Runnable() {
        @Override public void run() {
            if (vpnUp && vpnSessTv != null && "vpn".equals(libMode) && library.getVisibility() == View.VISIBLE) {
                vpnSessTv.setText(hms(System.currentTimeMillis() - vpnSince)); hnd.postDelayed(this, 1000);
            }
        }
    };

    void buildVpn() {
        library.removeAllViews(); libMode = "vpn"; library.setPadding(0, 0, 0, 0); library.setBackgroundColor(PAPER);
        final int acc = accentColor();
        ScrollView sv = new ScrollView(this); sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), topInset + dp(10), dp(16), botInset + dp(40));
        col.addView(header(INK, "Done", v -> hideOverlay(library)));
        col.addView(D("VPN", 80, INK), top(10));

        int bf = vpnUp ? acc : INK, bt = vpnUp ? on(acc) : PAPER;
        LinearLayout big = new LinearLayout(this); big.setBackgroundColor(bf); big.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout bl = new LinearLayout(this); bl.setOrientation(LinearLayout.VERTICAL); bl.setPadding(dp(16), dp(12), dp(8), dp(12));
        bl.addView(L(vpnUp ? "Your traffic is encrypted" : "Tap to connect", 11, bt));
        bl.addView(D(vpnBusy ? "Working" : (vpnUp ? "Connected" : "Disconnected"), 34, bt), top(4));
        big.addView(bl, new LinearLayout.LayoutParams(0, -2, 1f));
        big.addView(vline(bt), new LinearLayout.LayoutParams(LW, dp(64)));
        FrameLayout box = new FrameLayout(this); box.setBackgroundColor(bt);
        TextView on = D(vpnUp ? "On" : "Off", 40, bf); on.setGravity(Gravity.CENTER); box.addView(on, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout.LayoutParams bx = new LinearLayout.LayoutParams(dp(100), dp(60)); bx.setMargins(dp(14), 0, dp(14), 0);
        big.addView(box, bx);
        big.setOnClickListener(v -> vpnToggle()); press(big);
        col.addView(big, top(14));

        LinearLayout grid = new LinearLayout(this); grid.setBackground(box(0, INK));
        vpnSessTv = D(vpnUp ? hms(System.currentTimeMillis() - vpnSince) : "00:00:00", 22, INK);
        String host = vpnHost();
        TextView srv = D(host.isEmpty() ? "None" : host, 18, INK); srv.setSingleLine(true); srv.setEllipsize(TextUtils.TruncateAt.END);
        TextView ip = D(vpnUp ? "Hidden" : "Visible", 22, INK);
        String[] lb = {"Session", "Server", "IP"}; View[] vs = {vpnSessTv, srv, ip};
        for (int i = 0; i < 3; i++) {
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(12), dp(10), dp(8), dp(12));
            c.addView(L(lb[i], 10, INK)); c.addView(vs[i], top(6));
            grid.addView(c, new LinearLayout.LayoutParams(0, -2, 1f)); if (i < 2) grid.addView(vline(INK), vlp());
        }
        col.addView(grid, top(14));

        col.addView(sectionLabel("Config"));
        LinearLayout p = panel(INK);
        addRow(p, false, 1, "Import .conf file", null, v -> {
            Intent it = new Intent(Intent.ACTION_GET_CONTENT); it.setType("*/*"); it.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(it, "WireGuard config"), 89);
        });
        addRow(p, false, 2, "Paste config", null, v -> pasteVpn());
        addRow(p, true, 3, "Remove config", hasVpn() ? "Saved" : "None", v -> {
            if (!hasVpn()) return;
            if (vpnUp) vpnSet(false);
            sp.edit().remove("vpn_conf").apply(); toast("Config removed"); vpnChanged();
        });
        col.addView(p, new LinearLayout.LayoutParams(-1, -2));

        TextView help = L("Storm builds a real WireGuard VPN from a config you provide: your own server, Cloudflare WARP, Proton VPN or Mullvad. Get a .conf file from your provider, import it here, then tap the black block to connect. Your traffic from every app goes through it.", 12, INK);
        help.setAlpha(.75f); help.setLineSpacing(0, 1.15f); col.addView(help, top(18));
        sv.addView(col); attachMotion(sv, col);
        library.addView(sv, new FrameLayout.LayoutParams(-1, -1));
        hnd.removeCallbacks(vpnTick); if (vpnUp) hnd.postDelayed(vpnTick, 1000);
    }

    // ================= Google account =================
    String chromeUA() {
        if (cua == null) {
            String ua = WebSettings.getDefaultUserAgent(this);
            cua = ua.replace("; wv", "").replace(" Version/4.0", "");
        }
        return cua;
    }

    boolean isGoogleUrl(String u) {
        String h = hostOf(u == null ? "" : u);
        return h.endsWith("google.com") || h.endsWith("youtube.com") || h.endsWith("gstatic.com") || h.endsWith("googleusercontent.com");
    }

    boolean googleSignedIn() {
        try {
            String c = CookieManager.getInstance().getCookie("https://accounts.google.com");
            if (c == null) return false;
            for (String part : c.split(";")) {
                String n = part.trim(); int eq = n.indexOf('='); if (eq > 0) n = n.substring(0, eq);
                if (n.equals("SID") || n.equals("__Secure-1PSID") || n.equals("SAPISID")) return true;
            }
        } catch (Throwable e) { }
        return false;
    }

    void openInTab(String url) {
        if (library.getVisibility() == View.VISIBLE) hideOverlay(library);
        newTab(url, false);
    }

    void googleAccount() {
        if (googleSignedIn()) {
            dlg().setTitle("Google account").setItems(new String[]{"Open my account", "Sign out"}, (d, w) -> {
                if (w == 0) openInTab("https://myaccount.google.com/");
                else openInTab("https://accounts.google.com/Logout?continue=https://www.google.com/");
            }).setNegativeButton("Close", null).show();
        } else {
            openInTab("https://accounts.google.com/ServiceLogin?continue=https%3A%2F%2Fwww.google.com%2F&hl=en");
        }
    }

    // ================= Reader mode, find in page, print, reopen closed tab =================
    FrameLayout rdLayer; WebView rdWv; boolean rdOpen; String rdJson, readerJs;
    LinearLayout findBar; EditText findEt; TextView findCount;
    final java.util.ArrayDeque<String> closedUrls = new java.util.ArrayDeque<>();

    class RdBridge {
        @JavascriptInterface public void act(final String json) {
            runOnUiThread(() -> {
                try {
                    JSONObject o = new JSONObject(json); String a = o.optString("a");
                    if ("ready".equals(a)) pushReader();
                    else if ("close".equals(a)) closeReader();
                    else if ("event".equals(a)) { if ("save".equals(o.optString("name"))) ach("reader_save", 1); }
                    else if ("open".equals(a)) {
                        final String u = o.optString("url");
                        if (u.startsWith("http")) { closeReader(); hnd.postDelayed(() -> newTab(u, false), 350); }
                    }
                } catch (Exception e) { }
            });
        }
    }

    String readerScript() {
        try {
            if (readerJs == null) {
                java.io.InputStream in = getAssets().open("reader/extract.js"); java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                byte[] b = new byte[4096]; int n; while ((n = in.read(b)) > 0) bo.write(b, 0, n); in.close(); readerJs = bo.toString("UTF-8");
            }
            return readerJs;
        } catch (Exception e) { return "''"; }
    }

    void openReader() {
        endEdit();
        Tab t = cur();
        if (t != null && t.web != null && t.url != null && t.url.startsWith("http")) {
            t.web.evaluateJavascript(readerScript(), v -> {
                rdJson = null;
                try { Object r = new JSONTokener(v).nextValue(); if (r instanceof String && !((String) r).isEmpty()) rdJson = (String) r; } catch (Exception e) { }
                if (rdJson == null) toast("No article found here. Showing your saved list."); else ach("reader", 1);
                showReader();
            });
        } else { rdJson = null; showReader(); }
    }

    void showReader() {
        if (rdLayer == null) {
            rdLayer = new FrameLayout(this);
            rdWv = new WebView(this);
            WebSettings ws = rdWv.getSettings();
            ws.setJavaScriptEnabled(true); ws.setDomStorageEnabled(true);
            rdWv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            rdWv.addJavascriptInterface(new RdBridge(), "StormReaderUI");
            rdWv.setWebViewClient(new WebViewClient());
            rdLayer.addView(rdWv, new FrameLayout.LayoutParams(-1, -1));
            wrapper.addView(rdLayer, new FrameLayout.LayoutParams(-1, -1));
        }
        rdLayer.setBackgroundColor(PAPER); rdWv.setBackgroundColor(PAPER);
        rdLayer.setPadding(0, topInset, 0, botInset);
        rdWv.loadUrl("file:///android_asset/reader/index.html?oled=" + (oled ? 1 : 0) + "&acc=" + Uri.encode(String.format("#%06X", accentColor() & 0xFFFFFF)));
        rdOpen = true; showOverlay(rdLayer); confirmH();
    }

    void pushReader() {
        if (rdWv == null) return;
        String js = rdJson == null ? "null" : rdJson.replace("\u2028", "\\u2028").replace("\u2029", "\\u2029");
        rdWv.evaluateJavascript("window.readerData&&window.readerData(" + js + ")", null);
    }

    void closeReader() {
        if (!rdOpen) return;
        rdOpen = false; hideOverlay(rdLayer);
        if (rdWv != null) rdWv.evaluateJavascript("window.speechSynthesis&&window.speechSynthesis.cancel()", null);
        if (rdWv != null) rdWv.loadUrl("about:blank");
    }

    void openFind() {
        final Tab t = cur();
        if (t == null || t.web == null || t.url == null || t.url.isEmpty()) { toast("Open a page first"); return; }
        if (findBar == null) {
            findBar = new LinearLayout(this); findBar.setOrientation(LinearLayout.HORIZONTAL); findBar.setGravity(Gravity.CENTER_VERTICAL);
            findBar.setBackground(box(PAPER, INK)); findBar.setPadding(dp(10), dp(4), dp(4), dp(4));
            findEt = new EditText(this); findEt.setSingleLine(true); findEt.setHint("Find in page"); findEt.setTextColor(INK); findEt.setHintTextColor(0x88111111);
            findEt.setBackground(null); findEt.setImeOptions(EditorInfo.IME_ACTION_SEARCH); findEt.setTextSize(17);
            findCount = L("", 12, INK); findCount.setPadding(dp(6), 0, dp(6), 0);
            TextView prev = D("\u25B2", 18, INK), next = D("\u25BC", 18, INK), x = D("\u2715", 18, INK);
            for (TextView b : new TextView[]{prev, next, x}) b.setPadding(dp(12), dp(10), dp(12), dp(10));
            findBar.addView(findEt, new LinearLayout.LayoutParams(0, -2, 1f)); findBar.addView(findCount); findBar.addView(prev); findBar.addView(next); findBar.addView(x);
            findEt.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
                @Override public void afterTextChanged(Editable s) {
                    Tab c = cur(); if (c == null || c.web == null) return;
                    if (s.length() == 0) { c.web.clearMatches(); findCount.setText(""); } else c.web.findAllAsync(s.toString());
                }
            });
            findEt.setOnEditorActionListener((v, id, ev) -> { Tab c = cur(); if (c != null && c.web != null) c.web.findNext(true); return true; });
            prev.setOnClickListener(v -> { Tab c = cur(); if (c != null && c.web != null) c.web.findNext(false); });
            next.setOnClickListener(v -> { Tab c = cur(); if (c != null && c.web != null) c.web.findNext(true); });
            x.setOnClickListener(v -> closeFind());
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2); lp.gravity = Gravity.TOP; lp.topMargin = topInset + dp(8); lp.leftMargin = dp(8); lp.rightMargin = dp(8);
            wrapper.addView(findBar, lp);
        }
        findBar.setVisibility(View.VISIBLE); findBar.bringToFront(); findEt.setText(""); findCount.setText("");
        t.web.setFindListener((n, total, done) -> findCount.setText(total == 0 ? "0" : (n + 1) + "/" + total));
        findEt.requestFocus();
        InputMethodManager im = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (im != null) im.showSoftInput(findEt, 0);
    }

    boolean closeFind() {
        if (findBar == null || findBar.getVisibility() != View.VISIBLE) return false;
        findBar.setVisibility(View.GONE);
        Tab c = cur(); if (c != null && c.web != null) c.web.clearMatches();
        InputMethodManager im = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (im != null) im.hideSoftInputFromWindow(findEt.getWindowToken(), 0);
        return true;
    }

    void printPage() {
        Tab t = cur();
        if (t == null || t.web == null || t.url == null || t.url.isEmpty()) { toast("Open a page first"); return; }
        try {
            android.print.PrintManager pm = (android.print.PrintManager) getSystemService(Context.PRINT_SERVICE);
            String n = t.title == null || t.title.isEmpty() ? "Storm page" : t.title;
            pm.print(n, t.web.createPrintDocumentAdapter(n), new android.print.PrintAttributes.Builder().build());
        } catch (Exception e) { toast("Could not print this page"); }
    }

    String clipUrl() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip() || cm.getPrimaryClip() == null || cm.getPrimaryClip().getItemCount() == 0) return null;
            CharSequence c = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
            if (c == null) return null;
            String s = c.toString().trim();
            if (s.length() > 600 || !s.matches("(?i)^https?://\\S+$")) return null;
            if (s.equals(sp.getString("clip_seen", ""))) return null;
            return s;
        } catch (Exception e) { return null; }
    }

    // ================= safe downloads =================
    static final HashSet<String> RISKY_EXT = new HashSet<>(java.util.Arrays.asList("apk", "apks", "xapk", "apkm", "exe", "msi", "bat", "cmd", "scr", "com", "pif", "jar", "vbs", "vbe", "ps1", "js", "jse", "wsf", "lnk", "sh", "dmg", "pkg", "deb", "rpm", "iso", "dll", "reg", "hta", "cpl"));
    final java.util.HashMap<Long, String[]> dlWatch = new java.util.HashMap<>();
    boolean dlRcvOn;

    static String fmtBytes(long b) {
        if (b < 1024) return b + " B";
        if (b < 1048576) return (b / 1024) + " KB";
        if (b < 1073741824L) return String.format(Locale.US, "%.1f MB", b / 1048576.0);
        return String.format(Locale.US, "%.2f GB", b / 1073741824.0);
    }

    void onDownloadRequest(final String url, final String ua, String cd, final String mime, long len) {
        final String fn = URLUtil.guessFileName(url, cd, mime);
        final int dot = fn.lastIndexOf('.');
        final String ext = dot >= 0 ? fn.substring(dot + 1).toLowerCase(Locale.US) : "";
        final boolean risky = RISKY_EXT.contains(ext), plain = url.startsWith("http://");
        if (!risky && !plain) { startDl(url, ua, fn, mime, false); return; }
        StringBuilder sb = new StringBuilder("From: " + hostOf(url));
        if (len > 0) sb.append("\nSize: ").append(fmtBytes(len));
        if (risky) sb.append("\n\nThis type of file (.").append(ext).append(") can install or run software on your device. Only continue if you trust this site and were expecting this file.");
        if (plain) sb.append("\n\nThis site is not secure (http), so the file could have been changed on its way to you.");
        dlg().setTitle("Check this download").setMessage(fn + "\n\n" + sb)
            .setPositiveButton("Download anyway", (d, which) -> startDl(url, ua, fn, mime, risky))
            .setNegativeButton("Cancel", null).show();
    }

    void startDl(String url, String ua, String fn, String mime, boolean watch) {
        try {
            DownloadManager.Request r = new DownloadManager.Request(Uri.parse(url));
            if (mime != null && !mime.isEmpty()) r.setMimeType(mime);
            r.addRequestHeader("User-Agent", ua);
            String ck = CookieManager.getInstance().getCookie(url); if (ck != null) r.addRequestHeader("cookie", ck);
            r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fn);
            long id = ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).enqueue(r);
            if (watch) { dlWatch.put(id, new String[]{fn, mime == null ? "" : mime}); watchDownloads(); }
            toast("Downloading " + fn);
        } catch (Exception e) { toast("Download failed"); }
    }

    void watchDownloads() {
        if (dlRcvOn) return;
        dlRcvOn = true;
        ContextCompat.registerReceiver(this, new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) {
                long id = i.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
                String[] info = dlWatch.remove(id);
                if (info != null) finishDl(id, info);
            }
        }, new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), ContextCompat.RECEIVER_EXPORTED);
    }

    void finishDl(final long id, final String[] info) {
        final Uri u = ((DownloadManager) getSystemService(DOWNLOAD_SERVICE)).getUriForDownloadedFile(id);
        if (u == null) return;
        new Thread(() -> {
            String hex = "";
            try (java.io.InputStream in = getContentResolver().openInputStream(u)) {
                MessageDigest md = MessageDigest.getInstance("SHA-256"); byte[] b = new byte[65536]; int n;
                while (in != null && (n = in.read(b)) > 0) md.update(b, 0, n);
                StringBuilder sb = new StringBuilder(); for (byte x : md.digest()) sb.append(String.format("%02x", x));
                hex = sb.toString();
            } catch (Exception e) { }
            final String sha = hex;
            runOnUiThread(() -> showDlResult(u, info, sha));
        }).start();
    }

    void showDlResult(final Uri u, final String[] info, final String sha) {
        final boolean apk = info[0].toLowerCase(Locale.US).endsWith(".apk");
        String msg = info[0] + "\n\nSHA-256 fingerprint:\n" + (sha.length() == 64 ? sha.substring(0, 32) + "\n" + sha.substring(32) : "(could not be calculated)");
        msg += "\n\nNot sure about this file? Check its fingerprint on VirusTotal. Only the fingerprint is looked up; the file itself is not uploaded.";
        if (apk) msg += "\n\nWhen you install an app that did not come from Google Play, Android may show a Play Protect message. That message comes from Android, not from Storm.";
        final String mt = apk ? "application/vnd.android.package-archive" : (info[1].isEmpty() ? "*/*" : info[1]);
        AlertDialog.Builder b = dlg().setTitle("Downloaded").setMessage(msg).setNegativeButton("Close", null);
        if (sha.length() == 64) b.setNeutralButton("Check on VirusTotal", (d, which) -> newTab("https://www.virustotal.com/gui/file/" + sha, false));
        b.setPositiveButton(apk ? "Install" : "Open", (d, which) -> {
            try { startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(u, mt).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)); }
            catch (Exception e) { toast("No app can open this file"); }
        });
        b.show();
    }

    // ================= MUSIC: library player + web media control =================
    FrameLayout muLayer; WebView muWv; boolean muOpen, libLoaded, libLoading;
    volatile java.util.HashMap<Long, MusicService.Tr> libMap = new java.util.HashMap<>();
    ArrayList<MusicService.Tr> lib = new ArrayList<>();
    String webMusicJs;

    class MuBridge {
        @JavascriptInterface public void act(final String json) { runOnUiThread(() -> muAct(json)); }
    }

    String assetText(String path) {
        try {
            java.io.InputStream in = getAssets().open(path); java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[8192]; int n; while ((n = in.read(b)) > 0) bo.write(b, 0, n); in.close(); return bo.toString("UTF-8");
        } catch (Exception e) { return null; }
    }

    boolean musicPerm() {
        String p = Build.VERSION.SDK_INT >= 33 ? android.Manifest.permission.READ_MEDIA_AUDIO : android.Manifest.permission.READ_EXTERNAL_STORAGE;
        return checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED;
    }

    void openMusic() {
        endEdit();
        if (muLayer == null) {
            muLayer = new FrameLayout(this);
            muWv = new WebView(this);
            WebSettings ws = muWv.getSettings();
            ws.setJavaScriptEnabled(true); ws.setDomStorageEnabled(true);
            muWv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            muWv.addJavascriptInterface(new MuBridge(), "StormMusicUI");
            muWv.setWebViewClient(new WebViewClient());
            muLayer.addView(muWv, new FrameLayout.LayoutParams(-1, -1));
            wrapper.addView(muLayer, new FrameLayout.LayoutParams(-1, -1));
        }
        int bg = oled ? 0xFF000000 : 0xFFFFFFFF;
        muLayer.setBackgroundColor(bg); muWv.setBackgroundColor(bg);
        muLayer.setPadding(0, topInset, 0, botInset);
        muWv.loadUrl("file:///android_asset/music/index.html?oled=" + (oled ? 1 : 0));
        muOpen = true; showOverlay(muLayer); confirmH(); ach("music", 1);
    }

    void closeMusic() {
        if (!muOpen) return;
        muOpen = false; hideOverlay(muLayer);
        if (muWv != null) muWv.loadUrl("about:blank");
    }

    void muSend(String type, String js) {
        if (muWv == null || !muOpen) return;
        String s = js.replace("\u2028", "\\u2028").replace("\u2029", "\\u2029");
        muWv.evaluateJavascript("window.musicRecv&&window.musicRecv('" + type + "'," + s + ")", null);
    }

    void muAct(String json) {
        try {
            JSONObject o = new JSONObject(json); String a = o.optString("a");
            switch (a) {
                case "lib": pushLib(); break;
                case "perm": requestPermissions(new String[]{Build.VERSION.SDK_INT >= 33 ? android.Manifest.permission.READ_MEDIA_AUDIO : android.Manifest.permission.READ_EXTERNAL_STORAGE}, 34); break;
                case "art": muArt(o.optJSONArray("ids")); break;
                case "play": muPlay(o.optJSONArray("ids")); break;
                case "toggle": case "next": case "prev": MusicService.cmd(a, 0); break;
                case "seek": MusicService.cmd("seek", o.optLong("ms")); break;
                case "poll":
                    if ("web".equals(o.optString("src"))) pushWeb(); else muSend("state", MusicService.state().toString());
                    break;
                case "wcmd": {
                    int ti = o.optInt("tab", -1);
                    if (ti >= 0 && ti < tabs.size() && tabs.get(ti).web != null) {
                        String v = o.has("v") ? String.valueOf(o.optDouble("v")) : "null";
                        tabs.get(ti).web.evaluateJavascript("window.__stormWeb&&window.__stormWeb.cmd(" + JSONObject.quote(o.optString("c")) + "," + v + ")", null);
                        ach("music_web", 1);
                    }
                    break;
                }
                case "open": {
                    final String u = o.optString("url");
                    if (u.startsWith("https://")) { closeMusic(); hnd.postDelayed(() -> newTab(u, false), 350); }
                    break;
                }
                case "set": {
                    String k = o.optString("k"); double v = o.optDouble("v", 0);
                    if ("speed".equals(k)) MusicService.setSpeed((float) v);
                    else if ("repeat".equals(k)) MusicService.setRepeat((int) v);
                    else if ("sleep".equals(k)) setSleep((int) v);
                    break;
                }
                case "close": closeMusic(); break;
            }
        } catch (Exception e) { }
    }

    final Runnable sleepRun = () -> {
        MusicService.cmd("pause", 0);
        for (Tab t : tabs) if (t.mp != null && t.web != null) t.web.evaluateJavascript("window.__stormWeb&&window.__stormWeb.cmd('pause')", null);
        toast("Sleep timer: music paused");
    };

    void setSleep(int min) {
        hnd.removeCallbacks(sleepRun);
        if (min > 0) hnd.postDelayed(sleepRun, min * 60000L);
    }

    void pushLib() {
        if (!musicPerm()) { muSend("lib", "{\"perm\":false,\"tracks\":[]}"); return; }
        if (libLoaded) { sendLib(); return; }
        if (libLoading) return;
        libLoading = true;
        new Thread(() -> {
            final ArrayList<MusicService.Tr> out = scanLib();
            runOnUiThread(() -> {
                lib = out; java.util.HashMap<Long, MusicService.Tr> m = new java.util.HashMap<>();
                for (MusicService.Tr t : out) m.put(t.id, t);
                libMap = m; libLoaded = true; libLoading = false; sendLib();
            });
        }).start();
    }

    void sendLib() {
        try {
            JSONArray arr = new JSONArray();
            for (MusicService.Tr t : lib) {
                JSONArray r = new JSONArray();
                r.put(t.id).put(t.title).put(t.artist).put(t.album).put(t.albumId).put(t.dur).put(t.genre).put(t.added);
                arr.put(r);
            }
            JSONObject d = new JSONObject(); d.put("perm", true); d.put("tracks", arr);
            muSend("lib", d.toString());
        } catch (Exception e) { }
    }

    static String unk(String s) { return s == null || s.equals("<unknown>") ? "" : s; }

    ArrayList<MusicService.Tr> scanLib() {
        ArrayList<MusicService.Tr> out = new ArrayList<>();
        android.database.Cursor c = null;
        try {
            ArrayList<String> cols = new ArrayList<>(java.util.Arrays.asList(
                android.provider.MediaStore.Audio.Media._ID, android.provider.MediaStore.Audio.Media.TITLE, android.provider.MediaStore.Audio.Media.ARTIST,
                android.provider.MediaStore.Audio.Media.ALBUM, android.provider.MediaStore.Audio.Media.ALBUM_ID, android.provider.MediaStore.Audio.Media.DURATION,
                android.provider.MediaStore.Audio.Media.DATE_ADDED));
            if (Build.VERSION.SDK_INT >= 30) cols.add(android.provider.MediaStore.Audio.Media.GENRE);
            c = getContentResolver().query(android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, cols.toArray(new String[0]),
                android.provider.MediaStore.Audio.Media.IS_MUSIC + " != 0 AND " + android.provider.MediaStore.Audio.Media.DURATION + " > 30000", null,
                android.provider.MediaStore.Audio.Media.DATE_ADDED + " DESC");
            while (c != null && c.moveToNext()) {
                MusicService.Tr t = new MusicService.Tr();
                t.id = c.getLong(0); t.title = unk(c.getString(1)); if (t.title.isEmpty()) t.title = "Unknown";
                t.artist = unk(c.getString(2)); t.album = unk(c.getString(3)); t.albumId = c.getLong(4); t.dur = c.getLong(5); t.added = c.getLong(6);
                if (cols.size() > 7) t.genre = unk(c.getString(7));
                out.add(t);
            }
        } catch (Exception e) { } finally { if (c != null) c.close(); }
        return out;
    }

    void muArt(final JSONArray ids) {
        if (ids == null) return;
        new Thread(() -> {
            JSONObject m = new JSONObject();
            try {
                for (int i = 0; i < ids.length(); i++) {
                    long id = ids.getLong(i); MusicService.Tr t = libMap.get(id);
                    Bitmap b = t == null ? null : MusicService.art(this, id, t.albumId, 240);
                    if (b != null) {
                        java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream(); b.compress(Bitmap.CompressFormat.JPEG, 78, bo);
                        m.put(String.valueOf(id), "data:image/jpeg;base64," + android.util.Base64.encodeToString(bo.toByteArray(), android.util.Base64.NO_WRAP));
                    } else m.put(String.valueOf(id), "");
                }
            } catch (Exception e) { }
            final String js = m.toString();
            runOnUiThread(() -> muSend("art", js));
        }).start();
    }

    void muPlay(JSONArray ids) {
        if (ids == null) return;
        ArrayList<MusicService.Tr> q = new ArrayList<>();
        for (int i = 0; i < ids.length(); i++) { MusicService.Tr t = libMap.get(ids.optLong(i)); if (t != null) q.add(t); }
        if (q.isEmpty()) return;
        MusicService.pendingQueue = q;
        Intent in = new Intent(this, MusicService.class).setAction("play");
        try { if (Build.VERSION.SDK_INT >= 26) startForegroundService(in); else startService(in); } catch (Exception e) { toast("Could not start the music player"); }
        ach("music_play", 1);
    }

    void pushWeb() {
        JSONArray arr = new JSONArray(); long now = System.currentTimeMillis();
        for (int i = 0; i < tabs.size(); i++) {
            Tab t = tabs.get(i);
            if (t.mp == null || now - t.mpAt > 6000) continue;
            try { JSONObject j = new JSONObject(t.mp); j.put("tab", i); arr.put(j); } catch (Exception e) { }
        }
        muSend("web", arr.toString());
    }

    void setupWebMusic(final WebView w) {
        try {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER))
                WebViewCompat.addWebMessageListener(w, "StormWeb", new HashSet<>(Collections.singletonList("*")), (view, message, origin, isMain, reply) -> {
                    if (!isMain) return;
                    String d = message.getData();
                    for (Tab t : tabs) if (t.web == view) { t.mp = d == null || "null".equals(d) ? null : d; t.mpAt = System.currentTimeMillis(); break; }
                });
            if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                if (webMusicJs == null) webMusicJs = assetText("music/web.js");
                if (webMusicJs != null) WebViewCompat.addDocumentStartJavaScript(w, webMusicJs, new HashSet<>(Collections.singletonList("*")));
            }
        } catch (Throwable e) { }
    }

    // ================= MET: Google Meet shortcut + call recorder =================
    FrameLayout metLayer; WebView metWv; boolean metOpen;
    MeetStore meetStore; String meetJs;
    PermissionRequest pendingPerm; String[] pendingRes;
    final java.util.HashMap<WebView, ScriptHandler> meetHandles = new java.util.HashMap<>();

    MeetStore meetStore() { if (meetStore == null) meetStore = new MeetStore(this); return meetStore; }

    class MetBridge {
        @JavascriptInterface public void act(final String json) {
            runOnUiThread(() -> {
                try {
                    JSONObject o = new JSONObject(json); String a = o.optString("a");
                    switch (a) {
                        case "list": pushMet(); break;
                        case "set": {
                            SharedPreferences.Editor e = sp.edit();
                            if (o.has("auto")) e.putBoolean("met_auto", o.getBoolean("auto"));
                            if (o.has("video")) e.putBoolean("met_video", o.getBoolean("video"));
                            if (o.has("ok")) e.putBoolean("met_ok", o.getBoolean("ok"));
                            e.apply(); applyMeetAll(); pushMeetCfg(); pushMet(); break;
                        }
                        case "del": meetStore().delete(o.optString("id")); pushMet(); break;
                        case "share": meetSend(o.optString("id"), false); break;
                        case "view": meetSend(o.optString("id"), true); break;
                        case "stop": meetStop(); break;
                        case "close": closeMet(); break;
                        case "meet": {
                            final String u = o.optString("url");
                            if (u.startsWith("https://meet.google.com/")) { closeMet(); ach("met", 1); hnd.postDelayed(() -> newMeetTab(u), 350); }
                            break;
                        }
                    }
                } catch (Exception e) { }
            });
        }
    }

    void newMeetTab(String url) {
        Tab t = new Tab(); t.desktop = true; tabs.add(t);
        achSet("tabs3", tabs.size()); select(tabs.size() - 1); load(url);
        if (switcher.getVisibility() == View.VISIBLE) hideOverlay(switcher);
    }

    void pushMeetCfg() {
        String js = "window.__stormMeetCfg={auto:" + (sp.getBoolean("met_auto", true) && sp.getBoolean("met_ok", false)) + ",video:" + sp.getBoolean("met_video", false) + "}";
        for (Tab t : tabs) if (t.web != null && t.url != null && t.url.contains("meet.google.com")) t.web.evaluateJavascript(js, null);
    }

    void openMet() {
        endEdit();
        if (metLayer == null) {
            metLayer = new FrameLayout(this);
            metWv = new WebView(this);
            WebSettings ws = metWv.getSettings();
            ws.setJavaScriptEnabled(true); ws.setDomStorageEnabled(true); ws.setAllowFileAccess(true);
            ws.setMediaPlaybackRequiresUserGesture(false);
            metWv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            metWv.addJavascriptInterface(new MetBridge(), "StormMeetUI");
            metWv.setWebViewClient(new WebViewClient());
            metLayer.addView(metWv, new FrameLayout.LayoutParams(-1, -1));
            wrapper.addView(metLayer, new FrameLayout.LayoutParams(-1, -1));
        }
        metLayer.setBackgroundColor(PAPER); metWv.setBackgroundColor(PAPER);
        metLayer.setPadding(0, topInset, 0, botInset);
        metWv.loadUrl("file:///android_asset/meet/index.html?oled=" + (oled ? 1 : 0) + "&mini=" + (mini ? 1 : 0) + "&acc=" + Uri.encode(String.format("#%06X", accentColor() & 0xFFFFFF)));
        metOpen = true; showOverlay(metLayer); confirmH(); ach("met", 1);
    }

    void closeMet() {
        if (!metOpen) return;
        metOpen = false; hideOverlay(metLayer);
        if (metWv != null) metWv.loadUrl("about:blank");
    }

    void pushMet() {
        if (metWv == null) return;
        try {
            JSONObject d = new JSONObject();
            d.put("recs", meetStore().list());
            JSONObject c = new JSONObject();
            c.put("auto", sp.getBoolean("met_auto", true)); c.put("video", sp.getBoolean("met_video", false)); c.put("ok", sp.getBoolean("met_ok", false));
            d.put("cfg", c);
            JSONObject lv = meetStore().live();
            if (lv != null) { JSONObject l = new JSONObject(); l.put("t", lv.optLong("t")); l.put("title", lv.optString("title")); d.put("live", l); } else d.put("live", JSONObject.NULL);
            String js = d.toString().replace("\u2028", "\\u2028").replace("\u2029", "\\u2029");
            metWv.evaluateJavascript("window.metData&&window.metData(" + js + ")", null);
        } catch (Exception e) { }
    }

    void meetSend(String id, boolean view) {
        File f = meetStore().file(id);
        if (f == null || !f.exists()) { toast("Recording not found"); return; }
        try {
            Uri u = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
            String n = f.getName().toLowerCase(), mime = n.endsWith(".mp4") ? "video/mp4" : n.endsWith(".m4a") ? "audio/mp4" : "video/webm";
            Intent i = new Intent(view ? Intent.ACTION_VIEW : Intent.ACTION_SEND).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (view) i.setDataAndType(u, mime); else { i.setType(mime); i.putExtra(Intent.EXTRA_STREAM, u); }
            startActivity(Intent.createChooser(i, view ? "Play with" : "Share recording"));
        } catch (Exception e) { toast("Could not open the recording"); }
    }

    String meetScript() {
        try {
            if (meetJs == null) {
                java.io.InputStream in = getAssets().open("meet/rec.js"); java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                byte[] b = new byte[4096]; int n; while ((n = in.read(b)) > 0) bo.write(b, 0, n); in.close(); meetJs = bo.toString("UTF-8");
            }
            boolean on = sp.getBoolean("met_auto", true) && sp.getBoolean("met_ok", false);
            return "window.__stormMeetCfg={auto:" + on + ",video:" + sp.getBoolean("met_video", false) + "};" + meetJs;
        } catch (Exception e) { return null; }
    }

    void applyMeet(WebView w) {
        try {
            ScriptHandler old = meetHandles.remove(w); if (old != null) old.remove();
            if (!WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) return;
            String js = meetScript(); if (js == null) return;
            meetHandles.put(w, WebViewCompat.addDocumentStartJavaScript(w, js, new HashSet<>(Collections.singletonList("https://meet.google.com"))));
        } catch (Throwable e) { }
    }

    void applyMeetAll() { for (Tab t : tabs) if (t.web != null) applyMeet(t.web); }

    void setupMeet(WebView w) {
        try {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER))
                WebViewCompat.addWebMessageListener(w, "StormMeet", new HashSet<>(Collections.singletonList("https://meet.google.com")),
                    (view, message, origin, isMain, reply) -> { String d = message.getData(); if (d != null) meetMsg(d); });
            applyMeet(w);
        } catch (Throwable e) { }
    }

    void meetMsg(String d) {
        String r = meetStore().handle(d);
        if (r == null) return;
        if (r.equals("start")) {
            ach("met_rec", 1);
            try {
                Intent i = new Intent(this, MeetService.class).putExtra("title", "Google Meet");
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
            } catch (Exception e) { }
            toast("Recording this call on your device");
        } else if (r.equals("stop")) {
            stopService(new Intent(this, MeetService.class)); toast("Recording saved in MET"); if (metOpen) pushMet();
        } else if (r.startsWith("error:")) toast(r.substring(6));
    }

    static void meetStop() {
        final MainActivity a = inst;
        if (a != null) a.runOnUiThread(() -> { for (Tab t : a.tabs) if (t.web != null && t.url != null && t.url.contains("meet.google.com")) t.web.evaluateJavascript("window.__stormRecStop&&window.__stormRecStop()", null); });
    }

    // ================= maps & turn-by-turn navigation =================
    FrameLayout mapsLayer; WebView mapsWv; boolean mapsOpen, navActive, askedNotif;
    android.location.LocationManager locMgr; android.location.LocationListener locL;
    android.speech.tts.TextToSpeech tts; boolean ttsReady;

    class MapsBridge {
        @JavascriptInterface public void close() { runOnUiThread(() -> closeMaps()); }
        @JavascriptInterface public void startLocation() { runOnUiThread(() -> startLoc()); }
        @JavascriptInterface public void stopLocation() { runOnUiThread(() -> stopLoc()); }
        @JavascriptInterface public void speak(final String t) {
            runOnUiThread(() -> { if (tts != null && ttsReady) tts.speak(t, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "storm-nav"); });
        }
        @JavascriptInterface public void keepAwake(final boolean on) {
            runOnUiThread(() -> {
                if (on) getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            });
        }
        @JavascriptInterface public void navStatus(final String title, final String text, final boolean active) {
            runOnUiThread(() -> {
                navActive = active;
                if (!active) { stopService(new Intent(MainActivity.this, NavService.class)); return; }
                if (Build.VERSION.SDK_INT >= 33 && !askedNotif && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    askedNotif = true; requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 32);
                }
                Intent i = new Intent(MainActivity.this, NavService.class).setAction("update").putExtra("title", title).putExtra("text", text);
                try { if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i); } catch (Exception e) { }
            });
        }
        @JavascriptInterface public void share(final String t) {
            runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_SEND); i.setType("text/plain"); i.putExtra(Intent.EXTRA_TEXT, t);
                startActivity(Intent.createChooser(i, "Share"));
            });
        }
        @JavascriptInterface public void openUrl(final String u) {
            runOnUiThread(() -> {
                if (u.startsWith("http")) { closeMaps(); hnd.postDelayed(() -> newTab(u, false), 350); }
                else { try { startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse(u))); } catch (Exception e) { } }
            });
        }
        @JavascriptInterface public void event(final String n) {
            runOnUiThread(() -> { if ("open".equals(n)) ach("maps", 1); else if ("route".equals(n)) ach("maps_route", 1); else if ("nav".equals(n)) ach("maps_nav", 1); });
        }
    }

    void openMaps() {
        endEdit();
        if (tts == null) tts = new android.speech.tts.TextToSpeech(this, st -> {
            ttsReady = st == android.speech.tts.TextToSpeech.SUCCESS;
            if (ttsReady) tts.setLanguage(Locale.getDefault());
        });
        if (mapsLayer == null) {
            mapsLayer = new FrameLayout(this);
            mapsWv = new WebView(this);
            WebSettings ws = mapsWv.getSettings();
            ws.setJavaScriptEnabled(true); ws.setDomStorageEnabled(true); ws.setAllowFileAccess(true);
            mapsWv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            mapsWv.addJavascriptInterface(new MapsBridge(), "StormMaps");
            mapsWv.setWebViewClient(new WebViewClient());
            mapsLayer.addView(mapsWv, new FrameLayout.LayoutParams(-1, -1));
            wrapper.addView(mapsLayer, new FrameLayout.LayoutParams(-1, -1));
        }
        mapsLayer.setBackgroundColor(PAPER); mapsWv.setBackgroundColor(PAPER);
        mapsLayer.setPadding(0, topInset, 0, botInset);
        mapsWv.loadUrl("file:///android_asset/maps/index.html?oled=" + (oled ? 1 : 0) + "&mini=" + (mini ? 1 : 0) + "&acc=" + Uri.encode(String.format("#%06X", accentColor() & 0xFFFFFF)));
        mapsOpen = true; showOverlay(mapsLayer); confirmH();
    }

    void closeMaps() {
        if (!mapsOpen) return;
        mapsOpen = false; stopLoc(); navActive = false; stopService(new Intent(this, NavService.class));
        getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideOverlay(mapsLayer);
        if (mapsWv != null) mapsWv.loadUrl("about:blank");
    }

    void startLoc() {
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION}, 31);
            return;
        }
        locMgr = (android.location.LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (locMgr == null) return;
        if (locL == null) locL = new android.location.LocationListener() {
            @Override public void onLocationChanged(android.location.Location l) { pushLoc(l); }
            @Override public void onStatusChanged(String p, int s, Bundle b) { }
            @Override public void onProviderEnabled(String p) { }
            @Override public void onProviderDisabled(String p) { }
        };
        try {
            boolean any = false;
            for (String pr : new String[]{android.location.LocationManager.GPS_PROVIDER, android.location.LocationManager.NETWORK_PROVIDER}) {
                if (locMgr.isProviderEnabled(pr)) {
                    locMgr.requestLocationUpdates(pr, 1000, 2, locL, Looper.getMainLooper()); any = true;
                    android.location.Location last = locMgr.getLastKnownLocation(pr); if (last != null) pushLoc(last);
                }
            }
            if (!any && mapsWv != null) mapsWv.evaluateJavascript("window.stormLocError&&window.stormLocError('turn on location in your phone settings')", null);
        } catch (SecurityException e) { }
    }

    void stopLoc() { try { if (locMgr != null && locL != null) locMgr.removeUpdates(locL); } catch (Exception e) { } }

    void pushLoc(android.location.Location l) {
        if (mapsWv == null) return;
        mapsWv.evaluateJavascript("window.stormLoc&&window.stormLoc(" + l.getLatitude() + "," + l.getLongitude() + "," + l.getAccuracy() + ","
            + (l.hasSpeed() ? String.valueOf(l.getSpeed()) : "null") + "," + (l.hasBearing() ? String.valueOf(l.getBearing()) : "null") + ")", null);
    }

    @Override public void onRequestPermissionsResult(int rc, String[] perms, int[] res) {
        super.onRequestPermissionsResult(rc, perms, res);
        if (rc == 34) { libLoaded = false; libLoading = false; if (muOpen) pushLib(); }
        if (rc == 33) {
            PermissionRequest p = pendingPerm; String[] pr = pendingRes; pendingPerm = null;
            if (p != null) {
                boolean all = res.length > 0; for (int g : res) if (g != PackageManager.PERMISSION_GRANTED) all = false;
                try { if (all) p.grant(pr); else p.deny(); } catch (Exception e) { }
            }
        }
        if (rc == 31) {
            if (res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED) startLoc();
            else if (mapsWv != null) mapsWv.evaluateJavascript("window.stormLocError&&window.stormLocError('location permission denied')", null);
        }
    }

    // ================= offline mini-games =================
    FrameLayout gamesLayer; WebView gamesWv; boolean gamesOpen;

    class GamesBridge {
        @JavascriptInterface public void close() { runOnUiThread(() -> closeGames()); }
        @JavascriptInterface public void tick() { runOnUiThread(() -> softTick()); }
        @JavascriptInterface public void event(final String name) { runOnUiThread(() -> { if ("play".equals(name)) ach("games", 1); else if ("score".equals(name)) ach("game_score", 1); }); }
    }

    void openGames() {
        endEdit();
        if (gamesLayer == null) {
            gamesLayer = new FrameLayout(this);
            gamesWv = new WebView(this);
            WebSettings ws = gamesWv.getSettings();
            ws.setJavaScriptEnabled(true); ws.setDomStorageEnabled(true); ws.setAllowFileAccess(true);
            gamesWv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            gamesWv.addJavascriptInterface(new GamesBridge(), "StormGames");
            gamesWv.setWebViewClient(new WebViewClient());
            gamesLayer.addView(gamesWv, new FrameLayout.LayoutParams(-1, -1));
            wrapper.addView(gamesLayer, new FrameLayout.LayoutParams(-1, -1));
        }
        gamesLayer.setBackgroundColor(PAPER); gamesWv.setBackgroundColor(PAPER);
        gamesLayer.setPadding(0, topInset, 0, botInset);
        gamesWv.loadUrl("file:///android_asset/games/index.html?oled=" + (oled ? 1 : 0) + "&mini=" + (mini ? 1 : 0) + "&acc=" + Uri.encode(String.format("#%06X", accentColor() & 0xFFFFFF)));
        gamesOpen = true; showOverlay(gamesLayer); confirmH();
    }

    void closeGames() {
        if (!gamesOpen) return;
        gamesOpen = false; hideOverlay(gamesLayer);
        if (gamesWv != null) gamesWv.loadUrl("about:blank");
    }

    // ================= achievements =================
    // id, glyph, title, how to get it, goal, action
    static final String[][] ACH = {
        {"site", "GO", "First steps", "Open any website. Type an address in the bar, or tap a shortcut on Home.", "1", "site"},
        {"bookmark", "SAVE", "Bookworm", "Save a bookmark: open a page, then MENU \u2192 Add bookmark.", "1", "bookmarks"},
        {"note_pic", "PIC", "Picture perfect", "Add a picture to a note: open a note and tap Photo.", "1", "notes"},
        {"note_link", "LINK", "Link keeper", "Put a web address in a note, then tap it to open the site.", "1", "notes"},
        {"note", "NOTE", "Note taker", "Write a note. Swipe right, tap + New note and type anything.", "1", "notes"},
        {"tabs3", "TABS", "Multitasker", "Have 3 tabs open at once. Tap TABS, then + New twice.", "3", "tabs"},
        {"ads10", "ADS", "Ad dodger", "Let Storm block 10 ads or trackers. Just browse with Ad block on.", "10", "site"},
        {"ai", "AI", "Curious mind", "Open the AI assistant from Home or the menu. That's all.", "1", "ai"},
        {"games", "PLAY", "Player one", "Open Games and start any game.", "1", "games"},
        {"maps", "MAP", "Wayfinder", "Open Maps from Home or the menu. That's all.", "1", "maps"},
        {"maps_route", "GPS", "Navigator", "Get directions: open Maps, search for a place and tap it.", "1", "maps"},
        {"met", "MET", "On the call", "Open MET from Home or the menu.", "1", "met"},
        {"met_rec", "REC", "On the record", "Join a Google Meet call with recording on and leave it.", "1", "met"},
        {"reader", "READ", "Bookworm", "Open Reader mode on an article from the menu.", "1", "reader"},
        {"reader_save", "KEEP", "Read it later", "Save an article in Reader so you can read it offline.", "1", "reader"},
        {"music", "SPIN", "Spin it", "Open Music from Home or the menu.", "1", "music"},
        {"music_play", "PLAY", "Now playing", "Play a song from your own library in Music.", "1", "music"},
        {"music_web", "WEB", "Remote control", "Control a YouTube or music-site tab from Music.", "1", "music"},
        {"maps_nav", "ROAD", "Road tripper", "Open Maps, pick a place and tap Start for turn-by-turn directions.", "1", "maps"},
        {"game_score", "WIN", "High scorer", "Do well in a game: Snake 5, a 128 tile in 2048, 3 pipes in Flap, finish Memory, or draw Tic-Tac-Toe.", "1", "games"},
        {"private", "HIDE", "Incognito", "Open a private tab: MENU \u2192 Private tab.", "1", "private"},
        {"minimize", "MIN", "Out of the way", "Minimize a page: open one, then long-press TABS.", "1", "tabs"},
        {"wallpaper", "SKIN", "Interior designer", "Add a wallpaper: Settings \u2192 Wallpaper \u2192 +.", "1", "settings"},
        {"accent", "HUE", "Colour me in", "Pick a new accent colour in Settings.", "1", "settings"},
        {"theme", "DARK", "Dark side", "Tap Theme in Settings until it says OLED.", "1", "settings"},
        {"minimal", "MINI", "Less is more", "Tap Theme in Settings until it says Minimal.", "1", "settings"},
        {"shortcut_pic", "PIC", "Personal touch", "Change a shortcut's picture: tap the little picture button on a card on Home.", "1", "home"},
        {"sites5", "SITES", "Explorer", "Visit 5 pages. Any pages count.", "5", "site"},
        {"update_check", "NEW", "Up to date", "Tap Check for updates in Settings.", "1", "update"},
        {"tour", "TOUR", "Well informed", "Watch the intro tour (Settings \u2192 Replay intro) and finish or skip it.", "1", "tour"},
        {"sites25", "LOTS", "Surfer", "Visit 25 pages.", "25", "site"},
        {"ads1000", "SHLD", "Shield up", "Let Storm block 1000 ads and trackers.", "1000", "site"},
        {"collector", "ALL", "Collector", "Unlock 10 achievements.", "10", ""}};
    final java.util.HashMap<String, Integer> achP = new java.util.HashMap<>();
    final ArrayList<String[]> achQueue = new ArrayList<>();
    boolean achShowing;

    void loadAch() {
        achP.clear();
        try {
            JSONObject o = new JSONObject(sp.getString("ach", "{}"));
            java.util.Iterator<String> it = o.keys();
            while (it.hasNext()) { String k = it.next(); achP.put(k, o.optInt(k)); }
        } catch (Exception e) { }
    }

    void saveAch() {
        JSONObject o = new JSONObject();
        try { for (java.util.Map.Entry<String, Integer> e : achP.entrySet()) o.put(e.getKey(), e.getValue()); } catch (Exception e) { }
        sp.edit().putString("ach", o.toString()).apply();
    }

    String[] achById(String id) { for (String[] a : ACH) if (a[0].equals(id)) return a; return null; }

    int achStored(String id) { Integer v = achP.get(id); return v == null ? 0 : v; }

    int achProg(String[] a) {
        int s = achStored(a[0]);
        return a[0].equals("ads10") || a[0].equals("ads1000") ? Math.max(s, blocked.get()) : s;
    }

    boolean achDone(String[] a) { return achProg(a) >= Integer.parseInt(a[4]); }

    int achDoneCount() { int n = 0; for (String[] a : ACH) if (achDone(a)) n++; return n; }

    void ach(String id, int add) {
        String[] a = achById(id); if (a == null || achDone(a)) return;
        int goal = Integer.parseInt(a[4]), p = Math.min(goal, achStored(id) + add);
        achP.put(id, p); saveAch(); if (p >= goal) achUnlocked(a);
    }

    void achSet(String id, int v) {
        String[] a = achById(id); if (a == null || achDone(a) || achStored(id) >= v) return;
        int goal = Integer.parseInt(a[4]), p = Math.min(goal, v);
        achP.put(id, p); saveAch(); if (p >= goal) achUnlocked(a);
    }

    // blocked-ad achievements follow the live counter
    void achSyncAds() {
        int n = blocked.get();
        for (String id : new String[]{"ads10", "ads1000"}) {
            String[] a = achById(id); int goal = Integer.parseInt(a[4]);
            if (n >= goal && achStored(id) < goal) { achP.put(id, goal); saveAch(); achUnlocked(a); }
        }
    }

    void achUnlocked(String[] a) {
        achQueue.add(a); if (!achShowing) nextAchBanner();
        if (!a[0].equals("collector")) achSet("collector", achDoneCount());
    }

    void nextAchBanner() {
        if (achQueue.isEmpty()) { achShowing = false; return; }
        achShowing = true; final String[] a = achQueue.remove(0); final int acc = accentColor();
        final LinearLayout b = new LinearLayout(this); b.setGravity(Gravity.CENTER_VERTICAL); b.setBackgroundColor(INK); b.setElevation(dp(14));
        TextView g = D(a[1], 16, on(acc)); g.setGravity(Gravity.CENTER); g.setBackgroundColor(acc);
        b.addView(g, new LinearLayout.LayoutParams(dp(76), dp(62)));
        LinearLayout t = new LinearLayout(this); t.setOrientation(LinearLayout.VERTICAL); t.setPadding(dp(14), dp(8), dp(10), dp(8));
        t.addView(L("Achievement unlocked", 10, acc)); t.addView(D(a[2], 22, PAPER), top(4));
        b.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP); lp.setMargins(dp(12), topInset + dp(10), dp(12), 0);
        wrapper.addView(b, lp);
        b.setTranslationY(-dp(160)); confirmH();
        b.animate().setStartDelay(0).translationY(0).setDuration(450).setInterpolator(new OvershootInterpolator(1.1f)).start();
        hnd.postDelayed(() -> b.animate().setStartDelay(0).translationY(-dp(160)).setDuration(320).setInterpolator(new AccelerateInterpolator())
            .withEndAction(() -> { wrapper.removeView(b); nextAchBanner(); }).start(), 3200);
    }

    LinearLayout achBar(int val, int max, int color) {
        LinearLayout t = new LinearLayout(this); t.setBackgroundColor(ia(0x26));
        View f = new View(this); f.setBackgroundColor(color);
        t.addView(f, new LinearLayout.LayoutParams(0, -1, (float) Math.max(0, val)));
        t.addView(new View(this), new LinearLayout.LayoutParams(0, -1, (float) Math.max(0, max - val)));
        return t;
    }

    void achAction(final String act) {
        hideOverlay(library);
        hnd.postDelayed(() -> {
            if (act.equals("site")) startEdit();
            else if (act.equals("home")) { Tab t = cur(); if (t != null) { t.url = ""; showCurrent(); } }
            else if (act.equals("bookmarks")) openLibrary(false);
            else if (act.equals("notes")) openNotes();
            else if (act.equals("private")) { newTab(null, true); startEdit(); }
            else if (act.equals("tabs")) openSwitcher(false);
            else if (act.equals("settings")) { endEdit(); buildSettings(); showOverlay(library); }
            else if (act.equals("ai")) openAi();
            else if (act.equals("games")) openGames();
            else if (act.equals("maps")) openMaps();
            else if (act.equals("met")) openMet();
            else if (act.equals("reader")) openReader();
            else if (act.equals("music")) openMusic();
            else if (act.equals("update")) checkUpdate(true);
            else if (act.equals("tour")) showIntro(false);
        }, 380);
    }

    View achRow(final String[] a, int n, int acc) {
        boolean done = achDone(a); int goal = Integer.parseInt(a[4]), prog = Math.min(goal, achProg(a));
        LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
        TextView g = D(a[1], 14, done ? on(acc) : INK); g.setGravity(Gravity.CENTER);
        g.setBackgroundColor(done ? acc : 0);
        r.addView(g, new LinearLayout.LayoutParams(dp(66), dp(76)));
        r.addView(vline(INK), new LinearLayout.LayoutParams(LW, dp(76)));
        LinearLayout mid = new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL); mid.setPadding(dp(12), dp(10), dp(8), dp(10));
        mid.addView(D(a[2], 20, INK));
        TextView how = new TextView(this); how.setText(a[3]); how.setTextSize(13); how.setTextColor(INK); how.setAlpha(.8f);
        how.setTypeface(Typeface.create("sans-serif-condensed", Typeface.NORMAL)); mid.addView(how, top(4));
        if (goal > 1) { LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, dp(6)); bp.topMargin = dp(8); mid.addView(achBar(prog, goal, acc), bp); }
        if (!done && !a[5].isEmpty()) mid.addView(L("Tap to try it \u2192", 10, INK), top(8));
        r.addView(mid, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView st = L(done ? "\u2713 Done" : prog + "/" + goal, 11, done ? PAPER : INK); st.setGravity(Gravity.CENTER);
        st.setPadding(dp(8), dp(6), dp(8), dp(6)); if (done) st.setBackgroundColor(INK);
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-2, -2); sl.rightMargin = dp(10); r.addView(st, sl);
        if (!done && !a[5].isEmpty()) { r.setOnClickListener(v -> achAction(a[5])); press(r); }
        return r;
    }

    void openAchievements() { endEdit(); buildAchievements(); if (library.getVisibility() != View.VISIBLE) showOverlay(library); }

    void buildAchievements() {
        library.removeAllViews(); libMode = ""; library.setPadding(0, 0, 0, 0); library.setBackgroundColor(PAPER);
        final int acc = accentColor(), done = achDoneCount();
        ScrollView sv = new ScrollView(this); sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), topInset + dp(10), dp(16), botInset + dp(40));
        col.addView(header(INK, "Done", v -> hideOverlay(library)));
        col.addView(D("Awards", 72, INK), top(10));
        TextView sub = L("Achievements \u00B7 each one tells you how to get it", 11, INK); sub.setAlpha(.65f); col.addView(sub, top(6));
        LinearLayout sm = new LinearLayout(this); sm.setOrientation(LinearLayout.VERTICAL); sm.setBackground(box(0, INK)); sm.setPadding(dp(14), dp(12), dp(14), dp(14));
        LinearLayout smt = new LinearLayout(this); smt.setGravity(Gravity.BOTTOM);
        smt.addView(L("Unlocked", 11, INK), new LinearLayout.LayoutParams(0, -2, 1f)); smt.addView(D(n2(done) + " / " + n2(ACH.length), 40, acc));
        sm.addView(smt);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, dp(8)); bp.topMargin = dp(10); sm.addView(achBar(done, ACH.length, acc), bp);
        col.addView(sm, top(14));
        LinearLayout p = panel(INK);
        for (int i = 0; i < ACH.length; i++) { p.addView(achRow(ACH[i], i + 1, acc)); if (i < ACH.length - 1) p.addView(vline(INK), hlp()); }
        col.addView(p, top(14));
        sv.addView(col); attachMotion(sv, col);
        library.addView(sv, new FrameLayout.LayoutParams(-1, -1));
    }

    // ================= intro tour (shown once per version) =================
    static final String[][] TOUR = {
        {"ADS", "Block", "No ads.\nNo trackers.", "Ad servers, banners and YouTube ads are removed before they load. Tap the black banner on Home to switch it on or off."},
        {"BAR", "Immersive", "Pages get the\nwhole screen.", "The bar hides itself while you browse. Swipe up from the lower screen and it slides back."},
        {"HIDE", "Private", "Private tabs.\nNo traces.", "No history, no cache, no form memory. The purple look means you're off the record."},
        {"FLOAT", "Minimize", "Minimize into\nbubbles.", "Long-press TABS to float a page. Drag the bubble anywhere, tap it to jump straight back."},
        {"NOTES", "Notes", "Swipe right.\nWrite anything.", "Pin, colour and share notes. Save any page or AI answer in one tap."},
        {"AI", "Assistants", "Five AIs.\nOne place.", "ChatGPT, Claude, Gemini, Grok and Perplexity \u2014 summarize the page you're on, using your own keys."},
        {"VPN", "Protect", "A real VPN,\nbuilt in.", "Bring a WireGuard config and your whole phone goes through it. Tap the VPN block to connect."},
        {"SKIN", "Make it yours", "Wallpapers.\nThemes. Colours.", "Your own pictures behind Home, a pure OLED black theme, a calm Minimal theme and six accent colours."},
        {"PLAY", "Background", "Keep it\nplaying.", "Music and video carry on when you leave the app, with controls on the lock screen."},
        {"GO", "Everything else", "Shortcuts with\nyour pictures.", "Bookmarks, history, Google sign-in, haptics, a minimize bubble and updates inside the app."}};
    static final String[][] QUOTES = {
        {"The journey of a thousand miles begins with a single step.", "Lao Tzu"},
        {"It does not matter how slowly you go, as long as you do not stop.", "Confucius"},
        {"The unexamined life is not worth living.", "Socrates"},
        {"He who knows he has enough is rich.", "Lao Tzu"},
        {"Knowing yourself is the beginning of all wisdom.", "Aristotle"},
        {"What we think, we become.", "Buddha"}};
    static final int[] TOURC = {ORANGE, BLUE, LIME, PINK, PURPLE, YELLOW};
    FrameLayout introLayer, introHolder; boolean introShown, introFirst; int introIdx;
    final ArrayList<View> introFills = new ArrayList<>();
    String[] introQuote; Runnable introType;
    final Runnable introAdv = () -> gotoSlide(introIdx + 1);

    // what changed, newest first: version, glyph, title, body
    static final String[][] CHANGES = {
        {"3.31", "NEW LOOK", "Glass &\nwinter icon.", "A new winter app icon, and a new look for the top of Home: frosted-glass cards floating over soft blurred colour."},
        {"3.24", "SAFER", "Sign in &\nsafe downloads.", "Google sign-in works in pop-ups, and Safe Browsing is on. Risky downloads (apps, installers, insecure links) ask first, then show a fingerprint you can check on VirusTotal."},
        {"3.22", "MUSIC", "Spin your\nmusic.", "A new Music player: it finds the songs on your phone by itself, plays them in the background, and shake or spin your phone to shuffle. It can also control YouTube and other music sites in your tabs."},
        {"3.21", "HANDY", "Small things,\nbig help.", "Reader mode with read-aloud and offline saving. Find in page, save as PDF, reopen closed tabs, and an Open copied link shortcut on Home."},
        {"3.20", "MET", "Google Meet,\nrecorded.", "New MET section: start or join a Google Meet call without leaving Storm, and every call is recorded on your device. Find, play and share recordings in MET."},
        {"3.18", "MORE MAPS", "Maps, now\nsmarter.", "Satellite, terrain and dark map styles. Heading-up navigation, multiple stops, avoid tolls or highways, speed limit signs, place details, a parked-car marker, recent places and sharing."},
        {"3.17", "MAPS", "Maps and\nnavigation.", "Search places, get drive, bike or walk routes and follow turn-by-turn directions with voice. Open Maps from Home or the menu."},
        {"3.15", "NOTES", "Pictures and\nlinks in notes.", "Add photos to any note with the Photo button, and tap any web address in a note to open the site."},
        {"3.14", "MINI", "A minimalist\ntheme.", "A calm, light look: thin lines, soft colours and light type. Tap Theme in Settings until it says Minimal."},
        {"3.13", "AWARDS", "Achievements.\nEasy to earn.", "Collect badges as you use Storm. Every one says exactly how to get it, and tapping it takes you there. Find them on Home or MENU \u2192 Awards."},
        {"3.12", "GAMES", "Mini games.\nAll offline.", "Snake, 2048, Flap, Memory and Tic-Tac-Toe \u2014 no internet needed. Open Games from Home or the menu."},
        {"3.10", "TOUR", "Updates now\nstart here.", "After every update this tour begins with what's new, then a quick look at everything Storm can do."},
        {"3.9", "FLOAT", "Minimize into\nbubbles.", "Float any tab as a draggable bubble and tap it to jump back. Long-press TABS to minimize."},
        {"3.8", "SKIN", "Your own\nwallpapers.", "Add several pictures behind Home, then darken, blur or shuffle them. Settings \u2192 Wallpaper."},
        {"3.1", "AI", "Five AI\nassistants.", "ChatGPT, Claude, Gemini, Grok and Perplexity \u2014 summarize any page with your own keys."},
        {"3.0", "VPN", "A real VPN,\nbuilt in.", "Import a WireGuard config and connect from Home. Your whole phone goes through it."}};
    ArrayList<String[]> introList = new ArrayList<>();

    // slides: welcome, (what's new when updating), the full tour; the quote slide is added last
    ArrayList<String[]> buildIntroList(boolean first) {
        ArrayList<String[]> l = new ArrayList<>();
        l.add(new String[]{"STORM", first ? "WELCOME" : "UPDATED", first ? "Welcome" : "Updated \u00B7 v" + appVersion(),
            first ? "Meet Storm.\nFast. Private.\nYours." : "Storm just\nlevelled up.",
            first ? "A quick tour of everything inside. Tap to go faster, swipe to go back, or skip it any time."
                  : "First, what's new in this update. Then a quick look at everything Storm can do.", "-1"});
        if (!first) {
            String last = sp.getString("intro_ver", ""); int n = 0;
            for (String[] c : CHANGES) {
                if (n >= 6) break;
                if (newer(c[0], last) && !newer(c[0], appVersion())) l.add(new String[]{c[1], "NEW", "New in v" + c[0], c[2], c[3], String.valueOf(n++ % 6)});
            }
        }
        for (int k = 0; k < TOUR.length; k++)
            l.add(new String[]{TOUR[k][0], n2(k + 1) + " / " + n2(TOUR.length), TOUR[k][1], TOUR[k][2], TOUR[k][3], String.valueOf(k % 6)});
        return l;
    }

    void maybeIntro() {
        String v = appVersion(), last = sp.getString("intro_ver", null);
        if (!v.equals(last)) showIntro(last == null);
    }

    void showIntro(boolean first) {
        if (introShown) return;
        introShown = true; introFirst = first; introIdx = 0; introFills.clear(); introList = buildIntroList(first);
        introQuote = QUOTES[new java.util.Random().nextInt(QUOTES.length)];
        introLayer = new FrameLayout(this); introLayer.setBackgroundColor(PAPER); introLayer.setClickable(true);
        introHolder = new FrameLayout(this); introLayer.addView(introHolder, new FrameLayout.LayoutParams(-1, -1));
        int total = introList.size() + 1;
        LinearLayout segs = new LinearLayout(this);
        for (int k = 0; k < total; k++) {
            FrameLayout sg = new FrameLayout(this); sg.setBackgroundColor(ia(0x33));
            View fill = new View(this); fill.setBackgroundColor(INK); fill.setPivotX(0); fill.setScaleX(0f);
            sg.addView(fill, new FrameLayout.LayoutParams(-1, -1)); introFills.add(fill);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(4), 1f); lp.rightMargin = k < total - 1 ? dp(4) : 0;
            segs.addView(sg, lp);
        }
        FrameLayout.LayoutParams sgp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP); sgp.setMargins(dp(16), topInset + dp(12), dp(16), 0);
        introLayer.addView(segs, sgp);
        TextView skip = L("Skip", 12, PAPER); skip.setBackgroundColor(INK); skip.setPadding(dp(14), dp(8), dp(14), dp(8));
        skip.setOnClickListener(v -> finishIntro()); press(skip);
        FrameLayout.LayoutParams kp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END); kp.setMargins(0, topInset + dp(24), dp(16), 0);
        introLayer.addView(skip, kp);
        final float[] d = new float[3];
        introLayer.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) { d[0] = e.getX(); d[1] = e.getY(); return true; }
            if (a == MotionEvent.ACTION_UP) {
                float dx = e.getX() - d[0], dy = e.getY() - d[1];
                if (Math.abs(dx) > dp(60) && Math.abs(dx) > Math.abs(dy)) gotoSlide(introIdx + (dx < 0 ? 1 : -1));
                else if (Math.abs(dx) < dp(12) && Math.abs(dy) < dp(12)) gotoSlide(introIdx + (e.getX() < v.getWidth() * .28f ? -1 : 1));
            }
            return true;
        });
        wrapper.addView(introLayer, new FrameLayout.LayoutParams(-1, -1));
        introLayer.setAlpha(0f); introLayer.animate().alpha(1f).setDuration(350).start();
        gotoSlide(0);
    }

    void gotoSlide(int i) {
        hnd.removeCallbacks(introAdv); if (introType != null) hnd.removeCallbacks(introType);
        if (!introShown) return;
        int total = introList.size() + 1;
        if (i < 0) i = 0;
        if (i >= total) { finishIntro(); return; }
        introIdx = i;
        for (int k = 0; k < total; k++) { View f = introFills.get(k); f.animate().cancel(); f.setScaleX(k < i ? 1f : 0f); }
        long dur = i == 0 ? 3200 : 3400;
        View cf = introFills.get(i);
        if (i < total - 1) {
            cf.animate().setStartDelay(0).scaleX(1f).setDuration(dur).setInterpolator(new android.view.animation.LinearInterpolator()).start();
            hnd.postDelayed(introAdv, dur);
        } else cf.setScaleX(1f);
        introHolder.removeAllViews();
        View sv;
        if (i == total - 1) sv = quoteSlide();
        else { String[] t = introList.get(i); int ci = Integer.parseInt(t[5]); sv = slideView(t[0], t[1], t[2], t[3], t[4], ci < 0 ? accentColor() : tint(TOURC[ci % TOURC.length])); }
        introHolder.addView(sv, new FrameLayout.LayoutParams(-1, -1)); softTick();
    }

    void pulse(final View r, int delay) {
        r.setScaleX(.4f); r.setScaleY(.4f); r.setAlpha(.55f);
        r.animate().setStartDelay(delay).scaleX(2.6f).scaleY(2.6f).alpha(0f).setDuration(1800).setInterpolator(new DecelerateInterpolator())
            .withEndAction(() -> { if (introShown && r.getParent() != null) pulse(r, 0); }).start();
    }

    View slideView(String glyph, String num, String kicker, String title, String body, int color) {
        final int W = getResources().getDisplayMetrics().widthPixels, H = getResources().getDisplayMetrics().heightPixels;
        FrameLayout f = new FrameLayout(this); int tc = on(color);
        int blockH = (int) (H * .36f), blockTop = topInset + dp(44);
        FrameLayout block = new FrameLayout(this); block.setBackgroundColor(color);
        FrameLayout.LayoutParams bl = new FrameLayout.LayoutParams(-1, blockH, Gravity.TOP); bl.topMargin = blockTop; f.addView(block, bl);
        for (int r = 0; r < 2; r++) {
            View ring = new View(this); GradientDrawable g = new GradientDrawable(); g.setShape(GradientDrawable.OVAL); g.setColor(0); g.setStroke(dp(2), tc);
            ring.setBackground(g); ring.setAlpha(0f);
            FrameLayout.LayoutParams rp = new FrameLayout.LayoutParams(dp(120), dp(120), Gravity.TOP | Gravity.END); rp.setMargins(0, dp(-6), dp(-6), 0);
            block.addView(ring, rp); pulse(ring, 300 + r * 800);
        }
        ImageView ar = new ImageView(this); ar.setImageResource(R.drawable.ic_arrow); ar.setColorFilter(tc);
        FrameLayout.LayoutParams ap = new FrameLayout.LayoutParams(dp(96), dp(96), Gravity.TOP | Gravity.END); ap.setMargins(0, dp(-8), dp(-14), 0);
        block.addView(ar, ap); ar.setRotation(-120); ar.setScaleX(.3f); ar.setScaleY(.3f); ar.setAlpha(0f);
        ar.animate().setStartDelay(250).rotation(0).scaleX(1f).scaleY(1f).alpha(1f).setDuration(750).setInterpolator(new OvershootInterpolator(1.2f)).start();
        TextView n = D(num, 26, tc); FrameLayout.LayoutParams np = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START); np.setMargins(dp(16), dp(14), 0, 0);
        block.addView(n, np); n.setAlpha(0f); n.animate().setStartDelay(350).alpha(1f).setDuration(450).start();
        float gs = Math.min(120f, 560f / Math.max(3, glyph.length()));
        final TextView gl = D(glyph, gs, tc); FrameLayout.LayoutParams gp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START); gp.setMargins(dp(14), 0, 0, dp(10));
        block.addView(gl, gp); gl.setPivotX(0); gl.setPivotY(dp(100)); gl.setScaleX(.5f); gl.setScaleY(.5f); gl.setAlpha(0f);
        gl.animate().setStartDelay(280).scaleX(1f).scaleY(1f).alpha(1f).setDuration(650).setInterpolator(new OvershootInterpolator(1.4f)).start();
        block.setTranslationX(-W);
        block.animate().setStartDelay(0).translationX(0).setDuration(520).setInterpolator(new DecelerateInterpolator(2.2f)).start();

        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        TextView chip = L(kicker, 11, tc); chip.setBackgroundColor(color); chip.setPadding(dp(10), dp(6), dp(10), dp(6));
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-2, -2); col.addView(chip, cl);
        chip.setAlpha(0f); chip.animate().setStartDelay(350).alpha(1f).setDuration(400).start();
        String[] lines = title.split("\n");
        for (int i = 0; i < lines.length; i++) {
            TextView t = D(lines[i], 44, INK); col.addView(t, top(i == 0 ? 14 : 2));
            t.setAlpha(0f); t.setTranslationY(dp(44));
            t.animate().setStartDelay(420 + i * 120L).alpha(1f).translationY(0).setDuration(520).setInterpolator(new DecelerateInterpolator(2.2f)).start();
        }
        TextView bd = new TextView(this); bd.setText(body); bd.setTextSize(16); bd.setTextColor(INK); bd.setAlpha(0f);
        bd.setTypeface(Typeface.create("sans-serif-condensed", Typeface.NORMAL)); bd.setLineSpacing(0, 1.12f);
        col.addView(bd, top(14));
        bd.animate().setStartDelay(420 + lines.length * 120L + 120).alpha(.85f).setDuration(600).start();
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP); cp.setMargins(dp(20), blockTop + blockH + dp(18), dp(20), 0);
        f.addView(col, cp);
        TextView next = L("Next \u2192", 14, PAPER); next.setBackgroundColor(INK); next.setGravity(Gravity.CENTER); next.setPadding(dp(22), dp(14), dp(22), dp(14));
        next.setOnClickListener(v -> gotoSlide(introIdx + 1)); press(next);
        FrameLayout.LayoutParams xp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END); xp.setMargins(0, 0, dp(20), botInset + dp(20));
        f.addView(next, xp);
        return f;
    }

    View quoteSlide() {
        final int H = getResources().getDisplayMetrics().heightPixels, acc = accentColor(), last = introList.size();
        FrameLayout f = new FrameLayout(this);
        FrameLayout block = new FrameLayout(this); block.setBackgroundColor(INK);
        FrameLayout.LayoutParams bl = new FrameLayout.LayoutParams(-1, (int) (H * .6f), Gravity.TOP); bl.topMargin = topInset + dp(44);
        f.addView(block, bl);
        TextView qm = D("\u201C", 170, acc); FrameLayout.LayoutParams qp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.START); qp.setMargins(dp(14), dp(2), 0, 0);
        block.addView(qm, qp); qm.setAlpha(0f); qm.setScaleX(.5f); qm.setScaleY(.5f); qm.setPivotX(0); qm.setPivotY(0);
        qm.animate().setStartDelay(150).alpha(1f).scaleX(1f).scaleY(1f).setDuration(600).setInterpolator(new OvershootInterpolator(1.3f)).start();
        final TextView qt = D("", 34, PAPER); qt.setLineSpacing(0, .96f);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER_VERTICAL); tp.setMargins(dp(20), dp(40), dp(20), 0);
        block.addView(qt, tp);
        TextView au = L("\u2014 " + introQuote[1], 13, acc); FrameLayout.LayoutParams ap = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START); ap.setMargins(dp(20), 0, 0, dp(18));
        block.addView(au, ap); au.setAlpha(0f);
        final String[] words = introQuote[0].split(" "); final int[] cnt = {0};
        introType = new Runnable() {
            @Override public void run() {
                if (!introShown || introIdx != last) return;
                cnt[0]++; StringBuilder sb = new StringBuilder();
                for (int i = 0; i < cnt[0]; i++) sb.append(words[i]).append(i < cnt[0] - 1 ? " " : "");
                qt.setText(sb.toString());
                if (cnt[0] < words.length) hnd.postDelayed(this, 130);
                else { au.animate().alpha(1f).setDuration(500).start(); softTick(); }
            }
        };
        hnd.postDelayed(introType, 650);
        block.setTranslationX(-getResources().getDisplayMetrics().widthPixels);
        block.animate().setStartDelay(0).translationX(0).setDuration(520).setInterpolator(new DecelerateInterpolator(2.2f)).start();
        TextView hint = L("Wise words to start with", 11, INK); hint.setAlpha(.6f);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START); hp.setMargins(dp(20), 0, 0, botInset + dp(112));
        f.addView(hint, hp);
        TextView cta = D("Start browsing  \u2192", 26, on(acc)); cta.setBackgroundColor(acc); cta.setGravity(Gravity.CENTER);
        cta.setOnClickListener(v -> finishIntro()); press(cta);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-1, dp(72), Gravity.BOTTOM); cp.setMargins(dp(16), 0, dp(16), botInset + dp(24));
        f.addView(cta, cp);
        cta.setAlpha(0f); cta.setTranslationY(dp(50));
        cta.animate().setStartDelay(900).alpha(1f).translationY(0).setDuration(600).setInterpolator(new OvershootInterpolator(1.1f)).start();
        return f;
    }

    void finishIntro() {
        if (!introShown) return;
        introShown = false;
        hnd.removeCallbacks(introAdv); if (introType != null) hnd.removeCallbacks(introType);
        sp.edit().putString("intro_ver", appVersion()).apply(); ach("tour", 1); confirmH();
        final View l = introLayer; final int H = getResources().getDisplayMetrics().heightPixels;
        l.animate().setStartDelay(0).translationY(-H).alpha(.6f).setDuration(480).setInterpolator(new AccelerateInterpolator(1.4f))
            .withEndAction(() -> wrapper.removeView(l)).start();
    }

    // ================= in-app updates (GitHub Releases) =================
    static final String REPO = "faliqfaizullah-cloud/storm-browser";
    volatile boolean dlCancel;

    String appVersion() {
        try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Exception e) { return "0"; }
    }

    int[] vparts(String v) {
        String[] p = (v == null ? "" : v).replaceAll("[^0-9.]", "").split("\\.");
        int[] r = new int[3];
        for (int i = 0; i < 3 && i < p.length; i++) { try { r[i] = Integer.parseInt(p[i]); } catch (Exception e) { } }
        return r;
    }

    boolean newer(String a, String b) {
        int[] x = vparts(a), y = vparts(b);
        for (int i = 0; i < 3; i++) if (x[i] != y[i]) return x[i] > y[i];
        return false;
    }

    void cleanUpdates() {
        File d = new File(getCacheDir(), "updates"); File[] fs = d.listFiles();
        if (fs != null) for (File f : fs) f.delete();
    }

    void checkUpdate(final boolean manual) {
        if (manual) { ach("update_check", 1); toast("Checking for updates\u2026"); }
        io.execute(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL("https://api.github.com/repos/" + REPO + "/releases/latest").openConnection();
                c.setRequestProperty("Accept", "application/vnd.github+json"); c.setRequestProperty("User-Agent", "Storm-Browser");
                c.setConnectTimeout(10000); c.setReadTimeout(15000);
                if (c.getResponseCode() != 200) throw new Exception("http " + c.getResponseCode());
                BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream()));
                StringBuilder sb = new StringBuilder(); String ln; while ((ln = br.readLine()) != null) sb.append(ln); br.close();
                JSONObject j = new JSONObject(sb.toString());
                final String tag = j.getString("tag_name"), notes = j.optString("body", "");
                String url = null; JSONArray as = j.optJSONArray("assets");
                if (as != null) for (int i = 0; i < as.length(); i++) {
                    JSONObject a = as.getJSONObject(i);
                    if (a.getString("name").endsWith(".apk")) { url = a.getString("browser_download_url"); break; }
                }
                final String apk = url; final boolean isNew = newer(tag, appVersion());
                sp.edit().putLong("lastcheck", System.currentTimeMillis()).apply();
                runOnUiThread(() -> {
                    if (isNew && apk != null) { if (manual || !tag.equals(sp.getString("skipver", ""))) showUpdate(tag, notes, apk, manual); }
                    else if (manual) toast(isNew ? "That release has no APK file" : "You're up to date \u00B7 v" + appVersion());
                });
            } catch (Exception e) { if (manual) runOnUiThread(() -> toast("Couldn't check for updates")); }
        });
    }

    void showUpdate(final String tag, String notes, final String apk, final boolean manual) {
        String msg = "Version " + tag + " is ready (you have v" + appVersion() + ")."
            + (notes.isEmpty() ? "" : "\n\n" + (notes.length() > 400 ? notes.substring(0, 400) + "\u2026" : notes));
        dlg().setTitle("Update available").setMessage(msg)
            .setPositiveButton("Update now", (d, w) -> startDownload(tag, apk))
            .setNegativeButton("Later", (d, w) -> { if (!manual) sp.edit().putString("skipver", tag).apply(); }).show();
    }

    void startDownload(String tag, final String apk) {
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            toast("Allow Storm to install updates, then tap Update again");
            startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName())));
            return;
        }
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(24), dp(16), dp(24), dp(8));
        final TextView tx = new TextView(this); tx.setText("Starting\u2026"); tx.setTextSize(16); box.addView(tx);
        final ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal); pb.setMax(100); box.addView(pb);
        dlCancel = false;
        final AlertDialog dg = dlg().setTitle("Downloading " + tag).setView(box).setCancelable(false)
            .setNegativeButton("Cancel", (d, w) -> dlCancel = true).create();
        dg.show();
        io.execute(() -> {
            try {
                File dir = new File(getCacheDir(), "updates"); dir.mkdirs();
                final File f = new File(dir, "Storm.apk"); if (f.exists()) f.delete();
                HttpURLConnection c = (HttpURLConnection) new URL(apk).openConnection();
                c.setRequestProperty("User-Agent", "Storm-Browser"); c.setConnectTimeout(15000); c.setReadTimeout(30000);
                c.setInstanceFollowRedirects(true);
                int len = c.getContentLength(); InputStream in = c.getInputStream(); FileOutputStream out = new FileOutputStream(f);
                byte[] buf = new byte[16384]; int n, last = -1; long got = 0;
                while ((n = in.read(buf)) > 0) {
                    if (dlCancel) { out.close(); in.close(); f.delete(); runOnUiThread(dg::dismiss); return; }
                    out.write(buf, 0, n); got += n;
                    if (len > 0) {
                        final int pc = (int) (got * 100 / len);
                        if (pc != last) { last = pc; runOnUiThread(() -> { pb.setProgress(pc); tx.setText(pc + "%"); }); }
                    }
                }
                out.close(); in.close();
                if (f.length() < 100000) throw new Exception("bad file");
                runOnUiThread(() -> { dg.dismiss(); installApk(f); });
            } catch (Exception e) { runOnUiThread(() -> { dg.dismiss(); toast("Download failed"); }); }
        });
    }

    void installApk(File f) {
        try {
            Uri u = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
            Intent i = new Intent(Intent.ACTION_VIEW); i.setDataAndType(u, "application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) { toast("Couldn't open the installer"); }
    }

    // ================= wallpapers (home page background) =================
    ArrayList<String> wallList() {
        ArrayList<String> l = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(sp.getString("walls", "[]"));
            for (int i = 0; i < a.length(); i++) if (new File(getFilesDir(), a.getString(i)).exists()) l.add(a.getString(i));
        } catch (Exception e) { }
        return l;
    }

    void saveWalls(ArrayList<String> l) { sp.edit().putString("walls", new JSONArray(l).toString()).apply(); }

    Bitmap decodeImg(File f, int max) {
        if (!f.exists()) return null;
        BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true; BitmapFactory.decodeFile(f.getPath(), o);
        int ss = 1; while (o.outWidth / ss > max || o.outHeight / ss > max) ss *= 2;
        o = new BitmapFactory.Options(); o.inSampleSize = ss;
        return BitmapFactory.decodeFile(f.getPath(), o);
    }

    String wallFor(Tab t) {
        ArrayList<String> l = wallList(); if (l.isEmpty() || t == null || t.priv) return null;
        if (sp.getBoolean("wall_shuf", false) && l.size() > 1) {
            if (t.wi < 0) t.wi = new java.util.Random().nextInt(l.size());
            return l.get(t.wi % l.size());
        }
        int sel = sp.getInt("wall_sel", -1);
        return sel >= 0 && sel < l.size() ? l.get(sel) : null;
    }

    Bitmap wallBitmap(Tab t) {
        String f = wallFor(t); if (f == null) return null;
        int blur = sp.getInt("wall_blur", 0); String key = f + "|" + blur;
        if (key.equals(wallKey) && wallBmp != null) return wallBmp;
        Bitmap b = decodeImg(new File(getFilesDir(), f), 1600); if (b == null) return null;
        if (blur > 0) {
            float k = 1f / (1f + blur * .7f);
            Bitmap sm = Bitmap.createScaledBitmap(b, Math.max(8, (int) (b.getWidth() * k)), Math.max(8, (int) (b.getHeight() * k)), true);
            b = Bitmap.createScaledBitmap(sm, b.getWidth(), b.getHeight(), true);
        }
        wallBmp = b; wallKey = key; return b;
    }

    void pickWalls() {
        Intent it = new Intent(Intent.ACTION_GET_CONTENT); it.setType("image/*"); it.addCategory(Intent.CATEGORY_OPENABLE);
        it.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(Intent.createChooser(it, "Choose wallpapers"), 90);
    }

    void addWalls(ArrayList<Uri> us) {
        if (us.isEmpty()) return;
        final int total = Math.min(us.size(), 12); final AtomicInteger left = new AtomicInteger(total);
        for (int i = 0; i < total; i++) {
            final String name = "wall_" + System.currentTimeMillis() + "_" + i + ".jpg";
            saveImage(us.get(i), name, 2400, () -> {
                ArrayList<String> l = wallList(); l.add(name); saveWalls(l); sp.edit().putInt("wall_sel", l.size() - 1).putBoolean("wall_shuf", false).apply();
                if (left.decrementAndGet() == 0) {
                    wallKey = null; ach("wallpaper", 1); toast(total > 1 ? total + " wallpapers added" : "Wallpaper set"); rebuildHome();
                    if (library.getVisibility() == View.VISIBLE) buildSettings();
                }
            });
        }
    }

    View slider(final String label, final String key, int max, int def) {
        LinearLayout b = new LinearLayout(this); b.setOrientation(LinearLayout.VERTICAL);
        final String unit = key.equals("wall_blur") ? " px" : " %";
        final TextView t = L(label + " \u00B7 " + sp.getInt(key, def) + unit, 11, INK); b.addView(t);
        SeekBar sk = new SeekBar(this); sk.setMax(max); sk.setProgress(sp.getInt(key, def));
        sk.setProgressTintList(ColorStateList.valueOf(INK)); sk.setThumbTintList(ColorStateList.valueOf(accentColor()));
        sk.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) { t.setText(label + " \u00B7 " + p + unit); }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { sp.edit().putInt(key, s.getProgress()).apply(); wallKey = null; rebuildHome(); }
        });
        b.addView(sk, new LinearLayout.LayoutParams(-1, dp(36)));
        return b;
    }

    // ================= minimize: floating tab bubbles =================
    int firstVisible(int skip) {
        for (int d = 1; d <= tabs.size(); d++) {
            int a = skip - d, b = skip + d;
            if (a >= 0 && a < tabs.size() && !tabs.get(a).min) return a;
            if (b >= 0 && b < tabs.size() && !tabs.get(b).min) return b;
        }
        return -1;
    }

    void ensureVisibleCur() {
        Tab c = cur();
        if (c != null && c.min) {
            int n = firstVisible(cur);
            if (n >= 0) cur = n; else { newTab(null, false); return; }
        }
        showCurrent();
    }

    void minimizeTab(Tab t) {
        if (t == null || t.url.isEmpty()) { toast("Open a page first, then minimize it"); return; }
        int idx = tabs.indexOf(t);
        if (t == cur()) snap(t);
        t.min = true; t.bx = -1;
        if (t == cur()) {
            int n = firstVisible(idx);
            if (n >= 0) select(n); else newTab(null, false);
        }
        ach("minimize", 1);
        confirmH(); refreshBubbles(); refreshUI(); toast("Tab minimized \u2014 tap its bubble to bring it back");
    }

    // bring a floating tab back; optionally float the tab you were on (asks first by default)
    void restoreTab(final Tab t) {
        final Tab c = cur();
        final Runnable show = () -> { t.min = false; select(tabs.indexOf(t)); refreshBubbles(); refreshUI(); };
        if (c == null || c == t || c.url.isEmpty() || c.min) { show.run(); return; }
        int mode = sp.getInt("min_mode", 0);
        if (mode == 2) { show.run(); return; }
        final Runnable both = () -> {
            snap(c); c.min = true; c.bx = -1; t.min = false; cur = tabs.indexOf(t); showCurrent(); refreshBubbles(); refreshUI(); confirmH();
        };
        if (mode == 1) { both.run(); return; }
        String name = c.title == null || c.title.isEmpty() ? hostOf(c.url) : c.title;
        dlg().setTitle("Float your current tab?")
            .setMessage("Minimize \u201C" + (name.length() > 40 ? name.substring(0, 40) + "\u2026" : name) + "\u201D into a floating bubble so you can jump back to it?")
            .setPositiveButton("Float it", (d, w) -> both.run())
            .setNegativeButton("Just switch", (d, w) -> show.run())
            .setNeutralButton("Cancel", null).show();
    }

    boolean bubbleHit(float x, float y) {
        int[] l = new int[2];
        for (int i = 0; i < bubbleLayer.getChildCount(); i++) {
            View b = bubbleLayer.getChildAt(i); b.getLocationOnScreen(l);
            if (x >= l[0] && x <= l[0] + b.getWidth() && y >= l[1] && y <= l[1] + b.getHeight()) return true;
        }
        return false;
    }

    void refreshBubbles() {
        if (bubbleLayer == null) return;
        bubbleLayer.removeAllViews();
        int n = 0;
        for (Tab t : tabs) if (t.min) bubbleLayer.addView(makeBubble(t, n++), new FrameLayout.LayoutParams(dp(62), dp(62), Gravity.TOP | Gravity.START));
    }

    View makeBubble(final Tab t, int index) {
        final int W = getResources().getDisplayMetrics().widthPixels, H = getResources().getDisplayMetrics().heightPixels;
        final int sz = dp(62), fill = t.priv ? PURPLE : accentColor();
        FrameLayout b = new FrameLayout(this); b.setBackground(box(fill, INK)); b.setElevation(dp(10));
        String host = hostOf(t.url); String ltr = host.isEmpty() ? "?" : host.substring(0, 1);
        TextView big = D(ltr, 28, on(fill)); big.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-1, -1); bp.bottomMargin = dp(10); b.addView(big, bp);
        TextView sm = L(host.length() > 9 ? host.substring(0, 9) : host, 8, on(fill)); sm.setGravity(Gravity.CENTER); sm.setSingleLine(true);
        b.addView(sm, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM)); sm.setPadding(0, 0, 0, dp(3));
        TextView x = L("\u2715", 9, on(fill)); x.setGravity(Gravity.CENTER);
        x.setOnClickListener(v -> { rejectH(); int i = tabs.indexOf(t); if (i >= 0) { closeTab(i); refreshBubbles(); } });
        b.addView(x, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.TOP | Gravity.END));
        if (t.bx < 0) { t.bx = W - sz - dp(8); t.by = H * .26f + index * (sz + dp(8)); }
        b.setTranslationX(t.bx); b.setTranslationY(t.by);
        final float[] st = new float[4]; final boolean[] moved = {false};
        b.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                st[0] = e.getRawX(); st[1] = e.getRawY(); st[2] = v.getTranslationX(); st[3] = v.getTranslationY(); moved[0] = false;
                v.animate().setStartDelay(0).scaleX(1.1f).scaleY(1.1f).setDuration(90).start(); return true;
            } else if (a == MotionEvent.ACTION_MOVE) {
                float dx = e.getRawX() - st[0], dy = e.getRawY() - st[1];
                if (!moved[0] && Math.hypot(dx, dy) > dp(8)) moved[0] = true;
                if (moved[0]) {
                    v.setTranslationX(Math.max(0, Math.min(W - sz, st[2] + dx)));
                    v.setTranslationY(Math.max(topInset, Math.min(H - sz - botInset, st[3] + dy)));
                }
                return true;
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                v.animate().setStartDelay(0).scaleX(1f).scaleY(1f).setDuration(120).start();
                if (a == MotionEvent.ACTION_UP && !moved[0]) { tick(); restoreTab(t); }
                else if (moved[0]) {
                    float tx = v.getTranslationX() + sz / 2f < W / 2f ? dp(8) : W - sz - dp(8);
                    v.animate().translationX(tx).setDuration(180).setInterpolator(new DecelerateInterpolator(2f)).start();
                    t.bx = tx; t.by = v.getTranslationY(); softTick();
                }
                return true;
            }
            return false;
        });
        return b;
    }

    // ================= background photo =================
    Bitmap loadBg() {
        if (homeBg == null) { File f = new File(getFilesDir(), "home_bg.jpg"); if (f.exists()) homeBg = BitmapFactory.decodeFile(f.getPath()); }
        return homeBg;
    }

    void pickBg() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT); i.setType("image/*"); i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(i, "Choose photo"), 77);
    }

    @Override protected void onActivityResult(int rc, int res, Intent d) {
        super.onActivityResult(rc, res, d);
        if (rc == 77 && res == RESULT_OK && d != null && d.getData() != null) saveBg(d.getData());
        if (rc == 90 && res == RESULT_OK && d != null) {
            ArrayList<Uri> us = new ArrayList<>();
            if (d.getClipData() != null) { for (int i = 0; i < d.getClipData().getItemCount(); i++) us.add(d.getClipData().getItemAt(i).getUri()); }
            else if (d.getData() != null) us.add(d.getData());
            addWalls(us);
        }
        if (rc == 95 && res == RESULT_OK && d != null) {
            ArrayList<Uri> us = new ArrayList<>();
            if (d.getClipData() != null) { for (int i = 0; i < d.getClipData().getItemCount(); i++) us.add(d.getClipData().getItemAt(i).getUri()); }
            else if (d.getData() != null) us.add(d.getData());
            addNoteImages(us);
        }
        if (rc == 88 && res == RESULT_OK) vpnSet(true);
        if (rc == 89 && res == RESULT_OK && d != null && d.getData() != null) importVpn(d.getData());
        if (rc >= 100 && rc < 100 + QUICK.length && res == RESULT_OK && d != null && d.getData() != null) {
            final int k = rc - 100;
            saveImage(d.getData(), "sc_" + k + ".jpg", 900, () -> { scBmp[k] = null; ach("shortcut_pic", 1); rebuildHome(); toast("Picture updated"); });
        }
    }

    void saveBg(Uri u) {
        saveImage(u, "home_bg.jpg", 1600, () -> { homeBg = null; Tab ct = cur(); if (ct != null && ct.url.isEmpty() && !ct.priv) buildHome(false, false); toast("Photo updated"); });
    }

    void rebuildHome() { Tab ct = cur(); if (ct != null && ct.url.isEmpty()) buildHome(ct.priv, false); }

    Bitmap loadSc(int i) {
        if (scBmp[i] == null) { File f = new File(getFilesDir(), "sc_" + i + ".jpg"); if (f.exists()) scBmp[i] = BitmapFactory.decodeFile(f.getPath()); }
        return scBmp[i];
    }

    void pickSc(int i) {
        Intent it = new Intent(Intent.ACTION_GET_CONTENT); it.setType("image/*"); it.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(it, "Picture for " + QUICK[i][0]), 100 + i);
    }

    void scMenu(final int i) {
        final File f = new File(getFilesDir(), "sc_" + i + ".jpg");
        String[] items = f.exists() ? new String[]{"Change picture", "Remove picture"} : new String[]{"Choose picture"};
        dlg().setTitle(QUICK[i][0]).setItems(items, (d, w) -> {
            if (w == 0) pickSc(i);
            else { f.delete(); scBmp[i] = null; rebuildHome(); toast("Picture removed"); }
        }).show();
    }

    void saveImage(final Uri u, final String name, final int max, final Runnable done) {
        io.execute(() -> {
            try {
                BitmapFactory.Options o = new BitmapFactory.Options(); o.inJustDecodeBounds = true;
                InputStream in = getContentResolver().openInputStream(u); BitmapFactory.decodeStream(in, null, o); in.close();
                int ss = 1; while (o.outWidth / ss > 2000 || o.outHeight / ss > 2000) ss *= 2;
                o = new BitmapFactory.Options(); o.inSampleSize = ss;
                in = getContentResolver().openInputStream(u); Bitmap b = BitmapFactory.decodeStream(in, null, o); in.close();
                int rot = 0;
                try {
                    InputStream in2 = getContentResolver().openInputStream(u);
                    int ori = new ExifInterface(in2).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1); in2.close();
                    rot = ori == 6 ? 90 : ori == 3 ? 180 : ori == 8 ? 270 : 0;
                } catch (Exception e) { }
                if (rot != 0) { Matrix m = new Matrix(); m.postRotate(rot); b = Bitmap.createBitmap(b, 0, 0, b.getWidth(), b.getHeight(), m, true); }
                float sc = Math.min(1f, (float) max / Math.max(b.getWidth(), b.getHeight()));
                if (sc < 1f) b = Bitmap.createScaledBitmap(b, (int) (b.getWidth() * sc), (int) (b.getHeight() * sc), true);
                FileOutputStream fo = new FileOutputStream(new File(getFilesDir(), name));
                b.compress(Bitmap.CompressFormat.JPEG, 90, fo); fo.close();
                runOnUiThread(done);
            } catch (Exception e) { runOnUiThread(() -> toast("Couldn't load that image")); }
        });
    }

    // ================= opening animation =================
    void playOpening() {
        final int H = getResources().getDisplayMetrics().heightPixels;
        final FrameLayout splash = new FrameLayout(this); splash.setBackgroundColor(PAPER); splash.setClickable(true);
        FrameLayout blk = new FrameLayout(this); blk.setBackgroundColor(ORANGE);
        ImageView ar = new ImageView(this); ar.setImageResource(R.drawable.ic_arrow); ar.setColorFilter(WHITE);
        blk.addView(ar, new FrameLayout.LayoutParams(dp(110), dp(110), Gravity.BOTTOM | Gravity.END));
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(dp(150), dp(150), Gravity.TOP | Gravity.END);
        bp.setMargins(0, topInset + dp(24), dp(20), 0); splash.addView(blk, bp);
        TextView big = D("Storm", 112, INK); big.setTextScaleX(mini ? 1f : dScale * 1.15f);
        FrameLayout.LayoutParams gp = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER_VERTICAL | Gravity.START); gp.leftMargin = dp(20);
        splash.addView(big, gp);
        TextView sub = L("Web browser \u00B7 " + Calendar.getInstance().get(Calendar.YEAR), 13, INK);
        FrameLayout.LayoutParams sp1 = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START); sp1.setMargins(dp(20), 0, 0, dp(48) + botInset);
        splash.addView(sub, sp1);
        View ld = new View(this); ld.setBackgroundColor(INK); ld.setPivotX(0); ld.setScaleX(0f);
        splash.addView(ld, new FrameLayout.LayoutParams(-1, dp(10), Gravity.BOTTOM));
        wrapper.addView(splash, new FrameLayout.LayoutParams(-1, -1));

        big.setAlpha(0f); big.setTranslationX(-dp(90));
        big.animate().alpha(1f).translationX(0).setDuration(520).setInterpolator(new DecelerateInterpolator(2.5f)).start();
        blk.setTranslationY(-dp(260));
        blk.animate().translationY(0).setStartDelay(120).setDuration(480).setInterpolator(new DecelerateInterpolator(2f)).start();
        ld.animate().scaleX(1f).setDuration(950).setInterpolator(new LinearInterpolator()).start();
        dock.setTranslationY(dp(140));
        splash.postDelayed(() -> {
            splash.animate().translationY(-H).setDuration(520).setInterpolator(new AccelerateInterpolator(1.6f))
                .withEndAction(() -> wrapper.removeView(splash)).start();
            dock.animate().setStartDelay(220).translationY(0).setDuration(420).setInterpolator(new DecelerateInterpolator(2f)).start();
        }, 1050);
    }

    // ================= touch ripple (square) =================
    class Ripples extends View {
        final ArrayList<float[]> xy = new ArrayList<>(); final ArrayList<Long> ts = new ArrayList<>();
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Ripples() { super(MainActivity.this); setClickable(false); setFocusable(false); }
        void spawn(float x, float y) { xy.add(new float[]{x, y}); ts.add(System.nanoTime()); invalidate(); }
        @Override protected void onDraw(Canvas c) {
            long now = System.nanoTime(); int col = accentColor() & 0xFFFFFF;
            for (int i = xy.size() - 1; i >= 0; i--) {
                float k = (now - ts.get(i)) / 520e6f;
                if (k >= 1f) { xy.remove(i); ts.remove(i); continue; }
                float e = 1f - (1f - k) * (1f - k); float r = dp(6) + dp(70) * e;
                float x = xy.get(i)[0], y = xy.get(i)[1];
                p.setStyle(Paint.Style.FILL); p.setColor(col | ((int) (90 * (1f - k)) << 24));
                c.drawRect(x - r, y - r, x + r, y + r, p);
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(LW); p.setColor((INK & 0xFFFFFF) | ((int) (230 * (1f - k)) << 24));
                c.drawRect(x - r, y - r, x + r, y + r, p);
            }
            if (!xy.isEmpty()) postInvalidateOnAnimation();
        }
    }

    // ================= motion blur while scrolling (Android 12+) =================
    void attachMotion(ScrollView sv, final View target) { sv.setOnScrollChangeListener((v, x, y, ox, oy) -> motion(target, y - oy)); }

    void motion(View t, int dy) {
        if (Build.VERSION.SDK_INT < 31 || !blurOn) return;
        float lvl = Math.min(14f, Math.abs(dy) * .30f);
        if (lvl < 1.5f) return;
        if (blurTarget != null && blurTarget != t) clearBlur(blurTarget);
        blurTarget = t; blurLvl = Math.max(lvl, blurLvl * .85f);
        setBlur(t, blurLvl); hnd.removeCallbacks(blurDecay); hnd.postDelayed(blurDecay, 50);
    }

    void setBlur(View t, float r) {
        if (Build.VERSION.SDK_INT < 31) return;
        try { t.setRenderEffect(RenderEffect.createBlurEffect(0.01f, r, Shader.TileMode.CLAMP)); } catch (Throwable e) { }
    }

    void clearBlur(View t) {
        if (Build.VERSION.SDK_INT < 31) return;
        try { t.setRenderEffect(null); } catch (Throwable e) { }
    }

    // ================= background media =================
    class MediaBridge {
        @JavascriptInterface public void state(final boolean playing, final String title) { runOnUiThread(() -> onMedia(playing, title)); }
    }

    final Runnable mediaStop = () -> {
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (am == null || !am.isMusicActive()) { mediaOn = false; try { stopService(new Intent(this, MediaService.class)); } catch (Throwable e) { } }
    };

    void injectMedia(WebView v) {
        v.evaluateJavascript(MEDIA_JS.replace("%SPOOF%", sp.getBoolean("bgplay", true) ? SPOOF_JS : ""), null);
    }

    void onMedia(boolean playing, String title) {
        if (!sp.getBoolean("bgplay", true)) return;
        if (title != null && !title.isEmpty()) mediaTitle = title;
        hnd.removeCallbacks(mediaStop);
        if (playing) {
            mediaOn = true;
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED)
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 5);
            startMedia(mediaTitle, true);
        } else if (mediaOn) { startMedia(mediaTitle, false); hnd.postDelayed(mediaStop, 120000); }
    }

    void startMedia(String title, boolean playing) {
        try {
            Intent i = new Intent(this, MediaService.class); i.putExtra("title", title == null ? "Playing" : title); i.putExtra("playing", playing);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        } catch (Throwable e) { }
    }

    static void navCmd() {
        final MainActivity a = inst;
        if (a != null) a.runOnUiThread(() -> { if (a.mapsWv != null) a.mapsWv.evaluateJavascript("window.stormEndNav&&window.stormEndNav()", null); });
    }

    // while navigating, leaving the app shrinks Maps into a floating picture-in-picture window
    @Override protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        if (mapsOpen && navActive && Build.VERSION.SDK_INT >= 26) {
            try { enterPictureInPictureMode(new android.app.PictureInPictureParams.Builder().setAspectRatio(new android.util.Rational(9, 16)).build()); } catch (Exception e) { }
        }
    }

    @Override public void onPictureInPictureModeChanged(boolean pip, android.content.res.Configuration cfg) {
        super.onPictureInPictureModeChanged(pip, cfg);
        if (mapsWv != null) mapsWv.evaluateJavascript("window.stormPip&&window.stormPip(" + pip + ")", null);
    }

    @Override protected void onStop() {
        super.onStop();
        if (navActive && mapsWv != null) { mapsWv.resumeTimers(); }
    }

    static void cmd(final String c) { final MainActivity a = inst; if (a != null) a.runOnUiThread(() -> a.mediaCmd(c)); }

    void mediaCmd(String c) {
        for (Tab t : tabs) if (t.web != null) t.web.evaluateJavascript("window.__stormCmd&&window.__stormCmd('" + c + "')", null);
        startMedia(mediaTitle, !c.equals("pause"));
    }

    // ================= web =================
    boolean isBlocked(WebResourceRequest r) {
        Uri u = r.getUrl(); String host = u.getHost(); if (host == null) return false;
        for (String h = host.toLowerCase(); ; ) {
            if (ADSET.contains(h)) return true;
            int d = h.indexOf('.'); if (d < 0) break; h = h.substring(d + 1);
        }
        String full = u.toString().toLowerCase();
        for (String p : PATS) if (full.contains(p)) return true;
        return false;
    }

    void countBlocked() {
        int n = blocked.incrementAndGet(); if (n % 20 == 0) sp.edit().putInt("blk_total", n).apply();
        if (n == 10 || n == 1000) runOnUiThread(() -> achSyncAds());
    }

    void applyAds(Tab t, WebView w) {
        try {
            if (t.adHandle != null) { t.adHandle.remove(); t.adHandle = null; }
            if (blockAds && WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT))
                t.adHandle = WebViewCompat.addDocumentStartJavaScript(w, ADS_JS, new HashSet<>(Collections.singletonList("*")));
        } catch (Throwable e) { }
    }

    void applyAdsAll() { for (Tab t : tabs) if (t.web != null) applyAds(t, t.web); }

    void hideCustom() {
        if (customView == null) return;
        wrapper.removeView(customView); customView = null;
        if (customCb != null) customCb.onCustomViewHidden();
    }

    WebView makeWeb(final Tab t) {
        final WebView w = new SWebView(this);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false); s.setLoadWithOverviewMode(true); s.setUseWideViewPort(true);
        s.setMediaPlaybackRequiresUserGesture(false); s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setUserAgentString(t.desktop ? DESKTOP_UA : chromeUA());
        if (t.priv) { s.setCacheMode(WebSettings.LOAD_NO_CACHE); s.setSaveFormData(false); }
        s.setJavaScriptCanOpenWindowsAutomatically(true); s.setSupportMultipleWindows(true);
        try {
            // Google (and other sign-in pages) refuse apps that announce themselves with this header
            if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) WebSettingsCompat.setRequestedWithHeaderOriginAllowList(s, new HashSet<String>());
            if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_ENABLE)) WebSettingsCompat.setSafeBrowsingEnabled(s, true);
        } catch (Throwable e) { }
        CookieManager.getInstance().setAcceptThirdPartyCookies(w, false);
        w.setBackgroundColor(oled ? PAPER : WHITE); w.setOverScrollMode(View.OVER_SCROLL_NEVER);
        w.addJavascriptInterface(new MediaBridge(), "StormMedia");
        applyAds(t, w);
        setupMeet(w);
        setupWebMusic(w);
        if (Build.VERSION.SDK_INT >= 29 && oled && sp.getBoolean("darkpages", true)) s.setForceDark(WebSettings.FORCE_DARK_ON);
        w.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) { dx0 = e.getX(); dy0 = e.getY(); dt0 = e.getEventTime(); }
            else if (a == MotionEvent.ACTION_UP && t == cur() && Math.abs(e.getX() - dx0) < dp(10)
                && Math.abs(e.getY() - dy0) < dp(10) && e.getEventTime() - dt0 < 350) { /* tapping the page does not reveal the bar */ }
            return false;
        });
        w.setOnScrollChangeListener((v, sx, sy, ox, oy) -> {
            motion(w, sy - oy);
            if (t == cur() && autoHide && barsShown && !editing && Math.abs(sy - oy) > dp(10) && System.currentTimeMillis() - revealAt > 1200) hideBars();
        });
        w.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                if (blockAds && !r.isForMainFrame() && isBlocked(r)) {
                    countBlocked();
                    return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
                }
                return null;
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String sc = r.getUrl().getScheme();
                if ("http".equals(sc) || "https".equals(sc) || "about".equals(sc) || "file".equals(sc)) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (Exception e) { toast("No app to open link"); }
                return true;
            }
            @Override public void onPageStarted(WebView v, String url, Bitmap f) {
                CookieManager.getInstance().setAcceptThirdPartyCookies(v, isGoogleUrl(url));
                t.url = url; injectMedia(v); if (blockAds) v.evaluateJavascript(ADS_JS, null);
                if (t == cur()) { bar.setVisibility(View.VISIBLE); setUrlText(url); refreshUI(); if (autoHide) hideSoon(); else showBars(); }
            }
            @Override public void onPageFinished(WebView v, String url) {
                t.title = v.getTitle() == null ? url : v.getTitle(); injectMedia(v); if (blockAds) v.evaluateJavascript(ADS_JS, null);
                if (!t.priv) { addHistory(t.title, url); ach("site", 1); ach("sites5", 1); ach("sites25", 1); }
                if (t == cur()) { bar.setVisibility(View.INVISIBLE); refreshUI(); }
            }
        });
        w.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v, int p) { if (t == cur()) bar.setProgress(p); }
            @Override public void onReceivedTitle(WebView v, String title) { t.title = title; }
            @Override public void onShowCustomView(View v, CustomViewCallback cb) {
                customView = v; customCb = cb; v.setBackgroundColor(Color.BLACK);
                wrapper.addView(v, new FrameLayout.LayoutParams(-1, -1));
            }
            @Override public void onHideCustomView() { hideCustom(); }
            @Override public boolean onCreateWindow(WebView v, boolean isDialog, boolean userGesture, android.os.Message msg) {
                if (!userGesture) return false;   // pop-ups nobody asked for stay blocked
                Tab nt = new Tab(); nt.priv = t.priv; nt.desktop = t.desktop; nt.opener = t; nt.url = "about:blank";
                tabs.add(nt); nt.web = makeWeb(nt);
                ((WebView.WebViewTransport) msg.obj).setWebView(nt.web); msg.sendToTarget();
                achSet("tabs3", tabs.size()); select(tabs.size() - 1);
                return true;
            }
            @Override public void onCloseWindow(final WebView popup) {
                runOnUiThread(() -> {
                    for (int i = 0; i < tabs.size(); i++) if (tabs.get(i).web == popup) {
                        Tab op = tabs.get(i).opener; closeTab(i);
                        int oi = op == null ? -1 : tabs.indexOf(op); if (oi >= 0) select(oi);
                        break;
                    }
                });
            }
            @Override public void onPermissionRequest(final PermissionRequest req) {
                runOnUiThread(() -> {
                    boolean meet = req.getOrigin() != null && "meet.google.com".equals(req.getOrigin().getHost());
                    if (!meet) { req.deny(); return; }
                    final ArrayList<String> res = new ArrayList<>(), need = new ArrayList<>();
                    for (String r : req.getResources()) {
                        if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(r)) { res.add(r); if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) need.add(android.Manifest.permission.RECORD_AUDIO); }
                        else if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(r)) { res.add(r); if (checkSelfPermission(android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) need.add(android.Manifest.permission.CAMERA); }
                    }
                    if (res.isEmpty()) { req.deny(); return; }
                    String[] ra = res.toArray(new String[0]);
                    if (need.isEmpty()) { req.grant(ra); return; }
                    if (pendingPerm != null) pendingPerm.deny();
                    pendingPerm = req; pendingRes = ra;
                    requestPermissions(need.toArray(new String[0]), 33);
                });
            }
            @Override public void onPermissionRequestCanceled(PermissionRequest r) { if (pendingPerm == r) pendingPerm = null; }
        });
        w.setDownloadListener((url, ua, cd, mime, len) -> onDownloadRequest(url, ua, cd, mime, len));
        w.setOnLongClickListener(v -> {
            WebView.HitTestResult r = w.getHitTestResult(); int ty = r.getType(); final String ex = r.getExtra();
            if (ex != null) hap(HapticFeedbackConstants.LONG_PRESS);
            if (ex != null && (ty == WebView.HitTestResult.SRC_ANCHOR_TYPE || ty == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE)) {
                dlg().setTitle(ex).setItems(new String[]{"Open in new tab", "Copy link"}, (d, k) -> {
                    if (k == 0) newTab(ex, t.priv);
                    else ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("url", ex));
                }).show();
                return true;
            }
            return false;
        });
        return w;
    }
}
