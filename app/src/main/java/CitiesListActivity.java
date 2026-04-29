package com.phone.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CitiesListActivity extends AppCompatActivity {

    private CityAdapter adapter;
    private PhoneRepository repo;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Міста");
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        repo = new PhoneRepository(this);
        emptyText = findViewById(R.id.emptyText);

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CityAdapter();
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> startActivity(new Intent(this, CityFormActivity.class)));

        repo.getAllCities().observe(this, list -> {
            adapter.setData(list);
            emptyText.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    class CityAdapter extends RecyclerView.Adapter<CityAdapter.VH> {

        private List<City> list = new ArrayList<>();

        void setData(List<City> data) {
            list = data;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_city, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            City c = list.get(pos);
            h.name.setText(c.name);
            h.dayRate.setText(String.format(Locale.getDefault(), "День: %.2f грн/хв", c.dayRate));
            h.nightRate.setText(String.format(Locale.getDefault(), "Ніч: %.2f грн/хв", c.nightRate));

            h.itemView.setOnClickListener(v -> {
                Intent i = new Intent(CitiesListActivity.this, CityFormActivity.class);
                i.putExtra("id", c.id);
                startActivity(i);
            });

            h.itemView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(CitiesListActivity.this)
                        .setTitle("Видалити місто?")
                        .setMessage(c.name)
                        .setPositiveButton("Видалити", (d, w) -> repo.deleteCity(c, null))
                        .setNegativeButton("Скасувати", null)
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView name, dayRate, nightRate;
            VH(@NonNull View v) {
                super(v);
                name = v.findViewById(R.id.tvName);
                dayRate = v.findViewById(R.id.tvDayRate);
                nightRate = v.findViewById(R.id.tvNightRate);
            }
        }
    }
}
