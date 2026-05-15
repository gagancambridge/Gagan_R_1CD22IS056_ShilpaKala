package com.shilpakala.app.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.shilpakala.app.R;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GalleryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        recyclerView = findViewById(R.id.rv_gallery);
        tvEmpty = findViewById(R.id.tv_empty);
        ImageButton btnBack = findViewById(R.id.btn_back_gallery);

        btnBack.setOnClickListener(v -> finish());
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        loadGallery();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGallery();
    }

    private void loadGallery() {
        File dir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "ShilpaKala");
        List<File> photos = new ArrayList<>();

        if (dir.exists()) {
            File[] files = dir.listFiles(file -> file.getName().endsWith(".jpg"));
            if (files != null && files.length > 0) {
                Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
                photos.addAll(Arrays.asList(files));
            }
        }

        if (photos.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            recyclerView.setAdapter(new GalleryAdapter(photos));
        }
    }

    class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.ViewHolder> {
        private final List<File> files;

        GalleryAdapter(List<File> files) {
            this.files = files;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gallery, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            File file = files.get(position);
            Glide.with(GalleryActivity.this)
                .load(file)
                .centerCrop()
                .into(holder.imageView);

            holder.itemView.setOnClickListener(v -> {
                Uri fileUri = androidx.core.content.FileProvider.getUriForFile(
                    GalleryActivity.this,
                    GalleryActivity.this.getApplicationContext().getPackageName() + ".fileprovider",
                    file);
                Intent intent = new Intent(GalleryActivity.this, BrandingActivity.class);
                intent.putExtra("image_uri", fileUri.toString());
                startActivity(intent);
            });

            holder.itemView.setOnLongClickListener(v -> {
                Uri fileUri = androidx.core.content.FileProvider.getUriForFile(
                    GalleryActivity.this,
                    GalleryActivity.this.getApplicationContext().getPackageName() + ".fileprovider",
                    file);
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("image/jpeg");
                shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(shareIntent, "Share branded photo"));
                return true;
            });
        }

        @Override
        public int getItemCount() { return files.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;
            ViewHolder(View v) {
                super(v);
                imageView = v.findViewById(R.id.iv_gallery_item);
            }
        }
    }
}
