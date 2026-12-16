package com.gamebooster.receiver;

import android.app.Service;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;

public class ScreenCaptureService extends Service {

    private static final String CHANNEL_ID = "ScreenSharingChannel";
    private MediaProjection mediaProjection;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        int resultCode = intent.getIntExtra("resultCode", 0);

        Intent permissionData =
            intent.getParcelableExtra("permissionData");

        if (permissionData == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        Notification notification = new Notification.Builder(
            this, CHANNEL_ID
        )
        .setContentTitle("Screen Sharing Active")
        .setContentText("Screen sharing is running.")
        .setSmallIcon(android.R.drawable.ic_menu_view)
        .setOngoing(true)
        .build();

        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(
                1001,
                notification,
                android.content.pm.ServiceInfo
                    .FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            );
        } else {
            startForeground(1001, notification);
        }

        MediaProjectionManager manager =
            (MediaProjectionManager)
            getSystemService(MEDIA_PROJECTION_SERVICE);

        mediaProjection =
            manager.getMediaProjection(resultCode, permissionData);

        if (mediaProjection == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        mediaProjection.registerCallback(
            new MediaProjection.Callback() {
                @Override
                public void onStop() {
                    stopSelf();
                }
            },
            null
        );

        return START_NOT_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel =
                new NotificationChannel(
                    CHANNEL_ID,
                    "Screen Sharing",
                    NotificationManager.IMPORTANCE_LOW
                );

            NotificationManager manager =
                getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        if (mediaProjection != null) {
            mediaProjection.stop();
            mediaProjection = null;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
