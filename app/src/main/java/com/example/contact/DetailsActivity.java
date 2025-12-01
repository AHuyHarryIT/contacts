package com.example.contact;


import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DetailsActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private ProgressBar progress;
    private TextView tvEmpty;
    private PersonAdapter adapter;

    private Button btnBack;

    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);


        recycler = findViewById(R.id.recyclerPersons);
        progress = findViewById(R.id.progress);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnBack = findViewById(R.id.btnBack);

        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PersonAdapter(new java.util.ArrayList<>());
        recycler.setAdapter(adapter);
        btnBack.setOnClickListener(v -> finish());



        loadData(); // <- show spinner, fetch, bind
    }

    private void loadData() {
        showLoading(true);
        io.execute(() -> {
            // Simulate I/O: query DB off the main thread
            DatabaseHelper db = new DatabaseHelper(DetailsActivity.this);
            final List<Person> people = db.getAllPersons();

            runOnUiThread(() -> {
                showLoading(false);
                if (people == null || people.isEmpty()) {
                    recycler.setVisibility(View.GONE);
                    tvEmpty.setVisibility(View.VISIBLE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    recycler.setVisibility(View.VISIBLE);
                    // Replace adapter data
                    adapter = new PersonAdapter(people);
                    recycler.setAdapter(adapter);
                }
            });
        });
    }

    private void showLoading(boolean show) {
        progress.setVisibility(show ? View.VISIBLE : View.GONE);
        // While loading, hide content/empty
        if (show) {
            recycler.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdownNow();
    }
}