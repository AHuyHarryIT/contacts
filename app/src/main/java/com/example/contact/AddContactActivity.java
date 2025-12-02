package com.example.contact;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Calendar;

public class AddContactActivity extends AppCompatActivity {

    private EditText etName, etDob, etEmail;
    private ImageView ivPreview;
    private DatabaseHelper db;

    private String selectedAvatarUri;

    // Pick image from gallery
    private final ActivityResultLauncher<Intent> pickMediaImagesLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        selectedAvatarUri = uri.toString();
                        ivPreview.setImageURI(uri);
                    }
                }
            });

    // Request READ_EXTERNAL_STORAGE
    private ActivityResultLauncher<String> requestReadImagesPerm;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contact);

        db = new DatabaseHelper(this);

        etName = findViewById(R.id.etName);
        etDob = findViewById(R.id.etDob);
        etEmail = findViewById(R.id.etEmail);
        ivPreview = findViewById(R.id.ivPreview);
        Button btnUploadAvatar = findViewById(R.id.btnUploadAvatar);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);

        // DOB uses DatePicker
        etDob.setOnClickListener(v -> showDatePicker());

        // Permission launcher
        requestReadImagesPerm = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        openMediaImagesPicker();
                    } else {
                        toast(getString(R.string.perm_storage_denied));
                    }
                }
        );

        // Pick avatar from gallery
        btnUploadAvatar.setOnClickListener(v -> ensureReadImagesPermThenPick());

        // Save contact
        btnSave.setOnClickListener(v -> savePerson());

        // Cancel and go back
        btnCancel.setOnClickListener(v -> finish());

        // Back arrow in toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.add_contact);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void showDatePicker() {
        final Calendar cal = Calendar.getInstance();

        int y = cal.get(Calendar.YEAR);
        int m = cal.get(Calendar.MONTH);
        int d = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dlg = new DatePickerDialog(this, (view, yy, mm, dd) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(yy, mm, dd);
            etDob.setText(yy + "-" + (mm + 1) + "-" + dd);
        }, y, m, d);

        dlg.getDatePicker().setMaxDate(System.currentTimeMillis());
        dlg.show();
    }

    private void savePerson() {
        String name = etName.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        // Validation
        if (name.isEmpty()) {
            etName.setError(getString(R.string.required));
            etName.requestFocus();
            return;
        }
        if (dob.isEmpty()) {
            etDob.setError(getString(R.string.required));
            etDob.requestFocus();
            return;
        }
        if (!isValidEmail(email)) {
            etEmail.setError(getString(R.string.invalid_email));
            etEmail.requestFocus();
            return;
        }

        if (selectedAvatarUri == null) {
            selectedAvatarUri = "default";
        }

        db.insertPerson(name, dob, email, selectedAvatarUri);
        setResult(RESULT_OK);
        finish();
    }

    private boolean isValidEmail(String s) {
        return s != null && Patterns.EMAIL_ADDRESS.matcher(s).matches();
    }

    private void ensureReadImagesPermThenPick() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            openMediaImagesPicker();
        } else {
            requestReadImagesPerm.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
    }

    private void openMediaImagesPicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        pickMediaImagesLauncher.launch(Intent.createChooser(intent, getString(R.string.pick_image)));
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
