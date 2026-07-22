package com.waist.line.widget;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;

import com.waist.line.R;

// A standard hex + ARGB slider color picker dialog. The hex field uses RRGGBBAA order.
public class ColorPickerDialog {

    public interface OnColorPickedListener {
        void onColorPicked(int color);
    }

    public static void show(Context context, int initialColor, final OnColorPickedListener listener) {
        View view = LayoutInflater.from(context).inflate(R.layout.color_picker_dialog, null);

        final ColorSwatchView preview = view.findViewById(R.id.picker_preview);
        final EditText hexInput = view.findViewById(R.id.picker_hex_input);
        final SeekBar alphaSeek = view.findViewById(R.id.picker_alpha_seekbar);
        final SeekBar redSeek = view.findViewById(R.id.picker_red_seekbar);
        final SeekBar greenSeek = view.findViewById(R.id.picker_green_seekbar);
        final SeekBar blueSeek = view.findViewById(R.id.picker_blue_seekbar);
        final TextView alphaValue = view.findViewById(R.id.picker_alpha_value);
        final TextView redValue = view.findViewById(R.id.picker_red_value);
        final TextView greenValue = view.findViewById(R.id.picker_green_value);
        final TextView blueValue = view.findViewById(R.id.picker_blue_value);

        hexInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(8)});

        alphaSeek.setMax(255);
        redSeek.setMax(255);
        greenSeek.setMax(255);
        blueSeek.setMax(255);

        final int[] current = {initialColor};
        final boolean[] updatingFromCode = {false};

        final Runnable applySliders = new Runnable() {
            @Override
            public void run() {
                if (updatingFromCode[0]) return;

                int a = alphaSeek.getProgress();
                int r = redSeek.getProgress();
                int g = greenSeek.getProgress();
                int b = blueSeek.getProgress();
                current[0] = Color.argb(a, r, g, b);

                updatingFromCode[0] = true;
                hexInput.setText(String.format("%02X%02X%02X%02X", r, g, b, a));
                updatingFromCode[0] = false;

                alphaValue.setText(String.valueOf(a));
                redValue.setText(String.valueOf(r));
                greenValue.setText(String.valueOf(g));
                blueValue.setText(String.valueOf(b));
                preview.setColor(current[0]);
            }
        };

        SeekBar.OnSeekBarChangeListener sliderListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                applySliders.run();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        alphaSeek.setOnSeekBarChangeListener(sliderListener);
        redSeek.setOnSeekBarChangeListener(sliderListener);
        greenSeek.setOnSeekBarChangeListener(sliderListener);
        blueSeek.setOnSeekBarChangeListener(sliderListener);

        hexInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (updatingFromCode[0]) return;

                String hex = s.toString();
                if (hex.length() != 8) return;

                try {
                    int r = Integer.parseInt(hex.substring(0, 2), 16);
                    int g = Integer.parseInt(hex.substring(2, 4), 16);
                    int b = Integer.parseInt(hex.substring(4, 6), 16);
                    int a = Integer.parseInt(hex.substring(6, 8), 16);
                    current[0] = Color.argb(a, r, g, b);

                    updatingFromCode[0] = true;
                    alphaSeek.setProgress(a);
                    redSeek.setProgress(r);
                    greenSeek.setProgress(g);
                    blueSeek.setProgress(b);
                    alphaValue.setText(String.valueOf(a));
                    redValue.setText(String.valueOf(r));
                    greenValue.setText(String.valueOf(g));
                    blueValue.setText(String.valueOf(b));
                    updatingFromCode[0] = false;

                    preview.setColor(current[0]);
                } catch (NumberFormatException ignored) {}
            }
        });

        int a = Color.alpha(initialColor);
        int r = Color.red(initialColor);
        int g = Color.green(initialColor);
        int b = Color.blue(initialColor);

        updatingFromCode[0] = true;
        alphaSeek.setProgress(a);
        redSeek.setProgress(r);
        greenSeek.setProgress(g);
        blueSeek.setProgress(b);
        hexInput.setText(String.format("%02X%02X%02X%02X", r, g, b, a));
        alphaValue.setText(String.valueOf(a));
        redValue.setText(String.valueOf(r));
        greenValue.setText(String.valueOf(g));
        blueValue.setText(String.valueOf(b));
        updatingFromCode[0] = false;
        preview.setColor(initialColor);

        new AlertDialog.Builder(context)
                .setTitle(R.string.widget_color_picker_title)
                .setView(view)
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        listener.onColorPicked(current[0]);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
