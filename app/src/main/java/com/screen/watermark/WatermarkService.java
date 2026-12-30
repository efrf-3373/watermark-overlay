package com.screen.watermark;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

public class WatermarkService extends Service {

    static final String ACTION_START = "com.screen.watermark.action.START";
    static final String ACTION_UPDATE = "com.screen.watermark.action.UPDATE";
    static final String ACTION_STOP = "com.screen.watermark.action.STOP";

    static final String PREFS = "screen_watermark";
    static final String PREF_TEXT = "text";
    static final String PREF_ON = "on";
    static final String PREF_SIZE = "size";
    static final String PREF_SIZES = "sizes";
    static final String PREF_DENSITY = "density";
    static final String PREF_GAP = "gap";

    private static final String CHANNEL_ID = "watermark";
    private static final int NOTIFICATION_ID = 2201;

    private static volatile boolean running;

    private WindowManager windowManager;
    private View view;
    private WindowManager.LayoutParams params;
    private String[] texts = new String[0];
    private float size = WatermarkCanvas.DEFAULT_SIZE;
    private float[] sizes = new float[0];
    private int densityPct = WatermarkCanvas.DEFAULT_DENSITY;
    private int gapDp = WatermarkCanvas.DEFAULT_GAP;

    static boolean isRunning() { return running; }

    static void setOn(Context c, boolean on) {
        c.getSharedPreferences(PREFS, 0).edit().putBoolean(PREF_ON, on).apply();
    }

    static boolean isOn(Context c) {
        return c.getSharedPreferences(PREFS, 0).getBoolean(PREF_ON, false);
    }

    static void setTexts(Context c, java.util.List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (String s : list) {
            String v = s == null ? "" : s.trim();
            if (v.isEmpty()) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(v);
        }
        c.getSharedPreferences(PREFS, 0).edit().putString(PREF_TEXT, sb.toString()).apply();
    }

    static java.util.List<String> getTexts(Context c) {
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        String raw = c.getSharedPreferences(PREFS, 0).getString(PREF_TEXT, "");
        if (raw == null) return out;
        for (String line : raw.split("\n")) {
            String v = line.trim();
            if (!v.isEmpty()) out.add(v);
        }
        return out;
    }

    static void setSize(Context c, float size) {
        c.getSharedPreferences(PREFS, 0).edit().putFloat(PREF_SIZE, size).apply();
    }

    static float getSize(Context c) {
        return c.getSharedPreferences(PREFS, 0).getFloat(PREF_SIZE, WatermarkCanvas.DEFAULT_SIZE);
    }

    static void setDensity(Context c, int pct) {
        int v = Math.max(WatermarkCanvas.MIN_DENSITY, Math.min(WatermarkCanvas.MAX_DENSITY, pct));
        c.getSharedPreferences(PREFS, 0).edit().putInt(PREF_DENSITY, v).apply();
    }

    static void setGap(Context c, int dp) {
        int v = Math.max(WatermarkCanvas.MIN_GAP, Math.min(WatermarkCanvas.MAX_GAP, dp));
        c.getSharedPreferences(PREFS, 0).edit().putInt(PREF_GAP, v).apply();
    }

    static int getGap(Context c) {
        int v = c.getSharedPreferences(PREFS, 0).getInt(PREF_GAP, WatermarkCanvas.DEFAULT_GAP);
        return Math.max(WatermarkCanvas.MIN_GAP, Math.min(WatermarkCanvas.MAX_GAP, v));
    }

    static int getDensity(Context c) {
        int v = c.getSharedPreferences(PREFS, 0).getInt(PREF_DENSITY, WatermarkCanvas.DEFAULT_DENSITY);
        return Math.max(WatermarkCanvas.MIN_DENSITY, Math.min(WatermarkCanvas.MAX_DENSITY, v));
    }

    static void setSizes(Context c, float[] list) {
        StringBuilder sb = new StringBuilder();
        if (list != null) {
            for (int i = 0; i < list.length; i++) {
                if (i > 0) sb.append(',');
                sb.append(Math.round(list[i]));
            }
        }
        c.getSharedPreferences(PREFS, 0).edit().putString(PREF_SIZES, sb.toString()).apply();
    }

    static float[] getSizes(Context c, int count) {
        float fallback = getSize(c);
        float[] out = new float[Math.max(0, count)];
        String raw = c.getSharedPreferences(PREFS, 0).getString(PREF_SIZES, "");
        String[] parts = raw == null || raw.isEmpty() ? new String[0] : raw.split(",");
        for (int i = 0; i < out.length; i++) {
            float v = fallback;
            if (i < parts.length) {
                try { v = Float.parseFloat(parts[i].trim()); } catch (Exception ignored) {}
            }
            out[i] = Math.max(WatermarkCanvas.MIN_SIZE, Math.min(WatermarkCanvas.MAX_SIZE, v));
        }
        return out;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;
        texts = getTexts(this).toArray(new String[0]);
        size = getSize(this);
        sizes = getSizes(this, texts.length);
        densityPct = getDensity(this);
        gapDp = getGap(this);
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        startForegroundCompat();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_START : intent.getAction();
        if (ACTION_STOP.equals(action)) {
            setOn(this, false);
            stopSelf();
            return START_NOT_STICKY;
        }
        if (ACTION_UPDATE.equals(action)) {
            texts = getTexts(this).toArray(new String[0]);
            size = getSize(this);
            sizes = getSizes(this, texts.length);
            densityPct = getDensity(this);
            gapDp = getGap(this);
            if (view != null) view.invalidate();
            if (texts.length == 0) {
                removeOverlay();
                setOn(this, false);
                stopSelf();
                return START_NOT_STICKY;
            }
        }
        texts = getTexts(this).toArray(new String[0]);
        size = getSize(this);
        sizes = getSizes(this, texts.length);
        densityPct = getDensity(this);
        gapDp = getGap(this);
        if (!Settings.canDrawOverlays(this)) {
            setOn(this, false);
            stopSelf();
            return START_NOT_STICKY;
        }
        if (texts.length == 0) {
            setOn(this, false);
            stopSelf();
            return START_NOT_STICKY;
        }
        addOverlay();
        setOn(this, true);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        removeOverlay();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    private void addOverlay() {
        if (view != null) return;
        view = new OverlayView(this);

        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 0;
        params.y = 0;
        if (Build.VERSION.SDK_INT >= 28) {
            params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            params.setFitInsetsTypes(0);
        }

        try {
            windowManager.addView(view, params);
        } catch (Exception e) {
            view = null;
            setOn(this, false);
            stopSelf();
        }
    }

    private void removeOverlay() {
        if (view != null) {
            try {
                windowManager.removeView(view);
            } catch (Exception ignored) {
            }
            view = null;
        }
    }

    private void startForegroundCompat() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "屏幕水印", NotificationManager.IMPORTANCE_LOW);
            channel.setShowBadge(false);
            nm.createNotificationChannel(channel);
        }

        Intent open = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(this, 1, open, PendingIntent.FLAG_IMMUTABLE);

        Intent stop = new Intent(this, WatermarkService.class).setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 2, stop, PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("屏幕水印")
                .setContentText("水印正在显示")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setOngoing(true)
                .setContentIntent(openPi)
                .addAction(new Notification.Action.Builder(null, "关闭水印", stopPi).build());

        startForeground(NOTIFICATION_ID, builder.build());
    }

    private class OverlayView extends View {
        OverlayView(Context c) { super(c); }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            WatermarkCanvas.draw(canvas, texts, sizes, WatermarkCanvas.density(getContext()), size, densityPct, gapDp);
        }
    }
}
