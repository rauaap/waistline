package com.waist.line.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

// A circular color preview swatch. Draws a checkerboard behind the color so alpha is visible.
public class ColorSwatchView extends View {

    private static Bitmap checkerBitmap;

    private final Paint checkerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint colorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();

    public ColorSwatchView(Context context) {
        super(context);
        init();
    }

    public ColorSwatchView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        if (checkerBitmap == null) {
            checkerBitmap = createCheckerBitmap();
        }
        checkerPaint.setShader(new BitmapShader(checkerBitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
        colorPaint.setColor(Color.WHITE);
    }

    public void setColor(int color) {
        colorPaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        bounds.set(0, 0, w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawOval(bounds, checkerPaint);
        canvas.drawOval(bounds, colorPaint);
    }

    private static Bitmap createCheckerBitmap() {
        int tile = 8;
        Bitmap bitmap = Bitmap.createBitmap(tile * 2, tile * 2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        Paint light = new Paint();
        light.setColor(0xFFCCCCCC);
        Paint dark = new Paint();
        dark.setColor(0xFF999999);

        canvas.drawRect(0, 0, tile, tile, light);
        canvas.drawRect(tile, 0, tile * 2, tile, dark);
        canvas.drawRect(0, tile, tile, tile * 2, dark);
        canvas.drawRect(tile, tile, tile * 2, tile * 2, light);

        return bitmap;
    }
}
