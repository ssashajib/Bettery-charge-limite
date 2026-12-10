package com.example.chargealert;

import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.IBinder;

public class ChargeService extends Service {
    static final String CH_SVC = "svc", CH_ALERT = "alert", ACT_MUTE = "mute";
    int limit = 80;
    MediaPlayer mp;
    boolean alarming = false, muted = false, registered = false;

    final BroadcastReceiver rcv = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            boolean plugged = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
            int pct = level * 100 / scale;
            if (plugged && pct >= limit) {
                if (!muted) startAlarm(pct);
            } else {
                muted = false;
                stopAlarm();
            }
        }
    };

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CH_SVC, "Running", NotificationManager.IMPORTANCE_LOW));
        NotificationChannel ch = new NotificationChannel(CH_ALERT, "Charge alert", NotificationManager.IMPORTANCE_HIGH);
        ch.setSound(null, null);
        nm.createNotificationChannel(ch);

        if (intent != null && ACT_MUTE.equals(intent.getAction())) {
            muted = true;
            stopAlarm();
            return START_STICKY;
        }

        limit = getSharedPreferences("p", MODE_PRIVATE).getInt("limit", 80);
        Notification n = new Notification.Builder(this, CH_SVC)
                .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
                .setContentTitle("Charge alert chalu")
                .setContentText("Limit: " + limit + "%")
                .build();
        startForeground(1, n);

        if (!registered) {
            registerReceiver(rcv, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            registered = true;
        }
        return START_STICKY;
    }

    void startAlarm(int pct) {
        if (alarming) return;
        alarming = true;
        try {
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            mp = new MediaPlayer();
            mp.setDataSource(this, uri);
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM).build());
            mp.setLooping(true);
            mp.prepare();
            mp.start();
        } catch (Exception e) { /* ignore */ }

        PendingIntent pi = PendingIntent.getService(this, 0,
                new Intent(this, ChargeService.class).setAction(ACT_MUTE),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(this, CH_ALERT)
                .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
                .setContentTitle("Charger khulun!")
                .setContentText("Battery " + pct + "% hoyeche (limit " + limit + "%)")
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "Alarm bondho", pi).build())
                .build();
        getSystemService(NotificationManager.class).notify(2, n);
    }

    void stopAlarm() {
        alarming = false;
        if (mp != null) {
            try { mp.stop(); } catch (Exception e) { }
            mp.release();
            mp = null;
        }
        getSystemService(NotificationManager.class).cancel(2);
    }

    @Override
    public void onDestroy() {
        if (registered) { unregisterReceiver(rcv); registered = false; }
        stopAlarm();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent i) { return null; }
}
