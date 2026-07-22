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
    public static final String PREF_OPACITY_PREFIX = "opacity_";
    public static final int DEFAULT_OPACITY = 80; // percent

    // Brownish-red taken from the app's adaptive icon background
    private static final int BASE_COLOR = 0xFF983B3B;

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
            editor.remove(PREF_OPACITY_PREFIX + appWidgetId);
        }
        editor.apply();
    }

    public static void updateWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int calories = prefs.getInt(PREF_CALORIES_KEY, -1);
        int opacity = prefs.getInt(PREF_OPACITY_PREFIX + appWidgetId, DEFAULT_OPACITY);

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.calorie_widget);

        views.setTextViewText(R.id.widget_calorie_value, calories >= 0 ? String.valueOf(calories) : "--");

        // Set the background directly on the root view (rather than tinting a child ImageView) so
        // Android doesn't insert its own opaque default background behind an otherwise "transparent" root
        int alpha = Math.round((opacity / 100f) * 255);
        int color = (alpha << 24) | (BASE_COLOR & 0x00FFFFFF);
        views.setInt(R.id.widget_root, "setBackgroundColor", color);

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
