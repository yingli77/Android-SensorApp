package com.example.sensoreazy;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.preference.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SensorCollectService extends Service implements SensorEventListener {
    private static final String CHANNEL_ID = "sensor_channel";
    private static final long DEFAULT_INTERVAL = 30000;
    public static final String EXTRA_FREQ = "extra_freq";

    private SensorManager sensorManager;
    private Sensor lightSensor, tempSensor;
    private SensorDatabaseHelper dbHelper;
    private Handler handler;
    private Runnable collectRunnable;
    private float lightVal = 0, tempVal = 0;
    private long interval;

    @Override
    public void onCreate() {
        super.onCreate();
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        dbHelper = new SensorDatabaseHelper(this);
        handler = new Handler(Looper.getMainLooper());

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        interval = Long.parseLong(prefs.getString("sampling_frequency", String.valueOf(DEFAULT_INTERVAL)));

        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        tempSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE);

        createNotificationChannel();

        collectRunnable = new Runnable() {
            @Override
            public void run() {
                collect();
                handler.postDelayed(this, interval);
            }
        };
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.hasExtra(EXTRA_FREQ)) {
            interval = intent.getLongExtra(EXTRA_FREQ, DEFAULT_INTERVAL);
        }
        registerSensorListeners();
        handler.removeCallbacks(collectRunnable);
        handler.post(collectRunnable);
        return START_STICKY;
    }

    private void registerSensorListeners() {
        if (lightSensor != null) sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        if (tempSensor != null) sensorManager.registerListener(this, tempSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    private void collect() {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        if (lightSensor != null) dbHelper.insert(time, "light", lightVal);
        if (tempSensor != null) dbHelper.insert(time, "temperature", tempVal);
    }

    private void createNotificationChannel() {
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "传感器采集", NotificationManager.IMPORTANCE_LOW);
        ch.setDescription("后台传感器数据采集");
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_LIGHT) lightVal = event.values[0];
        else if (event.sensor.getType() == Sensor.TYPE_AMBIENT_TEMPERATURE) tempVal = event.values[0];
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(collectRunnable);
        sensorManager.unregisterListener(this);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
