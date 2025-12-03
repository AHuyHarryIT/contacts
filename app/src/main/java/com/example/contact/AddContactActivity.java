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

    // Pick image from file system
    private final ActivityResultLauncher<Intent> pickImageFileLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        final int takeFlags = result.getData().getFlags()
                                & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                        getContentResolver().takePersistableUriPermission(uri, takeFlags);

                        selectedAvatarUri = uri.toString();
                        ivPreview.setImageURI(uri);
                    }
                }
            });

    // Request READ_EXTERNAL_STORAGE (for Android 12 and below)
    private ActivityResultLauncher<String> requestReadImagesPerm;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contact);

        Intent i = getIntent();
        boolean isUpdate = "update".equals(i.getStringExtra("mode"));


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
                        openImageFilePicker();
                    } else {
                        toast(getString(R.string.perm_storage_denied));
                    }
                }
        );

        // Store update mode data
        final boolean isUpdateMode = isUpdate;
        final long contactId = isUpdate ? i.getLongExtra("id", -1) : -1;

        if (isUpdate) {
            etName.setText(i.getStringExtra("name"));
            etDob.setText(i.getStringExtra("dob"));
            etEmail.setText(i.getStringExtra("email"));

            selectedAvatarUri = i.getStringExtra("avatar");

            if (selectedAvatarUri != null && !selectedAvatarUri.isEmpty()) {
                ivPreview.setImageURI(Uri.parse(selectedAvatarUri));
            } else {
                ivPreview.setImageResource(R.drawable.ic_launcher_foreground);
            }
        }

        // Pick avatar from file system
        btnUploadAvatar.setOnClickListener(v -> ensureReadImagesPermThenPick());

        // Save or Update contact
        btnSave.setOnClickListener(v -> {
            if (isUpdateMode) {
                updatePerson(contactId);
            } else {
                savePerson();
            }
        });

        // Cancel and go back
        btnCancel.setOnClickListener(v -> finish());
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

        db.insertPerson(name, dob, email, selectedAvatarUri);
        setResult(RESULT_OK);
        finish();
    }

    private void updatePerson(long id) {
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

        db.updatePerson(id, name, dob, email, selectedAvatarUri);
        setResult(RESULT_OK);
        finish();
    }

    private boolean isValidEmail(String s) {
        return s != null && Patterns.EMAIL_ADDRESS.matcher(s).matches();
    }

    private void ensureReadImagesPermThenPick() {
        // For Android 13+ (API 33+), we don't need READ_EXTERNAL_STORAGE for file picker
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            openImageFilePicker();
        } else if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            openImageFilePicker();
        } else {
            requestReadImagesPerm.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
    }

    private void openImageFilePicker() {
        // Use ACTION_GET_CONTENT to pick from file system (including Downloads, Drive, etc.)
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        // Allow persistable URI permissions
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        pickImageFileLauncher.launch(Intent.createChooser(intent, getString(R.string.pick_image)));
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
