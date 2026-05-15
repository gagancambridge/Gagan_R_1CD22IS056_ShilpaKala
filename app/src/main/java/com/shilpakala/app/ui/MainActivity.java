package com.shilpakala.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.shilpakala.app.R;
import com.shilpakala.app.utils.SharedPrefManager;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPrefManager prefs = new SharedPrefManager(this);
        TextView tvWelcome = findViewById(R.id.tv_welcome);
        String artisanName = prefs.getArtisanName();
        if (!artisanName.isEmpty()) {
            tvWelcome.setText("ನಮಸ್ಕಾರ, " + artisanName + "!");
        } else {
            tvWelcome.setText("ನಮಸ್ಕಾರ! Welcome to Shilpa-Kala");
        }

        CardView cardCapture = findViewById(R.id.card_capture);
        CardView cardGallery = findViewById(R.id.card_gallery);
        CardView cardProfile = findViewById(R.id.card_profile);

        cardCapture.setOnClickListener(v ->
            startActivity(new Intent(MainActivity.this, CameraActivity.class)));

        cardGallery.setOnClickListener(v ->
            startActivity(new Intent(MainActivity.this, GalleryActivity.class)));

        cardProfile.setOnClickListener(v ->
            startActivity(new Intent(MainActivity.this, ProfileActivity.class)));
    }
}
