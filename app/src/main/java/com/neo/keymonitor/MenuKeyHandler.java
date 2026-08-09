package com.neo.keymonitor;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class MenuKeyHandler {
    private static final String TAG = "MenuKeyHandler";
    private static long startTime = 0;

    public static void handle(Context context, int value) {
        SharedPreferences prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE);

        if (value == 1) {
            // מקש Menu נלחץ - התחל הספירה 📍
            startTime = System.currentTimeMillis();
            Log.e(TAG, "Menu key pressed - timing started");

        } else if (value == 0 && startTime != 0) {
            // מקש Menu שוחרר - בדוק משך הלחיצה ⏱️
            long pressDuration = System.currentTimeMillis() - startTime;
            Log.e(TAG, "Menu key released after: " + pressDuration + "ms");

            if (pressDuration >= 1000) {
                // ✅ לחיצה ממושכת זוהתה (1+ שנייה) 🎯
                if (prefs.getBoolean("enable_wilon", true)) {
                    // 📲 קבל את שם החבילה של האפליקציה הפעילה כעת
                    String currentPackage = ForegroundPackageDetector.getForegroundPackage(context);
                    
                    if (currentPackage != null && !currentPackage.isEmpty()) {
                        Log.e(TAG, "Statusbar toggle requested for: " + currentPackage);
                        
                        // 🔄 בדוק את המדיניות של האפליקציה
                        handleStatusbarToggle(context, currentPackage);
                    } else {
                        Log.e(TAG, "Could not detect foreground package");
                    }
                } else {
                    Log.e(TAG, "Statusbar wilon is disabled in preferences");
                }
            } else {
                Log.e(TAG, "Short press ignored (< 1000ms)");
            }

            startTime = 0;
        }
    }

    /**
     * בדוק את מדיניות ההסתרה לפי אפליקציה
     * 
     * מדיניות:
     * 0 = Allow (תפריט נפתח)
     * 1 = Block (תפריט לא נפתח)
     * 2 = Ask (בעתיד - אפשר להוסיף Dialog)
     */
    private static void handleStatusbarToggle(Context context, String packageName) {
        try {
            SharedPreferences prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE);
            
            // קרא את ההגדרה של היישום הנוכחי
            // default = 0 (Allow) - אם לא הוגדר בעבר
            int policy = prefs.getInt("statusbar_" + packageName, 0);
            
            Log.e(TAG, "Package: " + packageName);
            Log.e(TAG, "Policy value: " + policy);
            Log.e(TAG, "Key searched: statusbar_" + packageName);
            
            if (policy == 1) {
                // ❌ Block - אל תפתח את התפריט
                // התפריט לא יפתח ביישום הזה
                Log.e(TAG, "❌ BLOCKED: Statusbar toggle is not allowed for: " + packageName);
                // 🛑 פשוט... לא לעשות כלום!
                return;
            }
            
            // ✅ Allow (0) או Ask (2) - פתח את התפריט
            Log.e(TAG, "✅ ALLOWED: Opening statusbar menu for: " + packageName);
            ShellExecutor.getInstance().execute("service call statusbar 1");
            
        } catch (Exception e) {
            Log.e(TAG, "Error in handleStatusbarToggle: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
