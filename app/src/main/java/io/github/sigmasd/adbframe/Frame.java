package io.github.sigmasd.adbframe;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;

/**
 * A colored frame around the whole screen while it runs, so the person sees their phone is being driven
 * over adb (by an assistant, say). Taps go through it, and the screen stays on. Started and stopped from adb (see the manifest); each start keeps it
 * another [IDLE] ms, so it goes by itself when the commands stop coming, even if nobody stops it.
 */
public class Frame extends Service {
    private static final long IDLE = 3 * 60 * 1000;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable end = this::stopSelf;
    private View frame;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // What the notification says: --es text "Claude is using your phone", say.
        String text = intent != null && intent.getStringExtra("text") != null ? intent.getStringExtra("text") : "Your phone is being used over adb";
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("frame", "Phone in use", NotificationManager.IMPORTANCE_LOW));
        Notification n = new Notification.Builder(this, "frame")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(text)
                .setContentText("The frame goes away when it's done.")
                .setOngoing(true)
                .build();
        startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        if (frame == null) show();
        handler.removeCallbacks(end);
        handler.postDelayed(end, IDLE);
        return START_NOT_STICKY;
    }

    private void show() {
        final float dp = getResources().getDisplayMetrics().density;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(6 * dp);
        paint.setColor(Color.rgb(0xD9, 0x77, 0x57));
        frame = new View(this) {
            @Override
            protected void onDraw(Canvas c) {
                float h = paint.getStrokeWidth() / 2;
                // Rounded like the screen's corners.
                c.drawRoundRect(h, h, getWidth() - h, getHeight() - h, 36 * dp, 36 * dp, paint);
            }
        };
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                        // The screen stays on while it shows.
                        | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                PixelFormat.TRANSLUCENT);
        // Android lets taps through another app's window only if it's at most 80% opaque.
        p.alpha = 0.8f;
        p.setFitInsetsTypes(0);
        p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        p.setTitle("adb frame");
        getSystemService(WindowManager.class).addView(frame, p);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(end);
        if (frame != null) getSystemService(WindowManager.class).removeView(frame);
        frame = null;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
