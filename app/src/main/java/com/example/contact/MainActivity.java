package com.example.contact;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private TextView tvEmpty;
    private PersonAdapter adapter;

    // Reload list after AddContactActivity returns
    private final ActivityResultLauncher<Intent> addContactLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                loadData();   // just reload every time
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recycler = findViewById(R.id.recyclerPersons);
        tvEmpty = findViewById(R.id.tvEmpty);
        Button btnAdd = findViewById(R.id.btnAdd);

        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PersonAdapter(new java.util.ArrayList<>());
        recycler.setAdapter(adapter);

        btnAdd.setOnClickListener(v ->
                addContactLauncher.launch(new Intent(MainActivity.this, AddContactActivity.class))
        );

        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        DatabaseHelper db = new DatabaseHelper(this);
        List<Person> people = db.getAllPersons();

        if (people == null || people.isEmpty()) {
            recycler.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recycler.setVisibility(View.VISIBLE);
            adapter = new PersonAdapter(people);
            recycler.setAdapter(adapter);
        }
    }
}
