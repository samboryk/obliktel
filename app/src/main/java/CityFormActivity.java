package com.phone.app;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class CityFormActivity extends AppCompatActivity {

    private TextInputEditText etName, etDayRate, etNightRate;
    private PhoneRepository repo;
    private long editId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_city_form);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        repo = new PhoneRepository(this);
        etName = findViewById(R.id.etName);
        etDayRate = findViewById(R.id.etDayRate);
        etNightRate = findViewById(R.id.etNightRate);

        editId = getIntent().getLongExtra("id", -1);

        if (editId != -1) {
            toolbar.setTitle("Редагувати місто");
            repo.getCityById(editId, c -> runOnUiThread(() -> {
                if (c == null) return;
                etName.setText(c.name);
                etDayRate.setText(String.valueOf(c.dayRate));
                etNightRate.setText(String.valueOf(c.nightRate));
            }));
        } else {
            toolbar.setTitle("Нове місто");
        }

        MaterialButton btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String dayStr = etDayRate.getText().toString().trim();
        String nightStr = etNightRate.getText().toString().trim();

        if (name.isEmpty() || dayStr.isEmpty() || nightStr.isEmpty()) {
            Toast.makeText(this, "Заповніть усі поля", Toast.LENGTH_SHORT).show();
            return;
        }

        double day, night;
        try {
            day = Double.parseDouble(dayStr);
            night = Double.parseDouble(nightStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Невірний тариф", Toast.LENGTH_SHORT).show();
            return;
        }

        if (editId != -1) {
            City c = new City(name, day, night);
            c.id = editId;
            repo.updateCity(c, () -> runOnUiThread(() -> { Toast.makeText(this, "Збережено", Toast.LENGTH_SHORT).show(); finish(); }));
        } else {
            repo.insertCity(new City(name, day, night), () -> runOnUiThread(() -> { Toast.makeText(this, "Додано", Toast.LENGTH_SHORT).show(); finish(); }));
        }
    }
}
