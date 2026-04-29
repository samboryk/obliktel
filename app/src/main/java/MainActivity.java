package com.phone.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.appbar.MaterialToolbar;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        CardView cardSubscribers = findViewById(R.id.cardSubscribers);
        CardView cardCities = findViewById(R.id.cardCities);
        CardView cardCalls = findViewById(R.id.cardCalls);

        cardSubscribers.setOnClickListener(v -> startActivity(new Intent(this, SubscribersListActivity.class)));
        cardCities.setOnClickListener(v -> startActivity(new Intent(this, CitiesListActivity.class)));
        cardCalls.setOnClickListener(v -> startActivity(new Intent(this, CallsListActivity.class)));
    }
}
