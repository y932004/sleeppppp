package com.example.myapplication;

import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LifecycleService;

public class OverlayCameraService extends LifecycleService {

    private static final String TAG = "OverlayCameraService";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "OverlayCameraService created");
    }

    @Nullable
    @Override
    public IBinder onBind(@NonNull Intent intent) {
        return super.onBind(intent);
    }

    public void showBubble() {
        Log.d(TAG, "showBubble()");
        // TODO: 之後把 OverlayService 裡的 bubble 顯示邏輯搬進來
    }

    public void expandCameraOverlay() {
        Log.d(TAG, "expandCameraOverlay()");
        // TODO: 之後把 overlay_layout + CameraX 顯示邏輯搬進來
    }

    public void collapseOverlay() {
        Log.d(TAG, "collapseOverlay()");
        // TODO: 收回 overlay，保留 bubble
    }

    public void removeAllOverlay() {
        Log.d(TAG, "removeAllOverlay()");
        // TODO: 完全移除 bubble 與 overlay
        stopSelf();
    }
}