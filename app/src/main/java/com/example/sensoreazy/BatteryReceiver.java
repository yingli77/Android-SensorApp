package com.example.sensoreazy;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class BatteryReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "battery_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BATTERY_LOW.equals(intent.getAction())) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "电量警告", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("电量低警告");
            context.getSystemService(NotificationManager.class).createNotificationChannel(ch);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_dialog_alert)
                    .setContentTitle(context.getString(R.string.low_battery))
                    .setContentText(context.getString(R.string.low_battery_msg))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true);

            NotificationManagerCompat.from(context).notify(1, builder.build());
        }
    }
}
