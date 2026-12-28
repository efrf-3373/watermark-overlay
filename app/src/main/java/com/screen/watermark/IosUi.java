package com.screen.watermark;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * 界面设计参数集中在这里：整套 UI 按 iOS 的分组卡片样式还原，
 * 想换主色 / 圆角 / 字号，只改这个文件即可。
 */
final class IosUi {

    // ---- 浅色（对应 iOS 系统色） ----
    static int bgColor(Context c) { return dark(c) ? 0xFF000000 : 0xFFF2F2F7; }
    static int cardColor(Context c) { return dark(c) ? 0xFF1C1C1E : 0xFFFFFFFF; }
    static int labelColor(Context c) { return dark(c) ? 0xFFFFFFFF : 0xFF000000; }
    static int secondaryColor(Context c) { return dark(c) ? 0xFF98989F : 0xFF8E8E93; }
    static int separatorColor(Context c) { return dark(c) ? 0xFF38383A : 0xFFE5E5EA; }
    static int accentColor(Context c) { return dark(c) ? 0xFF0A84FF : 0xFF007AFF; }
    static int switchOffColor(Context c) { return dark(c) ? 0xFF39393D : 0xFFE9E9EA; }
    static int dangerColor(Context c) { return dark(c) ? 0xFFFF453A : 0xFFFF3B30; }
    static int previewBgColor(Context c) { return dark(c) ? 0xFF2C2C2E : 0xFF1C1C1E; }

    static boolean dark(Context c) {
        int mode = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    static int dp(Context c, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                c.getResources().getDisplayMetrics()));
    }

    /** iOS 分组卡片：10dp 圆角、纯色底、无描边（深色下略提亮一档） */
    static LinearLayout card(Context c) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(rounded(cardColor(c), 10f, c));
        return box;
    }

    static GradientDrawable rounded(int color, float radiusDp, Context c) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c, radiusDp));
        return d;
    }

    /** 分组标题：13pt、次要色、字距略放宽 */
    static TextView sectionHeader(Context c, String text) {
        TextView v = text(c, text, 12f, secondaryColor(c), false);
        v.setLetterSpacing(0.04f);
        v.setPadding(dp(c, 16), 0, dp(c, 16), 0);
        return v;
    }

    static TextView text(Context c, CharSequence s, float sizeSp, int color, boolean bold) {
        TextView v = new TextView(c);
        v.setText(s);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    /** 卡片内的 0.5dp 分割线，左侧留 16dp 缩进（iOS 分隔线习惯） */
    static View separator(Context c) {
        LinearLayout holder = new LinearLayout(c);
        holder.setOrientation(LinearLayout.HORIZONTAL);
        View pad = new View(c);
        holder.addView(pad, new LinearLayout.LayoutParams(dp(c, 16), dp(c, 0.5f)));
        View line = new View(c);
        line.setBackgroundColor(separatorColor(c));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.5f)));
        holder.addView(line, lp);
        return holder;
    }

    /** 卡片内一行：高 48dp，左右 16dp 内边距 */
    static LinearLayout row(Context c) {
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(android.view.Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(dp(c, 48));
        r.setPadding(dp(c, 16), 0, dp(c, 16), 0);
        return r;
    }

    /** 横屏 / 大屏时把内容限制在 460dp 以内并居中 免得一行拉得太长 */
    static int contentWidth(Context c) {
        int screen = c.getResources().getConfiguration().screenWidthDp;
        return Math.min(screen, 460) <= 0 ? screen : Math.min(screen, 460);
    }

    static boolean landscape(Context c) {
        return c.getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
    }

    static void spacer(Context c, ViewGroup parent, float heightDp) {
        View v = new View(c);
        parent.addView(v, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, heightDp)));
    }
}
