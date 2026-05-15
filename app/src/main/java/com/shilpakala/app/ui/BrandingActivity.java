package com.shilpakala.app.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import com.shilpakala.app.R;
import com.shilpakala.app.utils.SharedPrefManager;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BrandingActivity extends AppCompatActivity {

    private ImageView ivPreview;
    private EditText etProductName, etPrice;
    private Spinner spinnerWoodType, spinnerBackground;
    private Bitmap originalBitmap;
    private Bitmap brandedBitmap;
    private String imageUri;
    private SharedPrefManager prefs;

    private static final String[] WOOD_TYPES = {
        "Rosewood (ಶೀಶಂ)", "Sandalwood (ಶ್ರೀಗಂಧ)", "Teak (ತೇಗ)",
        "Neem (ಬೇವು)", "Coconut Wood", "Bamboo"
    };

    private static final String[] BACKGROUND_STYLES = {
        "Heritage Cream", "Royal Dark", "Nature Green", "Earthy Brown", "None (Keep Original)"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_branding);

        prefs = new SharedPrefManager(this);
        imageUri = getIntent().getStringExtra("image_uri");

        ivPreview = findViewById(R.id.iv_branding_preview);
        etProductName = findViewById(R.id.et_product_name);
        etPrice = findViewById(R.id.et_price);
        spinnerWoodType = findViewById(R.id.spinner_wood_type);
        spinnerBackground = findViewById(R.id.spinner_background);
        Button btnApplyBranding = findViewById(R.id.btn_apply_branding);
        Button btnSaveShare = findViewById(R.id.btn_save_share);
        Button btnBack = findViewById(R.id.btn_back_branding);

        // Populate spinners
        ArrayAdapter<String> woodAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item, WOOD_TYPES);
        spinnerWoodType.setAdapter(woodAdapter);

        ArrayAdapter<String> bgAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item, BACKGROUND_STYLES);
        spinnerBackground.setAdapter(bgAdapter);

        // Pre-fill artisan name if known
        String artisanName = prefs.getArtisanName();

        loadImage();

        btnApplyBranding.setOnClickListener(v -> applyBranding());
        btnSaveShare.setOnClickListener(v -> saveAndShare());
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadImage() {
        try {
            if (imageUri != null && !imageUri.isEmpty()) {
                Uri uri = Uri.parse(imageUri);
                InputStream inputStream = getContentResolver().openInputStream(uri);
                originalBitmap = BitmapFactory.decodeStream(inputStream);
                if (inputStream != null) inputStream.close();
            }
            if (originalBitmap != null) {
                ivPreview.setImageBitmap(originalBitmap);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Could not load image", Toast.LENGTH_SHORT).show();
        }
    }

    private void applyBranding() {
        if (originalBitmap == null) {
            Toast.makeText(this, "No image loaded", Toast.LENGTH_SHORT).show();
            return;
        }

        String productName = etProductName.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String woodType = spinnerWoodType.getSelectedItem().toString();
        int bgStyle = spinnerBackground.getSelectedItemPosition();
        String artisanName = prefs.getArtisanName();

        if (productName.isEmpty()) {
            etProductName.setError("Enter product name");
            return;
        }

        // Create mutable copy
        Bitmap result = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(result);

        int W = result.getWidth();
        int H = result.getHeight();

        // === BACKGROUND STYLE ===
        if (bgStyle != 4) { // Not "Keep Original"
            applyBackgroundStyle(canvas, W, H, bgStyle);
            // Re-draw original image centered (smaller) over new background
            int margin = (int)(W * 0.08f);
            int imgW = W - margin * 2;
            int imgH = (int)(H * 0.65f);
            Bitmap scaledOriginal = Bitmap.createScaledBitmap(originalBitmap, imgW, imgH, true);
            canvas.drawBitmap(scaledOriginal, margin, margin, null);
        }

        // === HERITAGE LABEL (top banner) ===
        drawHeritageBanner(canvas, W, H, artisanName);

        // === PRICE TAG ===
        if (!price.isEmpty()) {
            drawPriceTag(canvas, W, H, productName, price, woodType);
        } else {
            drawProductInfo(canvas, W, H, productName, woodType);
        }

        // === HANDMADE IN KARNATAKA LOGO ===
        drawHandmadeLabel(canvas, W, H);

        brandedBitmap = result;
        ivPreview.setImageBitmap(brandedBitmap);
        Toast.makeText(this, "✅ Branding applied!", Toast.LENGTH_SHORT).show();

        // Enable save button
        findViewById(R.id.btn_save_share).setEnabled(true);
    }

    private void applyBackgroundStyle(Canvas canvas, int W, int H, int style) {
        Paint bgPaint = new Paint();
        int[] colors;
        switch (style) {
            case 0: // Heritage Cream
                colors = new int[]{0xFFFFF8E7, 0xFFEDD9A3};
                break;
            case 1: // Royal Dark
                colors = new int[]{0xFF1A0A2E, 0xFF2D1B4E};
                break;
            case 2: // Nature Green
                colors = new int[]{0xFF1B4332, 0xFF40916C};
                break;
            default: // Earthy Brown
                colors = new int[]{0xFF3E1F0D, 0xFF6B3A2A};
        }
        LinearGradient gradient = new LinearGradient(0, 0, 0, H,
            colors[0], colors[1], Shader.TileMode.CLAMP);
        bgPaint.setShader(gradient);
        canvas.drawRect(0, 0, W, H, bgPaint);
    }

    private void drawHeritageBanner(Canvas canvas, int W, int H, String artisanName) {
        // Banner background
        Paint bannerPaint = new Paint();
        bannerPaint.setColor(Color.argb(200, 139, 69, 19)); // Saddle brown
        float bannerH = H * 0.09f;
        canvas.drawRect(0, 0, W, bannerH, bannerPaint);

        // Logo text
        Paint logoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        logoPaint.setColor(Color.parseColor("#FFD700")); // Gold
        logoPaint.setTextSize(W * 0.045f);
        logoPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        logoPaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("🏺 SHILPA-KALA", W * 0.03f, bannerH * 0.72f, logoPaint);

        // Artisan name on right
        if (artisanName != null && !artisanName.isEmpty()) {
            Paint namePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            namePaint.setColor(Color.WHITE);
            namePaint.setTextSize(W * 0.032f);
            namePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.ITALIC));
            namePaint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText("by " + artisanName, W * 0.97f, bannerH * 0.72f, namePaint);
        }
    }

    private void drawPriceTag(Canvas canvas, int W, int H, String productName,
                               String price, String woodType) {
        float tagTop = H * 0.76f;
        float tagH = H * 0.22f;

        // Tag background
        Paint tagBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        tagBg.setColor(Color.argb(230, 30, 15, 5));
        RectF tagRect = new RectF(0, tagTop, W, tagTop + tagH);
        canvas.drawRoundRect(tagRect, 20, 20, tagBg);

        // Gold separator line
        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#FFD700"));
        linePaint.setStrokeWidth(3f);
        canvas.drawLine(W * 0.05f, tagTop + 2, W * 0.95f, tagTop + 2, linePaint);

        // Product Name
        Paint namePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        namePaint.setColor(Color.parseColor("#FFD700"));
        namePaint.setTextSize(W * 0.055f);
        namePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        namePaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(productName, W * 0.05f, tagTop + tagH * 0.3f, namePaint);

        // Wood Type
        Paint woodPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        woodPaint.setColor(Color.parseColor("#D4C5A9"));
        woodPaint.setTextSize(W * 0.033f);
        woodPaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(woodType, W * 0.05f, tagTop + tagH * 0.58f, woodPaint);

        // Price - large on right
        Paint pricePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pricePaint.setColor(Color.WHITE);
        pricePaint.setTextSize(W * 0.072f);
        pricePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        pricePaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("₹ " + price, W * 0.95f, tagTop + tagH * 0.55f, pricePaint);

        // "Handcrafted" label
        Paint craftPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        craftPaint.setColor(Color.parseColor("#A0A0A0"));
        craftPaint.setTextSize(W * 0.028f);
        craftPaint.setTextAlign(Paint.Align.LEFT);
        craftPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.ITALIC));
        canvas.drawText("✋ Handcrafted with pride", W * 0.05f, tagTop + tagH * 0.85f, craftPaint);
    }

    private void drawProductInfo(Canvas canvas, int W, int H, String productName, String woodType) {
        float tagTop = H * 0.80f;
        float tagH = H * 0.18f;

        Paint tagBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        tagBg.setColor(Color.argb(210, 30, 15, 5));
        RectF tagRect = new RectF(0, tagTop, W, tagTop + tagH);
        canvas.drawRoundRect(tagRect, 20, 20, tagBg);

        Paint namePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        namePaint.setColor(Color.parseColor("#FFD700"));
        namePaint.setTextSize(W * 0.055f);
        namePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        namePaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(productName, W / 2f, tagTop + tagH * 0.45f, namePaint);

        Paint woodPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        woodPaint.setColor(Color.parseColor("#D4C5A9"));
        woodPaint.setTextSize(W * 0.033f);
        woodPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(woodType, W / 2f, tagTop + tagH * 0.78f, woodPaint);
    }

    private void drawHandmadeLabel(Canvas canvas, int W, int H) {
        // Small label at bottom right corner
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(Color.argb(200, 139, 69, 19));
        float labelW = W * 0.48f;
        float labelH = H * 0.055f;
        float labelX = W - labelW - W * 0.02f;
        float labelY = H * 0.73f;
        RectF labelRect = new RectF(labelX, labelY, labelX + labelW, labelY + labelH);
        canvas.drawRoundRect(labelRect, 15, 15, bgPaint);

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(W * 0.028f);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("🇮🇳 Handmade in Karnataka", labelX + labelW / 2, labelY + labelH * 0.72f, textPaint);
    }

    private void saveAndShare() {
        if (brandedBitmap == null) {
            Toast.makeText(this, "Apply branding first!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File dir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "ShilpaKala");
            if (!dir.exists()) dir.mkdirs();

            String fileName = "SK_Branded_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg";
            File outFile = new File(dir, fileName);

            FileOutputStream fos = new FileOutputStream(outFile);
            brandedBitmap.compress(Bitmap.CompressFormat.JPEG, 95, fos);
            fos.flush();
            fos.close();

            Uri fileUri = FileProvider.getUriForFile(this,
                getApplicationContext().getPackageName() + ".fileprovider", outFile);

            // Share intent
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/jpeg");
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.putExtra(Intent.EXTRA_TEXT, "🏺 Check out my handcrafted product! Made with pride in Karnataka. #ShilpaKala #MadeInIndia #HandmadeKarnataka");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(shareIntent, "Share your product photo"));

            Toast.makeText(this, "✅ Saved to ShilpaKala folder!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
