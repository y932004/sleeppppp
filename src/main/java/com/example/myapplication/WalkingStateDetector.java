package com.example.myapplication;

public class WalkingStateDetector {

    public interface Listener {
        void onWalkingStateChanged(boolean isWalking);
    }

    private Listener listener;
    private boolean walking = false;

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void start() {
        // TODO: 之後接 Activity Recognition API
    }

    public void stop() {
        updateWalkingState(false);
    }

    public void updateWalkingState(boolean isWalking) {
        if (this.walking != isWalking) {
            this.walking = isWalking;
            notifyStateChanged();
        }
    }

    public boolean isWalking() {
        return walking;
    }

    private void notifyStateChanged() {
        if (listener != null) {
            listener.onWalkingStateChanged(walking);
        }
    }
}