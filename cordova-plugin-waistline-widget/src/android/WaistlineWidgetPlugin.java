package com.waist.line.widget;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaInterface;
import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CordovaWebView;
import org.apache.cordova.PluginResult;
import org.json.JSONArray;
import org.json.JSONException;

public class WaistlineWidgetPlugin extends CordovaPlugin {

    private CallbackContext openDiaryCallback;
    private boolean pendingOpenDiary = false;

    @Override
    public void initialize(CordovaInterface cordova, CordovaWebView webView) {
        super.initialize(cordova, webView);
        pendingOpenDiary = hasOpenDiaryExtra(cordova.getActivity().getIntent());
    }

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        if ("updateCalories".equals(action)) {
            int calories = args.getInt(0);

            Context context = cordova.getActivity().getApplicationContext();
            SharedPreferences.Editor editor = context
                    .getSharedPreferences(CalorieWidgetProvider.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit();
            editor.putInt(CalorieWidgetProvider.PREF_CALORIES_KEY, calories);
            editor.apply();

            CalorieWidgetProvider.updateAllWidgets(context);
            callbackContext.success();
            return true;
        }

        if ("registerOpenDiaryListener".equals(action)) {
            openDiaryCallback = callbackContext;

            if (pendingOpenDiary) {
                pendingOpenDiary = false;
                sendOpenDiaryEvent();
            }

            PluginResult result = new PluginResult(PluginResult.Status.NO_RESULT);
            result.setKeepCallback(true);
            callbackContext.sendPluginResult(result);
            return true;
        }

        return false;
    }

    @Override
    public void onNewIntent(Intent intent) {
        if (!hasOpenDiaryExtra(intent)) {
            return;
        }

        if (openDiaryCallback != null) {
            sendOpenDiaryEvent();
        } else {
            pendingOpenDiary = true;
        }
    }

    private boolean hasOpenDiaryExtra(Intent intent) {
        return intent != null && intent.getBooleanExtra("openDiaryToday", false);
    }

    private void sendOpenDiaryEvent() {
        PluginResult result = new PluginResult(PluginResult.Status.OK, "open-diary-today");
        result.setKeepCallback(true);
        openDiaryCallback.sendPluginResult(result);
    }
}
