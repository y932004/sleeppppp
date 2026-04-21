package com.example.myapplication;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public class SensorManagerHelper implements SensorEventListener {

    private SensorManager sensorManager;

    public SensorManagerHelper(Context context){

        sensorManager =
                (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);

        Sensor accelerometer =
                sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        sensorManager.registerListener(
                this,
                accelerometer,
                SensorManager.SENSOR_DELAY_NORMAL
        );
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        float acceleration =
                (float)Math.sqrt(x*x + y*y + z*z);

    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }
}