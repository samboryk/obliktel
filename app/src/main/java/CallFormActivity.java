package com.phone.app;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class CallFormActivity extends AppCompatActivity {

    private AutoCompleteTextView spinnerSubscriber, spinnerCity, spinnerTimeOfDay;
    private TextInputEditText etDate, etMinutes;
    private PhoneRepository repo;
    private long editId = -1;

    private List<Subscriber> subscribers = new ArrayList<>();
    private List<City> cities = new ArrayList<>();
    private int selSub = -1, selCity = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call_form);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        repo = new PhoneRepository(this);
        spinnerSubscriber = findViewById(R.id.spinnerSubscriber);
        spinnerCity = findViewById(R.id.spinnerCity);
        spinnerTimeOfDay = findViewById(R.id.spinnerTimeOfDay);
        etDate = findViewById(R.id.etDate);
        etMinutes = findViewById(R.id.etMinutes);

        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line,
                new String[]{Call.DAY, Call.NIGHT});
        spinnerTimeOfDay.setAdapter(timeAdapter);

        editId = getIntent().getLongExtra("id", -1);
        toolbar.setTitle(editId != -1 ? "Редагувати переговори" : "Новий запис");

        loadData();

        MaterialButton btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> save());
    }

    private void loadData() {
        repo.getAllSubscribersSync(list -> {
            subscribers = list;
            List<String> names = new ArrayList<>();
            for (Subscriber s : list) names.add(s.phone);
            runOnUiThread(() -> {
                ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
                spinnerSubscriber.setAdapter(a);
                spinnerSubscriber.setOnItemClickListener((p, v, pos, id) -> selSub = pos);
            });
        });

        repo.getAllCitiesSync(list -> {
            cities = list;
            List<String> names = new ArrayList<>();
            for (City c : list) names.add(c.name);
            runOnUiThread(() -> {
                ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
                spinnerCity.setAdapter(a);
                spinnerCity.setOnItemClickListener((p, v, pos, id) -> selCity = pos);
            });
        });

        if (editId != -1) {
            repo.getCallWithDetailsById(editId, cd -> runOnUiThread(() -> {
                if (cd == null) return;
                etDate.setText(cd.call.date);
                etMinutes.setText(String.valueOf(cd.call.minutes));
                spinnerTimeOfDay.setText(cd.call.timeOfDay, false);

                for (int i = 0; i < subscribers.size(); i++) {
                    if (subscribers.get(i).id == cd.call.subscriberId) {
                        selSub = i;
                        spinnerSubscriber.setText(subscribers.get(i).phone, false);
                        break;
                    }
                }
                for (int i = 0; i < cities.size(); i++) {
                    if (cities.get(i).id == cd.call.cityId) {
                        selCity = i;
                        spinnerCity.setText(cities.get(i).name, false);
                        break;
                    }
                }
            }));
        }
    }

    private void save() {
        String date = etDate.getText().toString().trim();
        String minStr = etMinutes.getText().toString().trim();
        String timeOfDay = spinnerTimeOfDay.getText().toString().trim();

        if (selSub < 0) { Toast.makeText(this, "Оберіть абонента", Toast.LENGTH_SHORT).show(); return; }
        if (selCity < 0) { Toast.makeText(this, "Оберіть місто", Toast.LENGTH_SHORT).show(); return; }
        if (date.isEmpty()) { Toast.makeText(this, "Вкажіть дату", Toast.LENGTH_SHORT).show(); return; }
        if (minStr.isEmpty()) { Toast.makeText(this, "Вкажіть тривалість", Toast.LENGTH_SHORT).show(); return; }
        if (timeOfDay.isEmpty()) { Toast.makeText(this, "Оберіть час доби", Toast.LENGTH_SHORT).show(); return; }

        int minutes;
        try {
            minutes = Integer.parseInt(minStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Невірна тривалість", Toast.LENGTH_SHORT).show();
            return;
        }

        long subId = subscribers.get(selSub).id;
        long cityId = cities.get(selCity).id;

        if (editId != -1) {
            Call c = new Call(subId, cityId, date, minutes, timeOfDay);
            c.id = editId;
            repo.updateCall(c, () -> runOnUiThread(() -> { Toast.makeText(this, "Збережено", Toast.LENGTH_SHORT).show(); finish(); }));
        } else {
            repo.insertCall(new Call(subId, cityId, date, minutes, timeOfDay), () -> runOnUiThread(() -> { Toast.makeText(this, "Додано", Toast.LENGTH_SHORT).show(); finish(); }));
        }
    }
}
