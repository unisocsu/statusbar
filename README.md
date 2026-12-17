# Key Monitor System – קיצורי מקשים לאנדרואיד מקשים

אפליקציית Android (חבילה `com.neo.keymonitor`, מותאמת ל-Android 4.4 KitKat ומכשירי Unisoc/Spreadtrum עם מקלדת פיזית) שמוסיפה קיצורי דרך במקשי החומרה של הטלפון.

## מה זה עושה

שירות הרקע `ButtonMonitorService` קורא ישירות מאירועי הקלט של הליבה:

- `/dev/input/event0` – `sprd-keypad` (מקש MENU ואירועי מקלדת)
- `/dev/input/event1` – `sprd-gpio-keys` (מקש 5, מקשי GPIO ומספרים)

לפי המקש שנלחץ (`KeyActionHandler`):

| מקש | פעולה |
|---|---|
| לחיצה ארוכה על **Menu** | פתיחה/סגירה של וילון סטטוס הבר |
| לחיצה ארוכה על **#** | פתיחת מסך האפליקציות האחרונות (Recents) |
| לחיצה ארוכה (1+ שניות) על **5** | הפעלה/כיבוי של עכבר וירטואלי לאפליקציה שבחזית (`MouseSettingsManager`) |

## מסכים והגדרות

- **MainActivity** – הפעלת השירות, תיבות סימון להפעלה/כיבוי של שלושת הקיצורים ושמירה ב-SharedPreferences.
- **AppListActivity** – "הסתרת סטטוס בר לפי אפליקציה": לכל אפליקציה אפשר לבחור אפשר / חסום / שאל.
- **BootReceiver** – מפעיל מחדש את השירות לאחר עליית המכשיר (`RECEIVE_BOOT_COMPLETED`).

האפליקציה משתמשת ב-`ShellExecutor` (פקודות root) לביצוע הפעולות במערכת, ולכן דורשת הרשאות root.

## בנייה

ה-workflow `.github/workflows/main.yml` בונה APK של debug ומעלה אותו כ-Artifact. אפשר גם לפתוח את הפרויקט ב-Android Studio.
