package com.screen.watermark;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static final int MAX_CHARS = 30;
    private static final int MAX_ITEMS = 4;
    private static final int REQUEST_OVERLAY = 21;
    private static final int REQUEST_NOTIFICATION = 22;
    private static final int REQUEST_SCREEN = 23;

    private LinearLayout textCard;
    private final List<EditText> inputs = new ArrayList<>();
    private final List<String> draft = new ArrayList<>();

    private TextView statusValue;
    private TextView sizeValue;
    private TextView densityValue;
    private IosSlider densitySlider;
    private TextView gapValue;
    private IosSlider gapSlider;
    private LinearLayout densityCard;
    private TextView permissionRow;
    private TextView recordState;
    private WatermarkPreview preview;
    private IosSwitch switchView;
    private IosSlider sizeSlider;
    private LinearLayout sizeCard;
    private LinearLayout perItemBox;
    private final List<IosSlider> itemSliders = new ArrayList<>();
    private final List<TextView> itemValues = new ArrayList<>();
    private float[] itemSizes = new float[0];
    private LinearLayout permissionHeader;
    private LinearLayout permissionCard;
    private String pendingText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applyBarStyle();
        setContentView(buildContent());
        bindState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshPermissionRow();
        syncSwitch();
    }

    private void applyBarStyle() {
        Window w = getWindow();
        w.setStatusBarColor(IosUi.bgColor(this));
        w.setNavigationBarColor(IosUi.bgColor(this));
        if (Build.VERSION.SDK_INT >= 26) {
            View decor = w.getDecorView();
            int flags = decor.getSystemUiVisibility();
            if (IosUi.dark(this)) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            } else {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    private View buildContent() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(IosUi.bgColor(this));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(IosUi.dp(this, 20), IosUi.dp(this, 8), IosUi.dp(this, 20), IosUi.dp(this, 40));
        FrameLayout holder = new FrameLayout(this);
        FrameLayout.LayoutParams rootLp = new FrameLayout.LayoutParams(
                IosUi.dp(this, IosUi.contentWidth(this)), ViewGroup.LayoutParams.WRAP_CONTENT);
        rootLp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
        holder.addView(root, rootLp);
        scroll.addView(holder, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(IosUi.text(this, "屏幕水印", 28f, IosUi.labelColor(this), true), wrap());

        addHeader(root, "水印文字", 28);
        textCard = IosUi.card(this);
        root.addView(textCard, cardLp());

        addHeader(root, "字号", 28);
        sizeCard = IosUi.card(this);
        root.addView(sizeCard, cardLp());

        LinearLayout sizeRow = IosUi.row(this);
        sizeRow.addView(IosUi.text(this, "水印字号", 15f, IosUi.labelColor(this), false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sizeValue = IosUi.text(this, "", 15f, IosUi.secondaryColor(this), false);
        sizeRow.addView(sizeValue);
        sizeCard.addView(sizeRow, matchWrap());

        sizeCard.addView(IosUi.separator(this), matchWrap());

        LinearLayout sliderRow = IosUi.row(this);
        sliderRow.setPadding(IosUi.dp(this, 16), 0, IosUi.dp(this, 16), 0);
        sizeSlider = new IosSlider(this,
                (int) WatermarkCanvas.MIN_SIZE, (int) WatermarkCanvas.MAX_SIZE,
                (int) WatermarkCanvas.DEFAULT_SIZE);
        sliderRow.addView(sizeSlider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sizeCard.addView(sliderRow, matchWrap());

        perItemBox = new LinearLayout(this);
        perItemBox.setOrientation(LinearLayout.VERTICAL);
        sizeCard.addView(perItemBox, matchWrap());

        addHeader(root, "密度", 28);
        densityCard = IosUi.card(this);
        root.addView(densityCard, cardLp());

        LinearLayout densityRow = IosUi.row(this);
        densityRow.addView(IosUi.text(this, "水印密度", 15f, IosUi.labelColor(this), false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        densityValue = IosUi.text(this, "", 15f, IosUi.secondaryColor(this), false);
        densityRow.addView(densityValue);
        densityCard.addView(densityRow, matchWrap());

        densityCard.addView(IosUi.separator(this), matchWrap());

        LinearLayout densitySliderRow = IosUi.row(this);
        densitySliderRow.setPadding(IosUi.dp(this, 16), 0, IosUi.dp(this, 16), 0);
        densitySlider = new IosSlider(this,
                WatermarkCanvas.MIN_DENSITY, WatermarkCanvas.MAX_DENSITY,
                WatermarkCanvas.DEFAULT_DENSITY);
        densitySliderRow.addView(densitySlider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        densityCard.addView(densitySliderRow, matchWrap());

        densityCard.addView(IosUi.separator(this), matchWrap());

        LinearLayout gapRow = IosUi.row(this);
        gapRow.addView(IosUi.text(this, "左右间距", 15f, IosUi.labelColor(this), false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        gapValue = IosUi.text(this, "", 15f, IosUi.secondaryColor(this), false);
        gapRow.addView(gapValue);
        densityCard.addView(gapRow, matchWrap());

        densityCard.addView(IosUi.separator(this), matchWrap());

        LinearLayout gapSliderRow = IosUi.row(this);
        gapSliderRow.setPadding(IosUi.dp(this, 16), 0, IosUi.dp(this, 16), 0);
        gapSlider = new IosSlider(this,
                WatermarkCanvas.MIN_GAP, WatermarkCanvas.MAX_GAP, WatermarkCanvas.DEFAULT_GAP);
        gapSliderRow.addView(gapSlider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        densityCard.addView(gapSliderRow, matchWrap());

        addHeader(root, "预览", 28);
        LinearLayout previewCard = IosUi.card(this);
        root.addView(previewCard, cardLp());

        preview = new WatermarkPreview(this);
        int previewHeight = Math.min(190,
                Math.max(120, (int) (getResources().getConfiguration().screenHeightDp * 0.34f)));
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, IosUi.dp(this, previewHeight));
        previewLp.setMargins(IosUi.dp(this, 12), IosUi.dp(this, 12), IosUi.dp(this, 12), IosUi.dp(this, 12));
        previewCard.addView(preview, previewLp);

        addHeader(root, "显示", 28);
        LinearLayout switchCard = IosUi.card(this);
        root.addView(switchCard, cardLp());

        LinearLayout switchRow = IosUi.row(this);
        switchRow.addView(IosUi.text(this, "显示水印", 15f, IosUi.labelColor(this), false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        switchView = new IosSwitch(this, false);
        switchRow.addView(switchView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        switchCard.addView(switchRow, matchWrap());

        switchCard.addView(IosUi.separator(this), matchWrap());

        LinearLayout statusRow = IosUi.row(this);
        statusRow.addView(IosUi.text(this, "状态", 15f, IosUi.labelColor(this), false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        statusValue = IosUi.text(this, "未开启", 15f, IosUi.secondaryColor(this), false);
        statusRow.addView(statusValue);
        switchCard.addView(statusRow, matchWrap());

        addHeader(root, "更多", 28);
        LinearLayout moreCard = IosUi.card(this);
        root.addView(moreCard, cardLp());

        LinearLayout imgRow = IosUi.row(this);
        imgRow.addView(IosUi.text(this, "图片加水印", 15f, IosUi.labelColor(this), false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView imgChevron = IosUi.text(this, "›", 17f, IosUi.secondaryColor(this), false);
        imgRow.addView(imgChevron);
        imgRow.setOnClickListener(v -> startActivity(new Intent(this, ImageWatermarkActivity.class)));
        moreCard.addView(imgRow, matchWrap());

        moreCard.addView(IosUi.separator(this), matchWrap());

        LinearLayout recRow = IosUi.row(this);
        recRow.addView(IosUi.text(this, "录屏加水印", 15f, IosUi.labelColor(this), false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        recordState = IosUi.text(this, "", 15f, IosUi.secondaryColor(this), false);
        recRow.addView(recordState);
        recRow.setOnClickListener(v -> toggleRecord());
        moreCard.addView(recRow, matchWrap());

        permissionHeader = addHeader(root, "权限", 28);
        permissionCard = IosUi.card(this);
        permissionCard.setVisibility(View.GONE);
        root.addView(permissionCard, cardLp());

        LinearLayout permRow = IosUi.row(this);
        permissionRow = IosUi.text(this, "开启「显示在其他应用上层」", 15f, IosUi.accentColor(this), false);
        permRow.addView(permissionRow, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView chevron = IosUi.text(this, "›", 17f, IosUi.secondaryColor(this), false);
        chevron.setGravity(Gravity.CENTER_VERTICAL);
        permRow.addView(chevron);
        permissionCard.addView(permRow, matchWrap());
        permRow.setOnClickListener(v -> openOverlaySettings());

        return scroll;
    }

    private void rebuildRows(List<String> values, int focusIndex) {
        draft.clear();
        draft.addAll(values);
        inputs.clear();
        textCard.removeAllViews();

        boolean multi = draft.size() > 1;
        for (int i = 0; i < draft.size(); i++) {
            final int index = i;
            LinearLayout row = IosUi.row(this);
            EditText e = buildInput();
            e.setText(draft.get(i));
            e.setSelection(e.getText().length());
            e.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(Editable s) {
                    if (index < draft.size()) draft.set(index, s.toString());
                    applyTexts();
                }
            });
            row.addView(e, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (multi) {
                TextView del = IosUi.text(this, "×", 17f, IosUi.secondaryColor(this), false);
                del.setPadding(IosUi.dp(this, 10), IosUi.dp(this, 4), 0, IosUi.dp(this, 4));
                del.setOnClickListener(v -> {
                    int at = inputs.indexOf(e);
                    if (at < 0) return;
                    List<String> next = new ArrayList<>(draft);
                    if (at < next.size()) next.remove(at);
                    if (next.isEmpty()) next.add("");
                    rebuildRows(next, Math.max(0, at - 1));
                    applyTexts();
                });
                row.addView(del);
            }
            textCard.addView(row, matchWrap());
            inputs.add(e);

            textCard.addView(IosUi.separator(this), matchWrap());
        }

        LinearLayout addRow = IosUi.row(this);
        addRow.setMinimumHeight(IosUi.dp(this, 44));
        TextView add = IosUi.text(this, draft.size() >= MAX_ITEMS ? "最多 4 条" : "添加一条", 17f,
                draft.size() >= MAX_ITEMS ? IosUi.secondaryColor(this) : IosUi.accentColor(this), false);
        addRow.addView(add, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCard.addView(addRow, matchWrap());
        if (draft.size() < MAX_ITEMS) {
            addRow.setOnClickListener(v -> {
                List<String> next = new ArrayList<>(draft);
                next.add("");
                rebuildRows(next, next.size() - 1);
            });
        }

        if (focusIndex >= 0 && focusIndex < inputs.size()) {
            EditText target = inputs.get(focusIndex);
            target.requestFocus();
            target.post(() -> {
                android.view.inputmethod.InputMethodManager imm =
                        (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(target, 0);
            });
        }
    }

    private EditText buildInput() {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setBackground(null);
        e.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15f);
        e.setTextColor(IosUi.labelColor(this));
        e.setHintTextColor(IosUi.secondaryColor(this));
        e.setHint("水印文字");
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_CHARS)});
        e.setPadding(0, 0, 0, 0);
        e.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        return e;
    }

    private void applyTexts() {
        List<String> cleaned = new ArrayList<>();
        for (String s : draft) {
            String v = s == null ? "" : s.trim();
            if (!v.isEmpty()) cleaned.add(v);
        }
        WatermarkService.setTexts(this, cleaned);
        alignSizes(cleaned.size());
        preview.setTexts(cleaned.toArray(new String[0]));
        preview.setSizes(itemSizes);
        rebuildSizeRows();
        if (WatermarkService.isRunning()) {
            if (cleaned.isEmpty()) {
                stopWatermark();
            } else {
                pushUpdate();
            }
        }
    }

    private void bindState() {
        List<String> saved = WatermarkService.getTexts(this);
        if (saved.isEmpty()) saved.add("");
        rebuildRows(saved, -1);

        float savedSize = WatermarkService.getSize(this);
        String[] shown = savedTexts(saved);
        sizeSlider.setValue((int) savedSize, false);
        sizeValue.setText((int) savedSize + "");
        itemSizes = WatermarkService.getSizes(this, shown.length);

        preview.setSize(savedSize);
        preview.setTexts(shown);
        preview.setSizes(itemSizes);
        rebuildSizeRows();

        int savedDensity = WatermarkService.getDensity(this);
        densitySlider.setValue(savedDensity, false);
        densityValue.setText(savedDensity + "%");
        preview.setDensity(savedDensity);

        densitySlider.setOnValueChange(value -> {
            densityValue.setText(value + "%");
            preview.setDensity(value);
            WatermarkService.setDensity(MainActivity.this, value);
            if (WatermarkService.isRunning()) pushUpdate();
        });

        int savedGap = WatermarkService.getGap(this);
        gapSlider.setValue(savedGap, false);
        gapValue.setText(savedGap + "dp");
        preview.setGap(savedGap);

        gapSlider.setOnValueChange(value -> {
            gapValue.setText(value + "dp");
            preview.setGap(value);
            WatermarkService.setGap(MainActivity.this, value);
            if (WatermarkService.isRunning()) pushUpdate();
        });

        sizeSlider.setOnValueChange(value -> {
            sizeValue.setText(value + "");
            preview.setSize(value);
            WatermarkService.setSize(MainActivity.this, value);
            for (int i = 0; i < itemSizes.length; i++) itemSizes[i] = value;
            WatermarkService.setSizes(MainActivity.this, itemSizes);
            for (int i = 0; i < itemSliders.size(); i++) {
                itemSliders.get(i).setValue(value, false);
                itemValues.get(i).setText((int) value + "");
            }
            preview.setSizes(itemSizes);
            if (WatermarkService.isRunning()) pushUpdate();
        });

        switchView.setOnChange(checked -> {
            if (checked) {
                enableWatermark();
            } else {
                stopWatermark();
            }
        });
    }

    private void alignSizes(int count) {
        float fallback = sizeSlider == null ? WatermarkCanvas.DEFAULT_SIZE : sizeSlider.getValue();
        if (fallback <= 0) fallback = WatermarkCanvas.DEFAULT_SIZE;
        float[] next = new float[count];
        for (int i = 0; i < count; i++) {
            next[i] = i < itemSizes.length ? itemSizes[i] : fallback;
        }
        itemSizes = next;
        WatermarkService.setSizes(this, itemSizes);
    }

    private void rebuildSizeRows() {
        if (perItemBox == null) return;
        perItemBox.removeAllViews();
        itemSliders.clear();
        itemValues.clear();
        if (itemSizes.length < 2) return;

        for (int i = 0; i < itemSizes.length; i++) {
            final int index = i;
            perItemBox.addView(IosUi.separator(this), matchWrap());

            LinearLayout row = IosUi.row(this);
            row.addView(IosUi.text(this, "第 " + (i + 1) + " 条", 15f, IosUi.labelColor(this), false),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView value = IosUi.text(this, (int) itemSizes[i] + "", 17f,
                    IosUi.secondaryColor(this), false);
            row.addView(value);
            perItemBox.addView(row, matchWrap());
            itemValues.add(value);

            LinearLayout sliderRow = IosUi.row(this);
            sliderRow.setPadding(IosUi.dp(this, 16), 0, IosUi.dp(this, 16), 0);
            IosSlider slider = new IosSlider(this,
                    (int) WatermarkCanvas.MIN_SIZE, (int) WatermarkCanvas.MAX_SIZE,
                    (int) itemSizes[i]);
            sliderRow.addView(slider, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            perItemBox.addView(sliderRow, matchWrap());
            itemSliders.add(slider);

            slider.setOnValueChange(v -> {
                if (index >= itemSizes.length) return;
                itemSizes[index] = v;
                itemValues.get(index).setText(v + "");
                WatermarkService.setSizes(MainActivity.this, itemSizes);
                preview.setSizes(itemSizes);
                if (WatermarkService.isRunning()) pushUpdate();
            });
        }
    }

    private String[] savedTexts(List<String> values) {
        List<String> cleaned = new ArrayList<>();
        for (String s : values) {
            String v = s == null ? "" : s.trim();
            if (!v.isEmpty()) cleaned.add(v);
        }
        return cleaned.toArray(new String[0]);
    }

    private void pushUpdate() {
        startService(new Intent(this, WatermarkService.class)
                .setAction(WatermarkService.ACTION_UPDATE));
    }

    private void syncSwitch() {
        boolean on = WatermarkService.isOn(this);
        boolean running = WatermarkService.isRunning();
        switchView.setChecked(on, false);
        statusValue.setText(on || running ? "显示中" : "未开启");
        statusValue.setTextColor(on || running ? IosUi.accentColor(this) : IosUi.secondaryColor(this));
    }

    private void refreshPermissionRow() {
        boolean granted = Settings.canDrawOverlays(this);
        if (permissionCard != null) permissionCard.setVisibility(granted ? View.GONE : View.VISIBLE);
        if (permissionHeader != null) permissionHeader.setVisibility(granted ? View.GONE : View.VISIBLE);
    }

    private void enableWatermark() {
        List<String> cleaned = new ArrayList<>();
        for (String s : draft) {
            String v = s == null ? "" : s.trim();
            if (!v.isEmpty()) cleaned.add(v);
        }
        if (cleaned.isEmpty()) {
            Toast.makeText(this, "先输入水印文字", Toast.LENGTH_SHORT).show();
            switchView.setChecked(false, false);
            if (!inputs.isEmpty()) inputs.get(0).requestFocus();
            return;
        }
        if (!Settings.canDrawOverlays(this)) {
            pendingText = cleaned.get(0);
            openOverlaySettings();
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, REQUEST_NOTIFICATION);
        }
        WatermarkService.setTexts(this, cleaned);
        WatermarkService.setSize(this, sizeSlider.getValue());
        alignSizes(cleaned.size());
        WatermarkService.setSizes(this, itemSizes);
        startForegroundService(new Intent(this, WatermarkService.class)
                .setAction(WatermarkService.ACTION_START));
        switchView.setChecked(true, false);
        statusValue.setText("显示中");
        statusValue.setTextColor(IosUi.accentColor(this));
    }

    private void stopWatermark() {
        if (WatermarkService.isRunning()) {
            startService(new Intent(this, WatermarkService.class)
                    .setAction(WatermarkService.ACTION_STOP));
        }
        WatermarkService.setOn(this, false);
        switchView.setChecked(false, false);
        statusValue.setText("未开启");
        statusValue.setTextColor(IosUi.secondaryColor(this));
    }

    private void toggleRecord() {
        if (ScreenRecordService.isRecording()) {
            startService(new Intent(this, ScreenRecordService.class)
                    .setAction(ScreenRecordService.ACTION_STOP));
            recordState.setText("");
            return;
        }
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "要先允许悬浮窗 水印才进得了画面", Toast.LENGTH_SHORT).show();
            openOverlaySettings();
            return;
        }
        MediaProjectionManager mpm = (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        startActivityForResult(mpm.createScreenCaptureIntent(), REQUEST_SCREEN);
    }

    private void openOverlaySettings() {
        try {
            startActivityForResult(new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())), REQUEST_OVERLAY);
        } catch (Exception e) {
            Toast.makeText(this, "打不开悬浮窗权限页面", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SCREEN) {
            if (resultCode == RESULT_OK && data != null) {
                startForegroundService(new Intent(this, ScreenRecordService.class)
                        .setAction(ScreenRecordService.ACTION_START)
                        .putExtra(ScreenRecordService.EXTRA_CODE, resultCode)
                        .putExtra(ScreenRecordService.EXTRA_DATA, data));
                recordState.setText("录制中");
                recordState.setTextColor(IosUi.dangerColor(this));
            } else {
                recordState.setText("");
            }
            return;
        }
        if (requestCode == REQUEST_OVERLAY) {
            refreshPermissionRow();
            if (Settings.canDrawOverlays(this)) {
                if (pendingText != null && !pendingText.isEmpty()) {
                    pendingText = null;
                    enableWatermark();
                }
            } else {
                pendingText = null;
                switchView.setChecked(false, false);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    private LinearLayout addHeader(LinearLayout root, String text, int topDp) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, IosUi.dp(this, topDp), 0, IosUi.dp(this, 7));
        box.addView(IosUi.sectionHeader(this, text), wrap());
        root.addView(box, wrap());
        return box;
    }

    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams cardLp() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
}
