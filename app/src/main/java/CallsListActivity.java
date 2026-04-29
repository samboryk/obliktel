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

public class CallsListActivity extends AppCompatActivity {

    private CallAdapter adapter;
    private PhoneRepository repo;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Переговори");
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        repo = new PhoneRepository(this);
        emptyText = findViewById(R.id.emptyText);

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CallAdapter();
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> startActivity(new Intent(this, CallFormActivity.class)));

        repo.getAllCallsWithDetails().observe(this, list -> {
            adapter.setData(list);
            emptyText.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    class CallAdapter extends RecyclerView.Adapter<CallAdapter.VH> {

        private List<CallWithDetails> list = new ArrayList<>();

        void setData(List<CallWithDetails> data) {
            list = data;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_call, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            CallWithDetails cd = list.get(pos);

            String phone = cd.subscriber != null ? cd.subscriber.phone : "—";
            String city = cd.city != null ? cd.city.name : "—";
            double rate = cd.city != null
                    ? (Call.DAY.equals(cd.call.timeOfDay) ? cd.city.dayRate : cd.city.nightRate)
                    : 0;
            double cost = cd.call.minutes * rate;

            h.phone.setText(phone);
            h.city.setText(city);
            h.date.setText(cd.call.date);
            h.minutes.setText(cd.call.minutes + " хв · " + cd.call.timeOfDay);
            h.cost.setText(String.format(Locale.getDefault(), "%.2f грн", cost));

            h.itemView.setOnClickListener(v -> {
                Intent i = new Intent(CallsListActivity.this, CallFormActivity.class);
                i.putExtra("id", cd.call.id);
                startActivity(i);
            });

            h.itemView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(CallsListActivity.this)
                        .setTitle("Видалити переговори?")
                        .setMessage(phone + " → " + city)
                        .setPositiveButton("Видалити", (d, w) -> repo.deleteCall(cd.call, null))
                        .setNegativeButton("Скасувати", null)
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView phone, city, date, minutes, cost;
            VH(@NonNull View v) {
                super(v);
                phone = v.findViewById(R.id.tvPhone);
                city = v.findViewById(R.id.tvCity);
                date = v.findViewById(R.id.tvDate);
                minutes = v.findViewById(R.id.tvMinutes);
                cost = v.findViewById(R.id.tvCost);
            }
        }
    }
}
