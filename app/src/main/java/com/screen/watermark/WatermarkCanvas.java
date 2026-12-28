package com.screen.watermark;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;

final class WatermarkCanvas {

    static final float DEFAULT_SIZE = 16f;
    static final float MIN_SIZE = 10f;
    static final float MAX_SIZE = 32f;

    private WatermarkCanvas() {}

    static void draw(Canvas canvas, String[] texts, float[] sizes, float density, float fallbackSize) {
        if (texts == null || texts.length == 0) return;
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        if (width == 0 || height == 0) return;

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(Color.argb(82, 255, 255, 255));
        fill.setTypeface(Typeface.DEFAULT_BOLD);

        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setColor(Color.argb(72, 0, 0, 0));
        stroke.setTypeface(Typeface.DEFAULT_BOLD);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Math.max(1f, density));

        float cx = width / 2f;
        float cy = height / 2f;
        double diagonal = Math.sqrt((double) width * width + (double) height * height);
        float stepY = 96f * density;
        float gapX = 48f * density;
        int count = texts.length;

        canvas.save();
        canvas.rotate(-28f, cx, cy);
        for (int i = 0; i < count; i++) {
            String text = texts[i];
            if (text == null || text.isEmpty()) continue;
            float sizeDp = sizes != null && i < sizes.length ? sizes[i] : fallbackSize;
            float size = Math.max(MIN_SIZE, Math.min(MAX_SIZE, sizeDp));
            float textSize = size * density;
            fill.setTextSize(textSize);
            stroke.setTextSize(textSize);
            float stepX = Math.max(stroke.measureText(text), fill.measureText(text)) + gapX;
            float offsetY = count == 1 ? 0f : stepY * i / count;
            float offsetX = count == 1 ? 0f : gapX * i / count;
            for (float y = (float) (cy - diagonal) + offsetY; y <= cy + diagonal; y += stepY) {
                for (float x = (float) (cx - diagonal) - stepX + offsetX; x <= cx + diagonal; x += stepX) {
                    canvas.drawText(text, x, y, stroke);
                    canvas.drawText(text, x, y, fill);
                }
            }
        }
        canvas.restore();
    }

    static float density(Context c) {
        return c.getResources().getDisplayMetrics().density;
    }
}
