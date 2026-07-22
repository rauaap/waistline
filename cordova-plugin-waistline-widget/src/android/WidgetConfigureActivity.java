package com.waist.line.widget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import com.waist.line.R;

public class WidgetConfigureActivity extends Activity {

    private int appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setResult(RESULT_CANCELED);
        setContentView(R.layout.widget_configure_activity);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            appWidgetId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        }

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
            return;
        }

        final SharedPreferences prefs = getSharedPreferences(CalorieWidgetProvider.PREFS_NAME, MODE_PRIVATE);
        boolean isReconfiguringExisting = prefs.contains(CalorieWidgetProvider.PREF_OPACITY_PREFIX + appWidgetId);
        int savedOpacity = prefs.getInt(CalorieWidgetProvider.PREF_OPACITY_PREFIX + appWidgetId, CalorieWidgetProvider.DEFAULT_OPACITY);

        final SeekBar seekBar = findViewById(R.id.opacity_seekbar);
        final TextView valueLabel = findViewById(R.id.opacity_value_label);

        seekBar.setMax(100);
        seekBar.setProgress(savedOpacity);
        valueLabel.setText(savedOpacity + "%");

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                valueLabel.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        Button addButton = findViewById(R.id.add_widget_button);
        addButton.setText(isReconfiguringExisting ? R.string.widget_save_button : R.string.widget_add_button);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putInt(CalorieWidgetProvider.PREF_OPACITY_PREFIX + appWidgetId, seekBar.getProgress());
                editor.apply();

                AppWidgetManager manager = AppWidgetManager.getInstance(WidgetConfigureActivity.this);
                CalorieWidgetProvider.updateWidget(WidgetConfigureActivity.this, manager, appWidgetId);

                Intent result = new Intent();
                result.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId);
                setResult(RESULT_OK, result);
                finish();
            }
        });
    }
}
