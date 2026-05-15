package com.shilpakala.app.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.common.util.concurrent.ListenableFuture;
import com.shilpakala.app.R;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CameraActivity extends AppCompatActivity {

    private static final String TAG = "ShilpaKala_Camera";
    private PreviewView previewView;
    private ImageCapture imageCapture;
    private int currentGuideIndex = 0;
    private TextView tvGuide;

    private final String[] GUIDE_TIPS = {
        "📦 Place your product in the center box",
        "💡 Find good natural light — near a window works best",
        "📐 Keep the product straight and fully visible",
        "🤚 Hold steady — don't shake the phone!",
        "✅ Ready! Tap the shutter button to capture"
    };

    private final ActivityResultLauncher<String> permissionLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission required", Toast.LENGTH_LONG).show();
                finish();
            }
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        previewView = findViewById(R.id.preview_view);
        tvGuide = findViewById(R.id.tv_guide_tip);
        ImageButton btnCapture = findViewById(R.id.btn_capture);
        ImageButton btnBack = findViewById(R.id.btn_back);
        ImageButton btnNextTip = findViewById(R.id.btn_next_tip);

        tvGuide.setText(GUIDE_TIPS[currentGuideIndex]);

        btnBack.setOnClickListener(v -> finish());

        btnNextTip.setOnClickListener(v -> {
            currentGuideIndex = (currentGuideIndex + 1) % GUIDE_TIPS.length;
            tvGuide.setText(GUIDE_TIPS[currentGuideIndex]);
        });

        btnCapture.setOnClickListener(v -> capturePhoto());

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
            ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .build();

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                );
            } catch (Exception e) {
                Log.e(TAG, "Camera start failed: " + e.getMessage());
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void capturePhoto() {
        if (imageCapture == null) {
            Toast.makeText(this, "Camera not ready", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save to app's external files dir — same location GalleryActivity reads from
        File dir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "ShilpaKala");
        if (!dir.exists()) dir.mkdirs();

        String fileName = "ShilpaKala_" +
            new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".jpg";
        File photoFile = new File(dir, fileName);

        ImageCapture.OutputFileOptions outputOptions =
            new ImageCapture.OutputFileOptions.Builder(photoFile).build();

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            new ImageCapture.OnImageSavedCallback() {
                @Override
                public void onImageSaved(@NonNull ImageCapture.OutputFileResults results) {
                    Uri photoUri = FileProvider.getUriForFile(
                        CameraActivity.this,
                        getApplicationContext().getPackageName() + ".fileprovider",
                        photoFile
                    );
                    Toast.makeText(CameraActivity.this, "📸 Photo captured!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(CameraActivity.this, BrandingActivity.class);
                    intent.putExtra("image_uri", photoUri.toString());
                    startActivity(intent);
                }

                @Override
                public void onError(@NonNull ImageCaptureException e) {
                    Log.e(TAG, "Capture failed: " + e.getMessage());
                    Toast.makeText(CameraActivity.this,
                        "Capture failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        );
    }
}
