package com.screen.watermark;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

/** 设置页里的水印预览块：画法和全屏水印完全一致 */
class WatermarkPreview extends View {

    private String[] texts = new String[]{""};
    private float size = WatermarkCanvas.DEFAULT_SIZE;
    private float[] sizes = new float[0];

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

    void setSizes(float[] value) {
        // 复制一份 否则外面改同一个数组时这里比不出差别 预览就不会重画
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
        WatermarkCanvas.draw(canvas, show, sizes, WatermarkCanvas.density(getContext()), size);
        canvas.restore();
    }
}
