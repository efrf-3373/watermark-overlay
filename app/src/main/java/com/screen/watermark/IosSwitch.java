package com.screen.watermark;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** iOS 风格的开关（51×31pt，圆头滑块 27pt），不依赖任何三方库 */
class IosSwitch extends View {

    interface OnChange {
        void onChanged(boolean checked);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();
    private final float w, h, knob, pad;
    private boolean checked;
    private float progress;
    private ValueAnimator anim;
    private OnChange listener;

    IosSwitch(Context context, boolean checked) {
        super(context);
        this.checked = checked;
        this.progress = checked ? 1f : 0f;
        w = IosUi.dp(context, 51);
        h = IosUi.dp(context, 31);
        knob = IosUi.dp(context, 27);
        pad = IosUi.dp(context, 2);
        setClickable(true);
        setFocusable(true);
        setOnClickListener(v -> toggle());
    }

    void setOnChange(OnChange l) { this.listener = l; }

    boolean isChecked() { return checked; }

    void setChecked(boolean value, boolean notify) {
        if (checked == value) return;
        checked = value;
        animateTo(value ? 1f : 0f);
        if (notify && listener != null) listener.onChanged(checked);
    }

    private void toggle() {
        checked = !checked;
        animateTo(checked ? 1f : 0f);
        if (listener != null) listener.onChanged(checked);
    }

    private void animateTo(float target) {
        if (anim != null) anim.cancel();
        anim = ValueAnimator.ofFloat(progress, target);
        anim.setDuration(180);
        anim.addUpdateListener(a -> {
            progress = (float) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension((int) w, (int) h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Context c = getContext();
        track.set(0, 0, w, h);

        // 轨道：开=系统蓝，关=浅灰
        int off = IosUi.switchOffColor(c);
        int on = IosUi.accentColor(c);
        paint.setColor(blend(off, on, progress));
        canvas.drawRoundRect(track, h / 2f, h / 2f, paint);

        // 滑块
        float travel = w - knob - pad * 2;
        float left = pad + travel * progress;
        paint.setColor(0xFFFFFFFF);
        paint.setShadowLayer(0, 0, 0, 0);
        RectF k = new RectF(left, pad, left + knob, pad + knob);
        canvas.drawRoundRect(k, knob / 2f, knob / 2f, paint);
    }

    private static int blend(int from, int to, float t) {
        int a = (int) (((from >> 24) & 0xFF) + (((to >> 24) & 0xFF) - ((from >> 24) & 0xFF)) * t);
        int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
        int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
        int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
