package com.storm.browser;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;

/** Foreground service that keeps Storm navigation (GPS, voice, rerouting) alive when the app is not on screen. */
public class NavService extends Service {
    static final String CH = "storm_nav";
    PowerManager.WakeLock wl;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(CH, "Navigation", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "storm:nav");
        wl.acquire(6 * 60 * 60 * 1000L);
    }

    @Override public int onStartCommand(Intent in, int flags, int id) {
        String a = in == null ? null : in.getAction();
        if ("end".equals(a)) { MainActivity.navCmd(); return START_NOT_STICKY; }
        if (MainActivity.inst == null) { stopSelf(); return START_NOT_STICKY; }
        String title = in != null && in.getStringExtra("title") != null ? in.getStringExtra("title") : "Navigating";
        String text = in != null && in.getStringExtra("text") != null ? in.getStringExtra("text") : "";
        show(title, text);
        return START_NOT_STICKY;
    }

    void show(String title, String text) {
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CH) : new Notification.Builder(this);
        b.setSmallIcon(R.drawable.ic_arrow).setContentTitle(title).setContentText(text)
            .setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT))
            .setOngoing(true).setOnlyAlertOnce(true).setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(new Notification.Action.Builder(Icon.createWithResource(this, android.R.drawable.ic_menu_close_clear_cancel), "End navigation",
                PendingIntent.getService(this, 21, new Intent(this, NavService.class).setAction("end"), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)).build());
        if (Build.VERSION.SDK_INT >= 26) b.setCategory(Notification.CATEGORY_NAVIGATION);
        Notification n = b.build();
        if (Build.VERSION.SDK_INT >= 29) startForeground(8, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
        else startForeground(8, n);
    }

    @Override public void onDestroy() {
        if (wl != null && wl.isHeld()) wl.release();
        super.onDestroy();
    }
}
