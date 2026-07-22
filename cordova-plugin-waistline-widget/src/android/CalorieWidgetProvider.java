package com.waist.line.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.widget.RemoteViews;

import com.waist.line.R;

public class CalorieWidgetProvider extends AppWidgetProvider {

    public static final String PREFS_NAME = "com.waist.line.widget.CalorieWidgetProvider";
    public static final String PREF_CALORIES_KEY = "todays_calories";

    public static final String PREF_USE_SYSTEM_TEXT_PREFIX = "use_system_text_";
    public static final String PREF_TEXT_COLOR_PREFIX = "text_color_";
    public static final String PREF_USE_SYSTEM_BG_PREFIX = "use_system_bg_";
    public static final String PREF_BG_COLOR_PREFIX = "bg_color_";

    public static final int DEFAULT_TEXT_COLOR = 0xFFFFFFFF; // white

    // Brownish-red taken from the app's adaptive icon background, ~80% alpha
    public static final int DEFAULT_BG_COLOR = 0xCC983B3B;

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        for (int appWidgetId : appWidgetIds) {
            editor.remove(PREF_USE_SYSTEM_TEXT_PREFIX + appWidgetId);
            editor.remove(PREF_TEXT_COLOR_PREFIX + appWidgetId);
            editor.remove(PREF_USE_SYSTEM_BG_PREFIX + appWidgetId);
            editor.remove(PREF_BG_COLOR_PREFIX + appWidgetId);
        }
        editor.apply();
    }

    public static void updateWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int calories = prefs.getInt(PREF_CALORIES_KEY, -1);

        boolean useSystemText = prefs.getBoolean(PREF_USE_SYSTEM_TEXT_PREFIX + appWidgetId, true);
        int textColor = prefs.getInt(PREF_TEXT_COLOR_PREFIX + appWidgetId, DEFAULT_TEXT_COLOR);

        boolean useSystemBg = prefs.getBoolean(PREF_USE_SYSTEM_BG_PREFIX + appWidgetId, true);
        int bgColor = prefs.getInt(PREF_BG_COLOR_PREFIX + appWidgetId, DEFAULT_BG_COLOR);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.calorie_widget);

        views.setTextViewText(R.id.widget_calorie_value, calories >= 0 ? String.valueOf(calories) : "--");

        // system_accent1_* are the real Material You wallpaper-derived tonal palette resources (API 31+) -
        // same hue family at different lightness steps, so background/text stay readable against each other
        // while both genuinely reflect the wallpaper's accent color (unlike colorAccent, which is just
        // whatever the launcher app's own theme happens to define, not guaranteed to be wallpaper-derived)
        boolean dynamicColorAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;

        if (useSystemText && dynamicColorAvailable) {
            int color = context.getColor(android.R.color.system_accent1_50);
            views.setInt(R.id.widget_calorie_value, "setTextColor", color);
            views.setInt(R.id.widget_kcal_label, "setTextColor", color);
        } else {
            int appliedTextColor = useSystemText ? DEFAULT_TEXT_COLOR : textColor;
            views.setInt(R.id.widget_calorie_value, "setTextColor", appliedTextColor);
            views.setInt(R.id.widget_kcal_label, "setTextColor", appliedTextColor);
        }

        // Set the background directly on the root view (rather than tinting a child ImageView) so
        // Android doesn't insert its own opaque default background behind an otherwise "transparent" root
        if (useSystemBg && dynamicColorAvailable) {
            views.setInt(R.id.widget_root, "setBackgroundColor", context.getColor(android.R.color.system_accent1_600));
        } else {
            int appliedBgColor = useSystemBg ? DEFAULT_BG_COLOR : bgColor;
            views.setInt(R.id.widget_root, "setBackgroundColor", appliedBgColor);
        }

        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launchIntent != null) {
            launchIntent.putExtra("openDiaryToday", true);
            launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }

            PendingIntent pendingIntent = PendingIntent.getActivity(context, appWidgetId, launchIntent, flags);
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent);
        }

        appWidgetManager.updateAppWidget(appWidgetId, views);
    }

    public static void updateAllWidgets(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, CalorieWidgetProvider.class));
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }
}
