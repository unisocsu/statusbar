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
     * כפיית רענון של האפליקציה על ידי הורדתה מהמסך והעלאתה חזרה
     * זה יגרום לperfrence של העכבר להיקרא מחדש מה-Global Settings 🎯
     */
    private static void forceRefreshApp(String packageName) {
        try {
            // שלב 1: הורדת האפליקציה מהחזית (מינימיזציה) 📉
            ShellExecutor.getInstance().execute("am start -S " + packageName + " 2>/dev/null || true");
            
            // או חלופה טובה יותר - kill + restart 💥
            // זה יגרום לActivity Manager להפעיל את האפליקציה מחדש
            // ShellExecutor.getInstance().execute("am force-stop " + packageName);
            // Thread.sleep(500); // חכה 500ms
            // ShellExecutor.getInstance().execute("monkey -p " + packageName + " -c android.intent.category.LAUNCHER 1");

            // חלופה 3 (הטובה ביותר): שלח SIGUSR1 אל התהליך 🔄
            // זה גרם לアプlikacija להידחס מבלי להרוג אותה
            ShellExecutor.getInstance().execute("pkill -USR1 " + packageName);

            Log.e(TAG, "App refresh triggered for: " + packageName);

        } catch (Exception e) {
            Log.e(TAG, "Error refreshing app: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
