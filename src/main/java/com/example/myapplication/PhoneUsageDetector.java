package com.example.myapplication;

import android.os.Handler;
import android.os.Looper;

public class PhoneUsageDetector {

    public interface Listener {
        void onPhoneUsageChanged(boolean isUsingPhone, float angleDeg, boolean isScreenInteractive);
    }

    private static final float MIN_VALID_ANGLE = 25f;
    private static final float MAX_VALID_ANGLE = 75f;
    private static final long REQUIRED_DURATION_MS = 2000L;

    private Listener listener;

    private boolean screenInteractive = false;
    private boolean usingPhone = false;
    private float latestAngleDeg = 0f;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean waitingConfirmation = false;

    private final Runnable confirmRunnable = new Runnable() {
        @Override
        public void run() {
            if (screenInteractive && isAngleValid()) {
                waitingConfirmation = false;
                if (!usingPhone) {
                    usingPhone = true;
                    notifyStateChanged();
                }
            }
        }
    };

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void start() {
        reset();
    }

    public void stop() {
        reset();
    }

    public void updateScreenInteractive(boolean isInteractive) {
        this.screenInteractive = isInteractive;
        evaluate();
    }

    public void updateDeviceAngle(float angleDeg) {
        this.latestAngleDeg = angleDeg;
        evaluate();
    }

    public boolean isUsingPhone() {
        return usingPhone;
    }

    public boolean isScreenInteractive() {
        return screenInteractive;
    }

    public float getLatestAngleDeg() {
        return latestAngleDeg;
    }

    public boolean isAngleValid() {
        return latestAngleDeg >= MIN_VALID_ANGLE && latestAngleDeg <= MAX_VALID_ANGLE;
    }

    private void evaluate() {
        boolean validNow = screenInteractive && isAngleValid();

        if (validNow) {
            if (!usingPhone && !waitingConfirmation) {
                waitingConfirmation = true;
                handler.removeCallbacks(confirmRunnable);
                handler.postDelayed(confirmRunnable, REQUIRED_DURATION_MS);
            }
            notifyStateChanged();
        } else {
            waitingConfirmation = false;
            handler.removeCallbacks(confirmRunnable);

            if (usingPhone) {
                usingPhone = false;
            }

            notifyStateChanged();
        }
    }

    private void reset() {
        screenInteractive = false;
        usingPhone = false;
        latestAngleDeg = 0f;
        waitingConfirmation = false;
        handler.removeCallbacks(confirmRunnable);
        notifyStateChanged();
    }

    private void notifyStateChanged() {
        if (listener != null) {
            listener.onPhoneUsageChanged(usingPhone, latestAngleDeg, screenInteractive);
        }
    }
}