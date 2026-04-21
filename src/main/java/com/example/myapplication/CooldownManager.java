package com.example.myapplication;

public class CooldownManager {

    private final long cooldownMillis;
    private long lastTriggerTime = -1L;

    public CooldownManager(long cooldownMillis) {
        this.cooldownMillis = cooldownMillis;
    }

    public boolean canTrigger() {
        if (lastTriggerTime < 0) {
            return true;
        }
        long now = System.currentTimeMillis();
        return (now - lastTriggerTime) >= cooldownMillis;
    }

    public void markTriggered() {
        lastTriggerTime = System.currentTimeMillis();
    }

    public long getRemainingMillis() {
        if (lastTriggerTime < 0) {
            return 0L;
        }

        long now = System.currentTimeMillis();
        long remaining = cooldownMillis - (now - lastTriggerTime);
        return Math.max(remaining, 0L);
    }

    public void reset() {
        lastTriggerTime = -1L;
    }
}