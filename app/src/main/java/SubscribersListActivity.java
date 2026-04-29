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

public class SubscribersListActivity extends AppCompatActivity {

    private SubscriberAdapter adapter;
    private PhoneRepository repo;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Абоненти");
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        repo = new PhoneRepository(this);
        emptyText = findViewById(R.id.emptyText);

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubscriberAdapter();
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> startActivity(new Intent(this, SubscriberFormActivity.class)));

        repo.getAllSubscribers().observe(this, list -> {
            adapter.setData(list);
            emptyText.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    class SubscriberAdapter extends RecyclerView.Adapter<SubscriberAdapter.VH> {

        private List<Subscriber> list = new ArrayList<>();

        void setData(List<Subscriber> data) {
            list = data;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subscriber, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            Subscriber s = list.get(pos);
            h.phone.setText(s.phone);
            h.ipn.setText("ІПН: " + s.ipn);
            h.address.setText(s.address);

            h.itemView.setOnClickListener(v -> {
                Intent i = new Intent(SubscribersListActivity.this, SubscriberFormActivity.class);
                i.putExtra("id", s.id);
                startActivity(i);
            });

            h.itemView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(SubscribersListActivity.this)
                        .setTitle("Видалити абонента?")
                        .setMessage(s.phone)
                        .setPositiveButton("Видалити", (d, w) -> repo.deleteSubscriber(s, null))
                        .setNegativeButton("Скасувати", null)
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() { return list.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView phone, ipn, address;
            VH(@NonNull View v) {
                super(v);
                phone = v.findViewById(R.id.tvPhone);
                ipn = v.findViewById(R.id.tvIpn);
                address = v.findViewById(R.id.tvAddress);
            }
        }
    }
}
