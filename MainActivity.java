package de.erinnerung.medikamente;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView status;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ReminderReceiver.createChannel(this);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(36, 48, 36, 36);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("Medikamenten-Erinnerung");
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView info = new TextView(this);
        info.setText("\nTägliche Erinnerungen um 08:00 und 18:00 Uhr.\n\nBestätige jede Einnahme mit „Eingenommen“. Ohne Bestätigung erinnert dich die App nach jeweils einer Stunde erneut.");
        info.setTextSize(18);
        layout.addView(info);

        Button permission = new Button(this);
        permission.setText("Berechtigungen einrichten");
        permission.setOnClickListener(v -> requestPermissionsAndSchedule());
        layout.addView(permission);

        Button schedule = new Button(this);
        schedule.setText("Erinnerungen aktivieren");
        schedule.setOnClickListener(v -> {
            ReminderReceiver.scheduleDaily(this, 1, 8, 0);
            ReminderReceiver.scheduleDaily(this, 2, 18, 0);
            Toast.makeText(this, "Erinnerungen um 08:00 und 18:00 Uhr aktiviert.", Toast.LENGTH_LONG).show();
            updateStatus();
        });
        layout.addView(schedule);

        status = new TextView(this);
        status.setTextSize(16);
        status.setPadding(0, 28, 0, 0);
        layout.addView(status);
        setContentView(layout);
        updateStatus();
    }

    private void requestPermissionsAndSchedule() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 20);
        }
        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (!am.canScheduleExactAlarms()) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:" + getPackageName()));
                startActivity(intent);
                return;
            }
        }
        ReminderReceiver.scheduleDaily(this, 1, 8, 0);
        ReminderReceiver.scheduleDaily(this, 2, 18, 0);
        Toast.makeText(this, "Erinnerungen eingerichtet.", Toast.LENGTH_LONG).show();
        updateStatus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (status != null) updateStatus();
    }

    private void updateStatus() {
        if (status == null) return;
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        boolean exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
        boolean notifications = Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        status.setText("\nStatus\nGenaue Alarme: " + (exact ? "erlaubt" : "noch nicht erlaubt") +
            "\nBenachrichtigungen: " + (notifications ? "erlaubt" : "noch nicht erlaubt") +
            "\n\nBitte die App nicht über eine Akku- oder Energiesparfunktion einschränken.");
    }
}
