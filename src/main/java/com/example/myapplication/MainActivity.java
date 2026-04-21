package com.example.myapplication;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Switch switchSystem;
    private Switch switchScreenOn;
    private Switch switchAngleValid;
    private Switch switchWalking;
    private TextView txtStatus;

    private PhoneUsageDetector phoneUsageDetector;
    private WalkingStateDetector walkingStateDetector;
    private CooldownManager cooldownManager;
    private RiskTriggerEngine riskTriggerEngine;

    private boolean systemEnabled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        switchSystem = findViewById(R.id.switchSystem);
        switchScreenOn = findViewById(R.id.switchScreenOn);
        switchAngleValid = findViewById(R.id.switchAngleValid);
        switchWalking = findViewById(R.id.switchWalking);
        txtStatus = findViewById(R.id.txtStatus);

        phoneUsageDetector = new PhoneUsageDetector();
        walkingStateDetector = new WalkingStateDetector();
        cooldownManager = new CooldownManager(30000); // 30 秒
        riskTriggerEngine = new RiskTriggerEngine(
                phoneUsageDetector,
                walkingStateDetector,
                cooldownManager
        );

        riskTriggerEngine.setListener(new RiskTriggerEngine.Listener() {
            @Override
            public void onShowBubbleRequired() {
                txtStatus.setText("高風險狀態成立：顯示 Bubble / Overlay");
                startOverlayService();
            }

            @Override
            public void onDismissOverlayRequired() {
                txtStatus.setText("高風險狀態解除：收回 Bubble / Overlay");
                stopOverlayService();
            }

            @Override
            public void onRiskStateChanged(boolean isHighRisk) {
                if (isHighRisk) {
                    txtStatus.setText("目前狀態：高風險");
                } else {
                    txtStatus.setText("目前狀態：非高風險");
                }
            }
        });

        switchSystem.setOnCheckedChangeListener((buttonView, isChecked) -> {
            systemEnabled = isChecked;

            if (isChecked) {
                riskTriggerEngine.start();
                txtStatus.setText("系統已啟動，請切換條件測試");
                pushMockStateToDetectors();
            } else {
                riskTriggerEngine.stop();
                stopOverlayService();
                txtStatus.setText("系統已停止");
            }
        });

        switchScreenOn.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (systemEnabled) {
                pushMockStateToDetectors();
            }
        });

        switchAngleValid.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (systemEnabled) {
                pushMockStateToDetectors();
            }
        });

        switchWalking.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (systemEnabled) {
                pushMockStateToDetectors();
            }
        });
    }

    private void pushMockStateToDetectors() {
        boolean isScreenOn = switchScreenOn.isChecked();
        boolean isAngleValid = switchAngleValid.isChecked();
        boolean isWalking = switchWalking.isChecked();

        phoneUsageDetector.updateScreenInteractive(isScreenOn);

        if (isAngleValid) {
            phoneUsageDetector.updateDeviceAngle(45f); // 模擬符合角度
        } else {
            phoneUsageDetector.updateDeviceAngle(10f); // 模擬不符合角度
        }

        walkingStateDetector.updateWalkingState(isWalking);

        updateDebugStatus();
    }

    private void updateDebugStatus() {
        String status = "系統啟用中\n"
                + "螢幕亮: " + switchScreenOn.isChecked() + "\n"
                + "角度符合: " + switchAngleValid.isChecked() + "\n"
                + "Walking: " + switchWalking.isChecked() + "\n"
                + "UsingPhone(需滿2秒): " + phoneUsageDetector.isUsingPhone();

        txtStatus.setText(status);
    }

    private void startOverlayService() {
        Intent intent = new Intent(this, OverlayService.class);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    private void stopOverlayService() {
        stopService(new Intent(this, OverlayService.class));
    }
}