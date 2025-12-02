package com.example.contact;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Patterns;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddContactActivity extends AppCompatActivity {

    private EditText etName, etDob, etEmail;
    private ImageView ivPreview;
    private DatabaseHelper db;

    private String selectedAvatarUri;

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

        // Show date picker when clicking DOB
        etDob.setOnClickListener(v -> showDatePicker());

        // Runtime permission launcher (only READ_EXTERNAL_STORAGE for API 31)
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

        btnUploadAvatar.setOnClickListener(v -> ensureReadImagesPermThenPick());
        btnSave.setOnClickListener(v -> savePerson());
        btnCancel.setOnClickListener(v -> finish());

        // Optional back arrow in app bar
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
        String cur = etDob.getText().toString().trim();
        if (!cur.isEmpty()) {
            try {
                Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(cur);
                if (d != null) cal.setTime(d);
            } catch (Exception ignored) { }
        }
        int y = cal.get(Calendar.YEAR), m = cal.get(Calendar.MONTH), d = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dlg = new DatePickerDialog(this, (DatePicker view, int yy, int mm, int dd) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(yy, mm, dd);
            etDob.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(picked.getTime()));
        }, y, m, d);

        dlg.getDatePicker().setMaxDate(System.currentTimeMillis()); // no future DOB
        dlg.show();
    }

    private void savePerson() {
        String name = etName.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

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
