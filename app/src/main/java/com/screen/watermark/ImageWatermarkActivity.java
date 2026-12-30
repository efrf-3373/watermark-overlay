package com.screen.watermark;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class ImageWatermarkActivity extends Activity {

    private static final int REQUEST_PICK = 31;
    private static final int MAX_EDGE = 2400;

    private ImageView preview;
    private TextView info;
    private TextView saveRow;
    private TextView shareRow;
    private Bitmap source;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(IosUi.bgColor(this));
        w.setNavigationBarColor(IosUi.bgColor(this));
        setContentView(buildContent());
        refresh();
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

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView back = IosUi.text(this, "‹", 26f, IosUi.accentColor(this), false);
        back.setPadding(0, 0, IosUi.dp(this, 8), 0);
        back.setOnClickListener(v -> finish());
        titleRow.addView(back);
        titleRow.addView(IosUi.text(this, "图片水印", 28f, IosUi.labelColor(this), true));
        root.addView(titleRow);

        addHeader(root, "预览", 24);
        LinearLayout previewCard = IosUi.card(this);
        root.addView(previewCard);

        preview = new ImageView(this);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setBackgroundColor(IosUi.previewBgColor(this));
        int previewHeight = Math.min(300,
                Math.max(140, (int) (getResources().getConfiguration().screenHeightDp * 0.46f)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, IosUi.dp(this, previewHeight));
        lp.setMargins(IosUi.dp(this, 12), IosUi.dp(this, 12), IosUi.dp(this, 12), IosUi.dp(this, 12));
        previewCard.addView(preview, lp);

        info = IosUi.text(this, "", 12f, IosUi.secondaryColor(this), false);
        info.setPadding(IosUi.dp(this, 16), 0, IosUi.dp(this, 16), IosUi.dp(this, 12));
        previewCard.addView(info);

        addHeader(root, "操作", 24);
        LinearLayout card = IosUi.card(this);
        root.addView(card);

        LinearLayout pickRow = IosUi.row(this);
        TextView pick = IosUi.text(this, "选择图片", 15f, IosUi.accentColor(this), false);
        pickRow.addView(pick, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        pickRow.setOnClickListener(v -> pickImage());
        card.addView(pickRow);

        card.addView(IosUi.separator(this));

        LinearLayout saveWrap = IosUi.row(this);
        saveRow = IosUi.text(this, "保存到相册", 15f, IosUi.accentColor(this), false);
        saveWrap.addView(saveRow, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        saveWrap.setOnClickListener(v -> {
            Uri uri = applyToAlbum();
            if (uri != null) Toast.makeText(this, "已存到相册", Toast.LENGTH_SHORT).show();
        });
        card.addView(saveWrap);

        card.addView(IosUi.separator(this));

        LinearLayout shareWrap = IosUi.row(this);
        shareRow = IosUi.text(this, "分享", 15f, IosUi.accentColor(this), false);
        shareWrap.addView(shareRow, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        shareWrap.setOnClickListener(v -> {
            Uri uri = applyToAlbum();
            if (uri == null) return;
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("image/jpeg");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(send, "分享水印图片"));
        });
        card.addView(shareWrap);

        return scroll;
    }

    private void pickImage() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*");
        startActivityForResult(i, REQUEST_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK && resultCode == RESULT_OK && data != null && data.getData() != null) {
            load(data.getData());
        }
    }

    private void load(Uri uri) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            InputStream in = getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, bounds);
            if (in != null) in.close();

            int sample = 1;
            int longEdge = Math.max(bounds.outWidth, bounds.outHeight);
            while (longEdge / sample > MAX_EDGE) sample *= 2;

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            in = getContentResolver().openInputStream(uri);
            Bitmap bmp = BitmapFactory.decodeStream(in, null, opts);
            if (in != null) in.close();

            if (bmp == null) {
                Toast.makeText(this, "这张图读不出来", Toast.LENGTH_SHORT).show();
                return;
            }
            source = bmp;
            refresh();
        } catch (Exception e) {
            Toast.makeText(this, "打开图片失败", Toast.LENGTH_SHORT).show();
        }
    }

    private void refresh() {
        if (source == null) {
            preview.setImageDrawable(null);
            info.setText("还没选图片");
            saveRow.setTextColor(IosUi.secondaryColor(this));
            shareRow.setTextColor(IosUi.secondaryColor(this));
            return;
        }
        preview.setImageBitmap(withWatermark(source));
        info.setText(source.getWidth() + " × " + source.getHeight());
        saveRow.setTextColor(IosUi.accentColor(this));
        shareRow.setTextColor(IosUi.accentColor(this));
    }

    private Bitmap withWatermark(Bitmap src) {
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(out);
        String[] texts = WatermarkService.getTexts(this).toArray(new String[0]);
        float[] sizes = WatermarkService.getSizes(this, texts.length);
        WatermarkCanvas.draw(canvas, texts, sizes, getResources().getDisplayMetrics().density,
                WatermarkService.getSize(this), WatermarkService.getDensity(this),
                WatermarkService.getGap(this));
        return out;
    }

    private Uri applyToAlbum() {
        if (source == null) {
            Toast.makeText(this, "先选一张图片", Toast.LENGTH_SHORT).show();
            return null;
        }
        if (Build.VERSION.SDK_INT < 29
                && checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
            requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, 32);
            Toast.makeText(this, "允许存储权限后再存一次", Toast.LENGTH_SHORT).show();
            return null;
        }
        Bitmap out = withWatermark(source);
        String name = "watermark_" + System.currentTimeMillis() + ".jpg";
        try {
            OutputStream stream;
            Uri uri;
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            if (Build.VERSION.SDK_INT >= 29) {
                values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/屏幕水印");
                uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return null;
                stream = getContentResolver().openOutputStream(uri);
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_PICTURES), "屏幕水印");
                if (!dir.exists() && !dir.mkdirs()) return null;
                File f = new File(dir, name);
                stream = new FileOutputStream(f);
                android.media.MediaScannerConnection.scanFile(this,
                        new String[]{f.getAbsolutePath()}, new String[]{"image/jpeg"}, null);
                uri = Uri.fromFile(f);
            }
            out.compress(Bitmap.CompressFormat.JPEG, 95, stream);
            if (stream != null) stream.close();
            return uri;
        } catch (Exception e) {
            Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void addHeader(LinearLayout root, String text, int topDp) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, IosUi.dp(this, topDp), 0, IosUi.dp(this, 7));
        box.addView(IosUi.sectionHeader(this, text));
        root.addView(box);
    }
}
