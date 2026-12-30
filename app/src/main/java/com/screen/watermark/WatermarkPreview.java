package com.screen.watermark;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

class WatermarkPreview extends View {

    private String[] texts = new String[]{""};
    private float size = WatermarkCanvas.DEFAULT_SIZE;
    private float[] sizes = new float[0];
    private int densityPct = WatermarkCanvas.DEFAULT_DENSITY;
    private int gapDp = WatermarkCanvas.DEFAULT_GAP;

    WatermarkPreview(Context context) {
        super(context);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(IosUi.previewBgColor(context));
        bg.setCornerRadius(IosUi.dp(context, 10));
        setBackground(bg);
    }

    void setSize(float value) {
        float v = Math.max(WatermarkCanvas.MIN_SIZE, Math.min(WatermarkCanvas.MAX_SIZE, value));
        if (v != size) {
            size = v;
            invalidate();
        }
    }

    void setDensity(int pct) {
        int v = Math.max(WatermarkCanvas.MIN_DENSITY, Math.min(WatermarkCanvas.MAX_DENSITY, pct));
        if (v != densityPct) {
            densityPct = v;
            invalidate();
        }
    }

    void setGap(int dp) {
        int v = Math.max(WatermarkCanvas.MIN_GAP, Math.min(WatermarkCanvas.MAX_GAP, dp));
        if (v != gapDp) {
            gapDp = v;
            invalidate();
        }
    }

    void setSizes(float[] value) {
        float[] next = value == null ? new float[0] : value.clone();
        if (java.util.Arrays.equals(next, sizes)) return;
        sizes = next;
        invalidate();
    }

    void setTexts(String[] value) {
        String[] next = value == null ? new String[0] : value;
        if (java.util.Arrays.equals(next, texts)) return;
        texts = next;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.save();
        canvas.clipRect(0, 0, getWidth(), getHeight());
        String[] show = texts.length == 0 ? new String[]{"水印预览"} : texts;
        WatermarkCanvas.draw(canvas, show, sizes, WatermarkCanvas.density(getContext()), size, densityPct, gapDp);
        canvas.restore();
    }
}
