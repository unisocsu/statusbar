package com.neo.keymonitor;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class FiveKeyHandler {
    private static final String TAG = "FiveKeyHandler";
    private static long startTime = 0;

    public static void handle(Context context, int value) {
        SharedPreferences prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE);

        if (value == 1) {
            // 🖱️ מקש 5 נלחץ - התחל הספירה 📍
            startTime = System.currentTimeMillis();
            Log.e(TAG, "Key 5 pressed - timing started");

        } else if (value == 0 && startTime != 0) {
            // 🖱️ מקש 5 שוחרר - בדוק משך הלחיצה ⏱️

            long pressDuration = System.currentTimeMillis() - startTime;
            Log.e(TAG, "Key 5 released after: " + pressDuration + "ms");

            if (pressDuration >= 1000) {
                // ✅ לחיצה ממושכת זוהתה (1+ שנייה) 🎯
                if (prefs.getBoolean("enable_mouse", true)) {
                    // 📲 קבל את שם החבילה של האפליקציה הפעילה כעת
                    String currentPackage = ForegroundPackageDetector.getForegroundPackage(context);
                    
                    if (currentPackage != null && !currentPackage.isEmpty()) {
                        Log.e(TAG, "Toggling mouse for package: " + currentPackage);
                        
                        // 🔄 Toggle + Force Refresh
                        MouseSettingsManager.toggleMouseSupport(context, currentPackage);
                    } else {
                        Log.e(TAG, "Could not detect foreground package");
                    }
                } else {
                    Log.e(TAG, "Mouse support is disabled in preferences");
                }
            } else {
                // ❌ לחיצה קצרה - התעלם
                Log.e(TAG, "Short press ignored (< 1000ms)");
            }

            startTime = 0;
        }
    }
}
