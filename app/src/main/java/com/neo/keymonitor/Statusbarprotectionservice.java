package com.neo.keymonitor;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;

/**
 * שירות שמונע ניסיונות של יישומים להסתיר את StatusBar
 * בהתאם למדיניות שהוגדרה ב-AppListActivity
 * 
 * פעולה:
 * - בודק אם יישום מנסה להסתיר StatusBar
 * - אם מדיניות = Block → מנע את ההסתרה
 * - אם מדיניות = Ask → הצג Dialog
 * - אם מדיניות = Allow → תן לו להסתיר
 */
public class StatusBarProtectionService extends Service {
    private static final String TAG = "StatusBarProtection";
    private SharedPreferences prefs;

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE);
        Log.e(TAG, "StatusBar Protection Service started");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.e(TAG, "Service is running and monitoring...");
        
        // שימור מתמשך - יחזור אחרי kill
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /**
     * בדוק אם יישום מנסה להסתיר StatusBar
     * זה צריך להיקרא מ-System-level כדי לעבוד טוב
     * 
     * במערכת קסטומית, זה קורה כשיישום קורא:
     * getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
     */
    public static boolean canHideStatusBar(Context context, String packageName) {
        try {
            SharedPreferences prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE);
            
            // קרא את המדיניות של היישום
            // default = 0 (Allow)
            int policy = prefs.getInt("statusbar_" + packageName, 0);
            
            Log.e(TAG, "Checking if " + packageName + " can hide StatusBar");
            Log.e(TAG, "Policy: " + policy);
            
            switch (policy) {
                case 0:
                    // ✅ Allow - תן לו להסתיר
                    Log.e(TAG, "✅ ALLOW: " + packageName + " CAN hide StatusBar");
                    return true;
                    
                case 1:
                    // ❌ Block - אל תתן לו להסתיר
                    Log.e(TAG, "❌ BLOCK: " + packageName + " CANNOT hide StatusBar");
                    return false;
                    
                case 2:
                    // ❓ Ask - הצג Dialog
                    Log.e(TAG, "❓ ASK: Showing dialog for " + packageName);
                    showAskDialog(context, packageName);
                    // בינתיים - תן להסתיר (בעתיד תוך שהמשתמש עונה)
                    return true;
                    
                default:
                    return true; // default = Allow
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error in canHideStatusBar: " + e.getMessage());
            return true; // fallback = Allow
        }
    }

    /**
     * הצג Dialog כשמדיניות = Ask
     * "האם לאפשר ל-[יישום] להסתיר את StatusBar?"
     */
    private static void showAskDialog(Context context, String packageName) {
        Log.e(TAG, "💬 Dialog would be shown here for: " + packageName);
        
        // בעתיד אפשר להוסיף:
        // AlertDialog.Builder builder = new AlertDialog.Builder(context);
        // builder.setTitle("Allow StatusBar Hide?");
        // builder.setMessage(packageName + " is trying to hide the StatusBar");
        // builder.setPositiveButton("Allow", ...)
        // builder.setNegativeButton("Block", ...)
        // builder.show();
    }

    /**
     * עדכן את מדיניות היישום (קורא מ-AppListActivity)
     */
    public static void setPolicy(Context context, String packageName, int policy) {
        try {
            SharedPreferences prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE);
            prefs.edit().putInt("statusbar_" + packageName, policy).apply();
            Log.e(TAG, "Policy updated for " + packageName + ": " + policy);
        } catch (Exception e) {
            Log.e(TAG, "Error setting policy: " + e.getMessage());
        }
    }
}
