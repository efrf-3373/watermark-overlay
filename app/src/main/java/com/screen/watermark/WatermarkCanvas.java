package com.screen.watermark;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;

/**
 * 水印绘制。全屏水印和设置页里的预览共用这一份代码。
 * 间距固定：纵向每 96dp 一行、横向每个字距 48dp 的间隔，不随字号变化；
 * 字号只改变字本身的粗细大小。多条文字时按行交错排布，同时显示。
 */
final class WatermarkCanvas {

    static final float DEFAULT_SIZE = 16f;
    static final float MIN_SIZE = 10f;
    static final float MAX_SIZE = 32f;

    private WatermarkCanvas() {}

    /** 每条文字可带自己的字号；sizes 为空或长度不够时用 fallbackSize */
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
        // 固定间距（不随字号缩放）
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
            // 多条文字时，每条在 96dp 的行距里占一行，彼此交错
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
