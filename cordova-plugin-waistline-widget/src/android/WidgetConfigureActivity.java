package com.waist.line.widget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;

import com.waist.line.R;

public class WidgetConfigureActivity extends Activity {

    private int appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    private int textColor;
    private int bgColor;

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
        boolean isReconfiguringExisting = prefs.contains(CalorieWidgetProvider.PREF_USE_SYSTEM_BG_PREFIX + appWidgetId);

        boolean useSystemText = prefs.getBoolean(CalorieWidgetProvider.PREF_USE_SYSTEM_TEXT_PREFIX + appWidgetId, true);
        textColor = prefs.getInt(CalorieWidgetProvider.PREF_TEXT_COLOR_PREFIX + appWidgetId, CalorieWidgetProvider.DEFAULT_TEXT_COLOR);

        boolean useSystemBg = prefs.getBoolean(CalorieWidgetProvider.PREF_USE_SYSTEM_BG_PREFIX + appWidgetId, true);
        bgColor = prefs.getInt(CalorieWidgetProvider.PREF_BG_COLOR_PREFIX + appWidgetId, CalorieWidgetProvider.DEFAULT_BG_COLOR);

        final TextView textColorLabel = findViewById(R.id.text_color_label);
        final ColorSwatchView textColorSwatch = findViewById(R.id.text_color_swatch);
        final Switch textColorSystemSwitch = findViewById(R.id.text_color_system_switch);

        final TextView bgColorLabel = findViewById(R.id.bg_color_label);
        final ColorSwatchView bgColorSwatch = findViewById(R.id.bg_color_swatch);
        final Switch bgColorSystemSwitch = findViewById(R.id.bg_color_system_switch);

        textColorSwatch.setColor(textColor);
        bgColorSwatch.setColor(bgColor);

        textColorSystemSwitch.setChecked(useSystemText);
        bgColorSystemSwitch.setChecked(useSystemBg);

        setRowEnabled(textColorLabel, textColorSwatch, !useSystemText);
        setRowEnabled(bgColorLabel, bgColorSwatch, !useSystemBg);

        textColorSystemSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setRowEnabled(textColorLabel, textColorSwatch, !isChecked);
            }
        });

        bgColorSystemSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setRowEnabled(bgColorLabel, bgColorSwatch, !isChecked);
            }
        });

        textColorSwatch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (textColorSystemSwitch.isChecked()) return;
                ColorPickerDialog.show(WidgetConfigureActivity.this, textColor, new ColorPickerDialog.OnColorPickedListener() {
                    @Override
                    public void onColorPicked(int color) {
                        textColor = color;
                        textColorSwatch.setColor(color);
                    }
                });
            }
        });

        bgColorSwatch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (bgColorSystemSwitch.isChecked()) return;
                ColorPickerDialog.show(WidgetConfigureActivity.this, bgColor, new ColorPickerDialog.OnColorPickedListener() {
                    @Override
                    public void onColorPicked(int color) {
                        bgColor = color;
                        bgColorSwatch.setColor(color);
                    }
                });
            }
        });

        Button addButton = findViewById(R.id.add_widget_button);
        addButton.setText(isReconfiguringExisting ? R.string.widget_save_button : R.string.widget_add_button);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean(CalorieWidgetProvider.PREF_USE_SYSTEM_TEXT_PREFIX + appWidgetId, textColorSystemSwitch.isChecked());
                editor.putInt(CalorieWidgetProvider.PREF_TEXT_COLOR_PREFIX + appWidgetId, textColor);
                editor.putBoolean(CalorieWidgetProvider.PREF_USE_SYSTEM_BG_PREFIX + appWidgetId, bgColorSystemSwitch.isChecked());
                editor.putInt(CalorieWidgetProvider.PREF_BG_COLOR_PREFIX + appWidgetId, bgColor);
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

    private void setRowEnabled(TextView label, View swatch, boolean enabled) {
        label.setEnabled(enabled);
        label.setAlpha(enabled ? 1f : 0.4f);
        swatch.setEnabled(enabled);
        swatch.setAlpha(enabled ? 1f : 0.4f);
    }
}
