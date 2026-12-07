package com.storm.browser;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Saves Google Meet recordings (sent in chunks by the page recorder) to app storage and keeps a small index. */
public class MeetStore {
    final File dir;
    final SharedPreferences sp;
    final ExecutorService io = Executors.newSingleThreadExecutor();
    final Map<String, FileOutputStream> open = new HashMap<>();
    final Map<String, String> files = new HashMap<>();

    MeetStore(Context c) {
        File b = c.getExternalFilesDir("meet");
        if (b == null) b = new File(c.getFilesDir(), "meet");
        b.mkdirs();
        dir = b;
        sp = c.getSharedPreferences("meet", Context.MODE_PRIVATE);
    }

    synchronized JSONArray index() {
        try { return new JSONArray(sp.getString("idx", "[]")); } catch (Exception e) { return new JSONArray(); }
    }

    synchronized void save(JSONArray a) { sp.edit().putString("idx", a.toString()).apply(); }

    /** Handles one message from the page recorder. Returns "start", "stop", "error" or null. */
    String handle(final String json) {
        try {
            final JSONObject o = new JSONObject(json);
            final String t = o.optString("t"), id = o.optString("id").replaceAll("[^A-Za-z0-9_\\-]", "");
            if ("error".equals(t)) return "error:" + o.optString("m");
            if (id.isEmpty()) return null;
            if ("start".equals(t)) {
                final String ext = o.optString("ext", "webm").replaceAll("[^a-z0-9]", "");
                final String name = id + "." + ext;
                final JSONObject m = new JSONObject();
                m.put("id", id); m.put("file", name); m.put("t", System.currentTimeMillis()); m.put("kind", o.optString("kind", "audio"));
                m.put("title", o.optString("title", "Meeting")); m.put("dur", 0); m.put("live", true);
                synchronized (this) { JSONArray a = index(); a.put(m); save(a); files.put(id, name); }
                io.execute(() -> { try { open.put(id, new FileOutputStream(new File(dir, name), true)); } catch (Exception e) { } });
                return "start";
            }
            if ("chunk".equals(t)) {
                final String d = o.optString("d");
                io.execute(() -> {
                    try { FileOutputStream f = open.get(id); if (f != null) f.write(Base64.decode(d, Base64.DEFAULT)); } catch (Exception e) { }
                });
                return null;
            }
            if ("stop".equals(t)) {
                final int dur = o.optInt("dur", 0);
                io.execute(() -> {
                    try { FileOutputStream f = open.remove(id); if (f != null) { f.flush(); f.close(); } } catch (Exception e) { }
                    synchronized (MeetStore.this) {
                        try {
                            JSONArray a = index();
                            for (int i = 0; i < a.length(); i++) { JSONObject m = a.getJSONObject(i); if (id.equals(m.optString("id"))) { m.put("dur", dur); m.put("live", false); } }
                            save(a);
                        } catch (Exception e) { }
                    }
                });
                return "stop";
            }
        } catch (Exception e) { }
        return null;
    }

    /** Recordings, newest first, with size and a file:// URL. Entries whose file is gone are dropped. */
    synchronized JSONArray list() {
        JSONArray out = new JSONArray(), keep = new JSONArray();
        try {
            JSONArray a = index();
            for (int i = a.length() - 1; i >= 0; i--) {
                JSONObject m = a.getJSONObject(i);
                File f = new File(dir, m.optString("file"));
                if (!f.exists()) continue;
                m.put("size", f.length()); m.put("url", "file://" + f.getAbsolutePath());
                out.put(m);
            }
            for (int i = 0; i < a.length(); i++) { JSONObject m = a.getJSONObject(i); if (new File(dir, m.optString("file")).exists()) keep.put(m); }
            if (keep.length() != a.length()) save(keep);
        } catch (Exception e) { }
        return out;
    }

    synchronized JSONObject live() {
        try {
            JSONArray a = index();
            for (int i = a.length() - 1; i >= 0; i--) { JSONObject m = a.getJSONObject(i); if (m.optBoolean("live") && open.containsKey(m.optString("id"))) return m; }
        } catch (Exception e) { }
        return null;
    }

    synchronized File file(String id) {
        try {
            JSONArray a = index();
            for (int i = 0; i < a.length(); i++) { JSONObject m = a.getJSONObject(i); if (id.equals(m.optString("id"))) return new File(dir, m.optString("file")); }
        } catch (Exception e) { }
        return null;
    }

    synchronized void delete(String id) {
        try {
            JSONArray a = index(), keep = new JSONArray();
            for (int i = 0; i < a.length(); i++) {
                JSONObject m = a.getJSONObject(i);
                if (id.equals(m.optString("id"))) { if (!open.containsKey(id)) new File(dir, m.optString("file")).delete(); else keep.put(m); } else keep.put(m);
            }
            save(keep);
        } catch (Exception e) { }
    }

    /** Close any recording that was cut short (app killed) so it keeps its partial file. */
    synchronized void closeAll() {
        for (Map.Entry<String, FileOutputStream> e : open.entrySet()) { try { e.getValue().close(); } catch (Exception x) { } }
        open.clear();
    }
}
