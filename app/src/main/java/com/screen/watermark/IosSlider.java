package com.screen.watermark;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

/** iOS 风格滑块：4dp 轨道 + 28dp 圆形滑块，整数值 */
class IosSlider extends View {

    interface OnValueChange {
        void onChanged(int value);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final int min, max;
    private final float trackH, knob, height;
    private int value;
    private OnValueChange listener;

    IosSlider(Context context, int min, int max, int value) {
        super(context);
        this.min = min;
        this.max = max;
        this.value = Math.max(min, Math.min(max, value));
        this.trackH = IosUi.dp(context, 4);
        this.knob = IosUi.dp(context, 28);
        this.height = IosUi.dp(context, 44);
    }

    void setOnValueChange(OnValueChange l) { this.listener = l; }

    int getValue() { return value; }

    void setValue(int v, boolean notify) {
        int next = Math.max(min, Math.min(max, v));
        if (next == value) return;
        value = next;
        invalidate();
        if (notify && listener != null) listener.onChanged(value);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        setMeasuredDimension(w, (int) height);
    }

    private float progress() {
        return (max == min) ? 0f : (value - min) / (float) (max - min);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Context c = getContext();
        float cy = getHeight() / 2f;
        float left = knob / 2f;
        float right = getWidth() - knob / 2f;

        // 未填充轨道
        paint.setColor(IosUi.switchOffColor(c));
        rect.set(left, cy - trackH / 2f, right, cy + trackH / 2f);
        canvas.drawRoundRect(rect, trackH / 2f, trackH / 2f, paint);

        // 已填充轨道
        float x = left + (right - left) * progress();
        paint.setColor(IosUi.accentColor(c));
        rect.set(left, cy - trackH / 2f, Math.max(x, left + trackH), cy + trackH / 2f);
        canvas.drawRoundRect(rect, trackH / 2f, trackH / 2f, paint);

        // 滑块：白片 + 投影 + 细描边，放在轨道之上，白卡片上也清楚
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFFFFFFF);
        paint.setShadowLayer(IosUi.dp(c, 3), 0, IosUi.dp(c, 1), 0x33000000);
        canvas.drawCircle(x, cy, knob / 2f, paint);
        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, IosUi.dp(c, 0.5f)));
        paint.setColor(0x1F000000);
        canvas.drawCircle(x, cy, knob / 2f - 0.5f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                apply(event.getX());
                if (event.getActionMasked() == MotionEvent.ACTION_UP) performClick();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private void apply(float touchX) {
        float left = knob / 2f;
        float right = getWidth() - knob / 2f;
        float p = (touchX - left) / Math.max(1f, right - left);
        p = Math.max(0f, Math.min(1f, p));
        int next = Math.round(min + p * (max - min));
        if (next != value) {
            value = next;
            invalidate();
            if (listener != null) listener.onChanged(value);
        }
    }
}
