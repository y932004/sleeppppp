package com.example.myapplication;

public class RiskTriggerEngine implements
        PhoneUsageDetector.Listener,
        WalkingStateDetector.Listener {

    public interface Listener {
        void onShowBubbleRequired();
        void onDismissOverlayRequired();
        void onRiskStateChanged(boolean isHighRisk);
    }

    private final PhoneUsageDetector phoneUsageDetector;
    private final WalkingStateDetector walkingStateDetector;
    private final CooldownManager cooldownManager;

    private Listener listener;
    private boolean currentHighRisk = false;

    public RiskTriggerEngine(PhoneUsageDetector phoneUsageDetector,
                             WalkingStateDetector walkingStateDetector,
                             CooldownManager cooldownManager) {
        this.phoneUsageDetector = phoneUsageDetector;
        this.walkingStateDetector = walkingStateDetector;
        this.cooldownManager = cooldownManager;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void start() {
        phoneUsageDetector.setListener(this);
        walkingStateDetector.setListener(this);

        phoneUsageDetector.start();
        walkingStateDetector.start();

        evaluate();
    }

    public void stop() {
        phoneUsageDetector.stop();
        walkingStateDetector.stop();

        if (currentHighRisk) {
            currentHighRisk = false;
            notifyDismissRequired();
            notifyRiskStateChanged(false);
        }
    }

    public boolean isHighRiskNow() {
        return currentHighRisk;
    }

    @Override
    public void onPhoneUsageChanged(boolean isUsingPhone, float angleDeg, boolean isScreenInteractive) {
        evaluate();
    }

    @Override
    public void onWalkingStateChanged(boolean isWalking) {
        evaluate();
    }

    private void evaluate() {
        boolean candidateHighRisk =
                phoneUsageDetector.isUsingPhone() &&
                        walkingStateDetector.isWalking();

        if (candidateHighRisk) {
            if (!currentHighRisk && cooldownManager.canTrigger()) {
                currentHighRisk = true;
                cooldownManager.markTriggered();
                notifyRiskStateChanged(true);
                notifyShowBubbleRequired();
            }
        } else {
            if (currentHighRisk) {
                currentHighRisk = false;
                notifyRiskStateChanged(false);
                notifyDismissRequired();
            }
        }
    }

    private void notifyShowBubbleRequired() {
        if (listener != null) {
            listener.onShowBubbleRequired();
        }
    }

    private void notifyDismissRequired() {
        if (listener != null) {
            listener.onDismissOverlayRequired();
        }
    }

    private void notifyRiskStateChanged(boolean isHighRisk) {
        if (listener != null) {
            listener.onRiskStateChanged(isHighRisk);
        }
    }
}