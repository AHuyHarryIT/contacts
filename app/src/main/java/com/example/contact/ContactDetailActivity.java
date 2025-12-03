package com.example.contact;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class ContactDetailActivity extends AppCompatActivity {

    // Launcher for update activity
    private final ActivityResultLauncher<Intent> updateContactLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    // Update was successful, return to MainActivity
                    finish();
                }
            });
    private long id;
    private String avatarUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_detail);

        TextView tvName = findViewById(R.id.tvName);
        TextView tvDob = findViewById(R.id.tvDob);
        TextView tvEmail = findViewById(R.id.tvEmail);
        ImageView ivAvatar = findViewById(R.id.ivAvatar);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnBack = findViewById(R.id.btnBack);

        Intent i = getIntent();
        id = i.getLongExtra("id", -1);
        String name = i.getStringExtra("name");
        String dob = i.getStringExtra("dob");
        String email = i.getStringExtra("email");
        avatarUri = i.getStringExtra("avatar");

        // Show data
        tvName.setText(name);
        tvDob.setText(dob);
        tvEmail.setText(email);

        if (avatarUri != null && !avatarUri.isEmpty()) {
            ivAvatar.setImageURI(Uri.parse(avatarUri));
        } else {
            ivAvatar.setImageResource(R.drawable.ic_launcher_foreground);
        }

        // Update
        btnUpdate.setOnClickListener(v -> {
            Intent u = new Intent(ContactDetailActivity.this, AddContactActivity.class);
            u.putExtra("mode", "update");
            u.putExtra("id", id);
            u.putExtra("name", name);
            u.putExtra("dob", dob);
            u.putExtra("email", email);
            u.putExtra("avatar", avatarUri);
            updateContactLauncher.launch(u);
        });

        // Delete
        btnDelete.setOnClickListener(v -> {
            // Show confirmation dialog before deleting
            new AlertDialog.Builder(this)
                    .setTitle("Delete Contact")
                    .setMessage("Are you sure you want to delete this contact?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        DatabaseHelper db = new DatabaseHelper(this);
                        db.deleteContact(id);
                        finish(); // Return to main list
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Back to list of contacts
        btnBack.setOnClickListener(v -> finish());
    }
}
