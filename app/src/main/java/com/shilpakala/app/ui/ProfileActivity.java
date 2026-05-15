package com.shilpakala.app.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.shilpakala.app.R;
import com.shilpakala.app.utils.SharedPrefManager;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etPhone, etVillage;
    private Spinner spinnerCraft, spinnerDistrict;
    private SharedPrefManager prefs;

    private static final String[] CRAFTS = {
        "Wood Carving (ಮರದ ಕೆತ್ತನೆ)", "Gombe Making (ಗೊಂಬೆ)", "Lacquerware",
        "Inlay Work", "Sandalwood Art", "Bamboo Craft", "Other"
    };

    private static final String[] DISTRICTS = {
        "Channapatna", "Kinnala (Koppal)", "Mysuru", "Hassan", "Belagavi",
        "Dharwad", "Tumakuru", "Bengaluru Rural", "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = new SharedPrefManager(this);

        etName = findViewById(R.id.et_artisan_name);
        etPhone = findViewById(R.id.et_artisan_phone);
        etVillage = findViewById(R.id.et_artisan_village);
        spinnerCraft = findViewById(R.id.spinner_craft_type);
        spinnerDistrict = findViewById(R.id.spinner_district);
        Button btnSave = findViewById(R.id.btn_save_profile);
        ImageButton btnBack = findViewById(R.id.btn_back_profile);

        ArrayAdapter<String> craftAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item, CRAFTS);
        spinnerCraft.setAdapter(craftAdapter);

        ArrayAdapter<String> districtAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item, DISTRICTS);
        spinnerDistrict.setAdapter(districtAdapter);

        // Load existing
        etName.setText(prefs.getArtisanName());
        etPhone.setText(prefs.getString("phone", ""));
        etVillage.setText(prefs.getString("village", ""));

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String village = etVillage.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Please enter your name");
                return;
            }

            prefs.setArtisanName(name);
            prefs.setString("phone", phone);
            prefs.setString("village", village);
            prefs.setString("craft", spinnerCraft.getSelectedItem().toString());
            prefs.setString("district", spinnerDistrict.getSelectedItem().toString());

            Toast.makeText(this, "✅ Profile saved! Welcome, " + name, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
