package com.screen.watermark;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.MediaRecorder;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Toast;

import java.io.File;

/**
 * 录屏并让水印一起进画面。
 * 做法是边录屏边把全屏水印层显示出来，录到的画面就是带水印的。
 */
public class ScreenRecordService extends Service {

    static final String ACTION_START = "com.screen.watermark.action.RECORD_START";
    static final String ACTION_STOP = "com.screen.watermark.action.RECORD_STOP";
    static final String EXTRA_CODE = "code";
    static final String EXTRA_DATA = "data";

    private static final String TAG = "ScreenRecord";
    private static final String CHANNEL = "record";
    private static final int NOTIF_ID = 2302;

    private static volatile boolean recording;

    private MediaRecorder recorder;
    private MediaProjection projection;
    private VirtualDisplay display;
    private ParcelFileDescriptor pfd;
    private Uri target;
    private final Handler handler = new Handler(Looper.getMainLooper());

    static boolean isRecording() { return recording; }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "录屏", NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(ch);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            stopSelf();
            return START_NOT_STICKY;
        }
        String action = intent.getAction();
        if (ACTION_STOP.equals(action)) {
            stopRecording();
            stopSelf();
            return START_NOT_STICKY;
        }
        if (ACTION_START.equals(action)) {
            startForegroundCompat();
            int code = intent.getIntExtra(EXTRA_CODE, 0);
            Intent data = Build.VERSION.SDK_INT >= 33
                    ? intent.getParcelableExtra(EXTRA_DATA, Intent.class)
                    : intent.getParcelableExtra(EXTRA_DATA);
            begin(code, data);
        }
        return START_NOT_STICKY;
    }

    private void startForegroundCompat() {
        Intent stop = new Intent(this, ScreenRecordService.class).setAction(ACTION_STOP);
        PendingIntent pi = PendingIntent.getService(this, 11, stop,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL)
                : new Notification.Builder(this);
        b.setContentTitle("正在录屏 水印已进画面")
                .setSmallIcon(android.R.drawable.presence_video_online)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "停止录制", pi).build());
        Notification n = b.build();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        } else {
            startForeground(NOTIF_ID, n);
        }
    }

    private void begin(int code, Intent data) {
        if (code == 0 || data == null) {
            toast("没有拿到录屏授权");
            stopSelf();
            return;
        }
        try {
            DisplayMetrics dm = new DisplayMetrics();
            WindowManager wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
            wm.getDefaultDisplay().getRealMetrics(dm);
            int width = dm.widthPixels / 2 * 2;
            int height = dm.heightPixels / 2 * 2;
            int dpi = dm.densityDpi;

            target = createTarget();
            if (target == null) {
                toast("分配保存位置失败");
                stopSelf();
                return;
            }
            pfd = getContentResolver().openFileDescriptor(target, "w");
            if (pfd == null) {
                toast("打开文件失败");
                stopSelf();
                return;
            }

            recorder = new MediaRecorder();
            recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
            recorder.setVideoSize(width, height);
            recorder.setVideoFrameRate(30);
            recorder.setVideoEncodingBitRate(Math.max(4_000_000, width * height * 4));
            recorder.setOutputFile(pfd.getFileDescriptor());
            recorder.prepare();

            MediaProjectionManager mpm = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
            projection = mpm.getMediaProjection(code, data);
            if (projection == null) {
                toast("录屏授权失效");
                cleanup();
                stopSelf();
                return;
            }
            projection.registerCallback(new MediaProjection.Callback() {
                @Override public void onStop() { stopRecording(); }
            }, handler);

            display = projection.createVirtualDisplay("screen-watermark",
                    width, height, dpi,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    recorder.getSurface(), null, handler);

            recorder.start();
            recording = true;

            // 水印层一起显示 这样录下来的画面自带水印
            WatermarkService.setOn(this, true);
            startService(new Intent(this, WatermarkService.class)
                    .setAction(WatermarkService.ACTION_START));
            toast("开始录制 水印已铺在屏幕上");
        } catch (Exception e) {
            Log.w(TAG, "录制启动失败", e);
            toast("录制启动失败 " + e.getClass().getSimpleName());
            cleanup();
            stopSelf();
        }
    }

    private Uri createTarget() {
        String name = "record_" + System.currentTimeMillis() + ".mp4";
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Video.Media.DISPLAY_NAME, name);
                values.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
                values.put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/屏幕水印");
                return getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_MOVIES), "屏幕水印");
            if (!dir.exists() && !dir.mkdirs()) return null;
            File f = new File(dir, name);
            return Uri.fromFile(f);
        } catch (Exception e) {
            return null;
        }
    }

    private void stopRecording() {
        try { if (recorder != null) recorder.stop(); } catch (Exception ignored) {}
        cleanup();
        recording = false;
        if (target != null && target.getScheme() != null && "file".equals(target.getScheme())) {
            android.media.MediaScannerConnection.scanFile(this,
                    new String[]{target.getPath()}, new String[]{"video/mp4"}, null);
        }
        toast("录制结束 已存到相册");
        stopForeground(true);
    }

    private void cleanup() {
        try { if (recorder != null) recorder.reset(); } catch (Exception ignored) {}
        try { if (recorder != null) recorder.release(); } catch (Exception ignored) {}
        recorder = null;
        try { if (display != null) display.release(); } catch (Exception ignored) {}
        display = null;
        try { if (projection != null) projection.stop(); } catch (Exception ignored) {}
        projection = null;
        try { if (pfd != null) pfd.close(); } catch (Exception ignored) {}
        pfd = null;
    }

    private void toast(String s) {
        handler.post(() -> Toast.makeText(getApplicationContext(), s, Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onDestroy() {
        if (recording) stopRecording();
        super.onDestroy();
    }
}
