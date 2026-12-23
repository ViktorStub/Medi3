# Medikamenten-Erinnerung (Android)

Android-App mit täglichen Erinnerungen um 08:00 und 18:00 Uhr. Jede Erinnerung bleibt bestehen, bis auf **„Eingenommen“** gedrückt wird. Ohne Bestätigung wird nach einer Stunde erneut erinnert.

## APK bauen
1. ZIP entpacken.
2. Den Ordner als neues Repository zu GitHub hochladen.
3. In GitHub den Tab **Actions** öffnen und den Workflow **Android APK bauen** starten (oder einen Commit auf `main` pushen).
4. Nach erfolgreichem Lauf unter dem Workflow-Lauf das Artefakt `MedikamentenErinnerung-APK` herunterladen und darin `app-debug.apk` entpacken.
5. APK auf dem Android-Handy öffnen und die Installation aus unbekannten Quellen für den verwendeten Browser/Dateimanager erlauben.

## Erste Einrichtung
1. App öffnen.
2. **Berechtigungen einrichten** drücken.
3. Benachrichtigungen erlauben und auf Android 12 oder neuer den Zugriff für genaue Alarme freigeben.
4. Falls nötig danach **Erinnerungen aktivieren** drücken.

## Hinweise
- Die App plant die täglichen Termine und die stündliche Wiederholung lokal auf dem Gerät; es ist kein Konto und keine Internetverbindung nötig.
- Android-Hersteller können Alarme durch aggressive Akku-Optimierung verzögern. Für zuverlässige Erinnerungen die App von Akku-Optimierungen ausnehmen.
- Die App bestätigt keine Einnahme automatisch. Nur der Button **„Eingenommen“** beendet die Wiederholungen für den jeweiligen Termin.
- Dies ist eine einfache Erinnerungs-App, keine Prüfung oder Empfehlung zu Dosierung oder Einnahmeplan.
