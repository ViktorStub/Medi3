package de.erinnerung.medikamente;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

public class ReminderReceiver extends BroadcastReceiver {
    static final String CHANNEL = "medikamenten_erinnerungen";
    static final String ACTION_CONFIRM = "de.erinnerung.medikamente.CONFIRM";
    static final String EXTRA_SLOT = "slot";
    private static final String PREFS = "reminder_state";

    @Override public void onReceive(Context context, Intent intent) {
        int slot = intent.getIntExtra(EXTRA_SLOT, 1);
        if (ACTION_CONFIRM.equals(intent.getAction())) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("active_" + slot, false).apply();
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            am.cancel(alarmPendingIntent(context, slot));
            ((NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(notificationId(slot));
            return;
        }

        // Daily alarm: start a new confirmation cycle and set tomorrow's daily alarm.
        boolean isDaily = intent.getBooleanExtra("daily", false);
        if (isDaily) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("active_" + slot, true).apply();
            scheduleDaily(context, slot, slot == 1 ? 8 : 18, 0);
        }

        boolean active = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("active_" + slot, false);
        if (active) {
            showNotification(context, slot);
            scheduleRepeat(context, slot);
        }
    }

    static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL,
                "Medikamenten-Erinnerungen", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Erinnerungen um 08:00 und 18:00 Uhr sowie stündliche Wiederholungen.");
            channel.enableVibration(true);
            ((NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE))
                .createNotificationChannel(channel);
        }
    }

    static void scheduleDaily(Context context, int slot, int hour, int minute) {
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, hour);
        next.set(Calendar.MINUTE, minute);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (!next.after(Calendar.getInstance())) next.add(Calendar.DAY_OF_YEAR, 1);

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(EXTRA_SLOT, slot);
        intent.putExtra("daily", true);
        PendingIntent pi = PendingIntent.getBroadcast(context, dailyRequest(slot), intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        setAlarm(context, next.getTimeInMillis(), pi);
    }

    private static void scheduleRepeat(Context context, int slot) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(EXTRA_SLOT, slot);
        intent.putExtra("daily", false);
        PendingIntent pi = alarmPendingIntent(context, slot);
        setAlarm(context, System.currentTimeMillis() + 60L * 60L * 1000L, pi);
    }

    private static void setAlarm(Context context, long time, PendingIntent pi) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (Build.VERSION.SDK_INT >= 23) {
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi);
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi);
            }
        } else {
            am.setExact(AlarmManager.RTC_WAKEUP, time, pi);
        }
    }

    private static PendingIntent alarmPendingIntent(Context context, int slot) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(EXTRA_SLOT, slot);
        intent.putExtra("daily", false);
        return PendingIntent.getBroadcast(context, repeatRequest(slot), intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void showNotification(Context context, int slot) {
        createChannel(context);
        String time = slot == 1 ? "08:00 Uhr" : "18:00 Uhr";
        Intent confirm = new Intent(context, ReminderReceiver.class);
        confirm.setAction(ACTION_CONFIRM);
        confirm.putExtra(EXTRA_SLOT, slot);
        PendingIntent confirmPi = PendingIntent.getBroadcast(context, 300 + slot, confirm,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent open = new Intent(context, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(context, 400 + slot, open,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(context, CHANNEL) : new Notification.Builder(context);
        Notification notification = builder
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Medikamente einnehmen")
            .setContentText("Deine Erinnerung für " + time + ". Bitte Einnahme bestätigen.")
            .setContentIntent(openPi)
            .setAutoCancel(false)
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_REMINDER)
            .addAction(android.R.drawable.checkbox_on_background, "Eingenommen", confirmPi)
            .build();

        ((NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE))
            .notify(notificationId(slot), notification);
    }

    static void restore(Context context) {
        scheduleDaily(context, 1, 8, 0);
        scheduleDaily(context, 2, 18, 0);
        for (int slot = 1; slot <= 2; slot++) {
            boolean active = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean("active_" + slot, false);
            if (active) scheduleRepeat(context, slot);
        }
    }

    private static int notificationId(int slot) { return 1000 + slot; }
    private static int repeatRequest(int slot) { return 200 + slot; }
    private static int dailyRequest(int slot) { return 100 + slot; }
}
