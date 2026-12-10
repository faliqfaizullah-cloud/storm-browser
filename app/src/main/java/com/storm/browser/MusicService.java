package com.storm.browser;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Icon;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.MediaStore;
import android.util.Size;

import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** Plays the music Storm finds on the device. Keeps going in the background with lock-screen controls. */
public class MusicService extends Service implements MediaPlayer.OnCompletionListener, AudioManager.OnAudioFocusChangeListener {
    static final String CH = "storm_music";
    static MusicService inst;
    static List<Tr> pendingQueue;
    static float speedPref = 1f;
    static int repeatPref = 0;   // 0 = all, 1 = one, 2 = off

    static class Tr {
        long id, albumId, dur; String title = "", artist = "", album = "", genre = ""; long added;
        Uri uri() { return ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id); }
    }

    MediaPlayer mp; boolean prepared, playing;
    final List<Tr> q = new ArrayList<>(); int idx = -1;
    MediaSession ms; AudioManager am; AudioFocusRequest focusReq; PowerManager.WakeLock wl;
    Bitmap art; long artFor = -1;
    final Handler h = new Handler(Looper.getMainLooper());
    final AudioAttributes attrs = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
    final BroadcastReceiver noisy = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { pause(); }
    };

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        inst = this;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(CH, "Music", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "storm:music"); wl.acquire(8 * 60 * 60 * 1000L);
        am = (AudioManager) getSystemService(AUDIO_SERVICE);
        ms = new MediaSession(this, "StormMusic");
        ms.setCallback(new MediaSession.Callback() {
            @Override public void onPlay() { resume(); }
            @Override public void onPause() { pause(); }
            @Override public void onSkipToNext() { next(); }
            @Override public void onSkipToPrevious() { prev(); }
            @Override public void onSeekTo(long pos) { seek((int) pos); }
            @Override public void onStop() { stopAll(); }
        });
        ms.setActive(true);
        registerReceiver(noisy, new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY));
    }

    @Override public int onStartCommand(Intent in, int flags, int id) {
        String a = in == null ? null : in.getAction();
        if ("play".equals(a)) {
            List<Tr> p = pendingQueue; pendingQueue = null;
            if (p == null || p.isEmpty()) { if (idx < 0) { stopSelf(); } return START_NOT_STICKY; }
            q.clear(); q.addAll(p); idx = -1;
            Tr t = q.get(0);
            fg(build(t, true));
            play(0);
        } else if (a != null) {
            if (idx < 0 && q.isEmpty()) { stopSelf(); return START_NOT_STICKY; }
            switch (a) {
                case "toggle": if (playing) pause(); else resume(); break;
                case "next": next(); break;
                case "prev": prev(); break;
                case "stop": stopAll(); break;
            }
        }
        return START_NOT_STICKY;
    }

    // ---- controls (also called from the page through MainActivity) ----
    static void cmd(String a, long v) {
        MusicService s = inst; if (s == null) return;
        s.h.post(() -> {
            switch (a) {
                case "toggle": if (s.playing) s.pause(); else s.resume(); break;
                case "pause": s.pause(); break;
                case "next": s.next(); break;
                case "prev": s.prev(); break;
                case "seek": s.seek((int) v); break;
                case "stop": s.stopAll(); break;
            }
        });
    }

    static void setSpeed(float v) { speedPref = v; MusicService s = inst; if (s != null) s.h.post(s::applySpeed); }
    static void setRepeat(int v) { repeatPref = v; }

    void applySpeed() {
        if (Build.VERSION.SDK_INT >= 23 && mp != null && prepared && playing) {
            try { mp.setPlaybackParams(mp.getPlaybackParams().setSpeed(speedPref)); } catch (Exception e) { }
        }
    }

    static JSONObject state() {
        JSONObject o = new JSONObject();
        MusicService s = inst;
        try {
            if (s == null || s.idx < 0 || s.idx >= s.q.size()) return o;
            Tr t = s.q.get(s.idx);
            o.put("id", t.id); o.put("playing", s.playing);
            o.put("pos", s.prepared && s.mp != null ? s.mp.getCurrentPosition() : 0);
            o.put("dur", s.prepared && s.mp != null ? s.mp.getDuration() : t.dur);
        } catch (Exception e) { }
        return o;
    }

    void play(int i) {
        if (i < 0 || i >= q.size()) { stopAll(); return; }
        idx = i; final Tr t = q.get(i); prepared = false;
        try {
            if (mp == null) {
                mp = new MediaPlayer(); mp.setAudioAttributes(attrs); mp.setOnCompletionListener(this);
                mp.setOnErrorListener((m, w, e) -> { prepared = false; h.post(this::next); return true; });
            }
            mp.reset(); mp.setDataSource(this, t.uri());
            mp.setOnPreparedListener(m -> { prepared = true; if (focus()) { m.start(); playing = true; applySpeed(); } refresh(); });
            mp.prepareAsync();
        } catch (Exception e) { h.post(this::next); return; }
        loadArt(t); refresh();
    }

    void resume() { if (mp == null || !prepared) return; if (focus()) { mp.start(); playing = true; applySpeed(); refresh(); } }
    void pause() { if (mp != null && prepared && playing) { mp.pause(); playing = false; refresh(); } }
    void next() { if (q.isEmpty()) return; play((idx + 1) % q.size()); }
    void prev() { if (q.isEmpty()) return; if (prepared && mp != null && mp.getCurrentPosition() > 4000) { seek(0); return; } play((idx - 1 + q.size()) % q.size()); }
    void seek(int ms) { if (mp != null && prepared) { mp.seekTo(Math.max(0, ms)); refresh(); } }
    @Override public void onCompletion(MediaPlayer m) {
        if (repeatPref == 1) play(idx);
        else if (repeatPref == 2 && idx >= q.size() - 1) { playing = false; refresh(); }
        else next();
    }

    void stopAll() {
        playing = false; idx = -1; q.clear();
        try { if (mp != null) { mp.reset(); } } catch (Exception e) { }
        stopForeground(true); stopSelf();
    }

    boolean focus() {
        if (am == null) return true;
        if (Build.VERSION.SDK_INT >= 26) {
            if (focusReq == null) focusReq = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attrs).setOnAudioFocusChangeListener(this).build();
            return am.requestAudioFocus(focusReq) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        }
        return am.requestAudioFocus(this, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
    }

    @Override public void onAudioFocusChange(int c) {
        if (mp == null) return;
        if (c == AudioManager.AUDIOFOCUS_LOSS || c == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) pause();
        else if (c == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) mp.setVolume(0.3f, 0.3f);
        else if (c == AudioManager.AUDIOFOCUS_GAIN) mp.setVolume(1f, 1f);
    }

    // ---- artwork + notification ----
    static Bitmap art(Context c, long id, long albumId, int px) {
        Bitmap b = null;
        try {
            if (Build.VERSION.SDK_INT >= 29) b = c.getContentResolver().loadThumbnail(ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id), new Size(px, px), null);
        } catch (Exception e) { }
        if (b == null) {
            try {
                Uri u = ContentUris.withAppendedId(Uri.parse("content://media/external/audio/albumart"), albumId);
                InputStream in = c.getContentResolver().openInputStream(u); b = BitmapFactory.decodeStream(in); if (in != null) in.close();
            } catch (Exception e) { }
        }
        if (b != null && (b.getWidth() > px || b.getHeight() > px)) b = Bitmap.createScaledBitmap(b, px, Math.max(1, b.getHeight() * px / Math.max(1, b.getWidth())), true);
        return b;
    }

    void loadArt(final Tr t) {
        if (artFor == t.id) return;
        art = null; artFor = t.id;
        new Thread(() -> { Bitmap b = art(this, t.id, t.albumId, 400); h.post(() -> { if (artFor == t.id) { art = b; refresh(); } }); }).start();
    }

    PendingIntent svc(String a) {
        return PendingIntent.getService(this, a.hashCode(), new Intent(this, MusicService.class).setAction(a), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    Notification build(Tr t, boolean pl) {
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CH) : new Notification.Builder(this);
        b.setSmallIcon(R.drawable.ic_arrow).setContentTitle(t.title).setContentText(t.artist.isEmpty() ? "Storm Music" : t.artist)
            .setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT))
            .setOngoing(pl).setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(new Notification.Action.Builder(Icon.createWithResource(this, android.R.drawable.ic_media_previous), "Previous", svc("prev")).build())
            .addAction(new Notification.Action.Builder(Icon.createWithResource(this, pl ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play), pl ? "Pause" : "Play", svc("toggle")).build())
            .addAction(new Notification.Action.Builder(Icon.createWithResource(this, android.R.drawable.ic_media_next), "Next", svc("next")).build())
            .setStyle(new Notification.MediaStyle().setMediaSession(ms.getSessionToken()).setShowActionsInCompactView(0, 1, 2));
        if (art != null) b.setLargeIcon(art);
        return b.build();
    }

    void fg(Notification n) {
        if (Build.VERSION.SDK_INT >= 29) startForeground(10, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK); else startForeground(10, n);
    }

    void refresh() {
        if (idx < 0 || idx >= q.size()) return;
        Tr t = q.get(idx);
        MediaMetadata.Builder mb = new MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE, t.title).putString(MediaMetadata.METADATA_KEY_ARTIST, t.artist)
            .putString(MediaMetadata.METADATA_KEY_ALBUM, t.album).putLong(MediaMetadata.METADATA_KEY_DURATION, t.dur);
        if (art != null) mb.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, art);
        ms.setMetadata(mb.build());
        long pos = prepared && mp != null ? mp.getCurrentPosition() : 0;
        ms.setPlaybackState(new PlaybackState.Builder().setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE | PlaybackState.ACTION_PLAY_PAUSE | PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SKIP_TO_PREVIOUS | PlaybackState.ACTION_SEEK_TO | PlaybackState.ACTION_STOP)
            .setState(playing ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED, pos, 1f).build());
        Notification n = build(t, playing);
        fg(n);
        if (!playing) stopForeground(false);
    }

    @Override public void onDestroy() {
        inst = null;
        try { unregisterReceiver(noisy); } catch (Exception e) { }
        try { if (mp != null) { mp.release(); mp = null; } } catch (Exception e) { }
        if (ms != null) { ms.setActive(false); ms.release(); }
        if (wl != null && wl.isHeld()) wl.release();
        super.onDestroy();
    }
}
