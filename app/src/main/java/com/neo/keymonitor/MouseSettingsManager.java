package com.neo.keymonitor;

import android.content.Context;
import android.provider.Settings;
import android.util.Log;

public class MouseSettingsManager {
    private static final String TAG = "MouseSettingsManager";

    public static void toggleMouseSupport(Context context, String packageName) {
        try {
            String mouseList = Settings.Global.getString(context.getContentResolver(), "mouse_support_list");
            if (mouseList == null) {
                mouseList = "";
            }

            boolean wasEnabled = mouseList.contains(packageName);
            String updatedList;

            if (wasEnabled) {
                // כיבוי - הסרת החבילה מהרשימה ❌
                updatedList = mouseList.replace(packageName + ",", "");
                Log.e(TAG, "Turning OFF mouse for: " + packageName);
            } else {
                // הפעלה - הוספת החבילה לרשימה ✅
                updatedList = mouseList + packageName + ",";
                Log.e(TAG, "Turning ON mouse for: " + packageName);
            }

            // עדכון ההגדרות Global 📝
            ShellExecutor.getInstance().execute("settings put global mouse_support_list \"" + updatedList + "\"");

            // 💡 זיהוי חדש: כפיית רענון של האפליקציה ⚡
            Log.e(TAG, "Force refreshing app: " + packageName);
            forceRefreshApp(packageName);

        } catch (Exception e) {
            Log.e(TAG, "Error toggling mouse support: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * יציאה ללאנצר והחזרה - זריק למסך הבית והחזרה מיידית
     * זה מספיק כדי שהנative mouse function תקרא את ההגדרות מחדש! 🎯
     */
    private static void forceRefreshApp(String packageName) {
        try {
            Log.e(TAG, "Sending app to launcher and back: " + packageName);

            // שלב 1: Home button - יציאה ללאנצר 📉
            ShellExecutor.getInstance().execute("input keyevent 3"); // KEYCODE_HOME
            
            // שלב 2: המתן מינימלי - רק מספיק ללאנצר לעלות 🕐
            Thread.sleep(200);
            
            // שלב 3: חזור לאפליקציה עם Back button 📈
            ShellExecutor.getInstance().execute("input keyevent 4"); // KEYCODE_BACK
            
            Log.e(TAG, "App refresh completed (launcher switch) for: " + packageName);

        } catch (InterruptedException e) {
            Log.e(TAG, "Thread interrupted: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            Log.e(TAG, "Error during app refresh: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
