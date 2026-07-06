package com.example.sensoreazy;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor lightSensor, temperatureSensor;
    private TextView tvLight, tvTemperature, tvStatus;
    private Button btnStart, btnStop, btnHistory, btnSettings;
    private boolean isCollecting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLight = findViewById(R.id.tv_light);
        tvTemperature = findViewById(R.id.tv_temperature);
        tvStatus = findViewById(R.id.tv_status);
        btnStart = findViewById(R.id.btn_start);
        btnStop = findViewById(R.id.btn_stop);
        btnHistory = findViewById(R.id.btn_history);
        btnSettings = findViewById(R.id.btn_settings);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        temperatureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE);

        if (lightSensor == null) tvLight.setText("光线: 无传感器");
        if (temperatureSensor == null) tvTemperature.setText("温度: 无传感器");

        btnStart.setOnClickListener(v -> {
            startService(new Intent(this, SensorCollectService.class));
            isCollecting = true;
            updateUI();
        });

        btnStop.setOnClickListener(v -> {
            stopService(new Intent(this, SensorCollectService.class));
            isCollecting = false;
            updateUI();
        });

        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, DataListActivity.class)));
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));

        if (savedInstanceState != null) {
            isCollecting = savedInstanceState.getBoolean("isCollecting", false);
        }
        updateUI();
    }

    private void updateUI() {
        if (isCollecting) {
            tvStatus.setText(R.string.status_collecting);
            tvStatus.setTextColor(getColor(R.color.green));
            btnStart.setEnabled(false);
            btnStop.setEnabled(true);
        } else {
            tvStatus.setText(R.string.status_idle);
            tvStatus.setTextColor(getColor(R.color.gray));
            btnStart.setEnabled(true);
            btnStop.setEnabled(false);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float value = event.values[0];
        if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            tvLight.setText(String.format("光线: %.1f lux", value));
        } else if (event.sensor.getType() == Sensor.TYPE_AMBIENT_TEMPERATURE) {
            tvTemperature.setText(String.format("温度: %.1f °C", value));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onResume() {
        super.onResume();
        if (lightSensor != null)
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        if (temperatureSensor != null)
            sensorManager.registerListener(this, temperatureSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("isCollecting", isCollecting);
    }
}
