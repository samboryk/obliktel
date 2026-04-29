package com.phone.app;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class SubscriberFormActivity extends AppCompatActivity {

    private TextInputEditText etPhone, etIpn, etAddress;
    private PhoneRepository repo;
    private long editId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscriber_form);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        repo = new PhoneRepository(this);
        etPhone = findViewById(R.id.etPhone);
        etIpn = findViewById(R.id.etIpn);
        etAddress = findViewById(R.id.etAddress);

        editId = getIntent().getLongExtra("id", -1);

        if (editId != -1) {
            toolbar.setTitle("Редагувати абонента");
            repo.getSubscriberById(editId, s -> runOnUiThread(() -> {
                if (s == null) return;
                etPhone.setText(s.phone);
                etIpn.setText(s.ipn);
                etAddress.setText(s.address);
            }));
        } else {
            toolbar.setTitle("Новий абонент");
        }

        MaterialButton btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String phone = etPhone.getText().toString().trim();
        String ipn = etIpn.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (phone.isEmpty()) {
            Toast.makeText(this, "Введіть номер телефону", Toast.LENGTH_SHORT).show();
            return;
        }

        if (editId != -1) {
            Subscriber s = new Subscriber(phone, ipn, address);
            s.id = editId;
            repo.updateSubscriber(s, () -> runOnUiThread(() -> { Toast.makeText(this, "Збережено", Toast.LENGTH_SHORT).show(); finish(); }));
        } else {
            repo.insertSubscriber(new Subscriber(phone, ipn, address), () -> runOnUiThread(() -> { Toast.makeText(this, "Додано", Toast.LENGTH_SHORT).show(); finish(); }));
        }
    }
}
