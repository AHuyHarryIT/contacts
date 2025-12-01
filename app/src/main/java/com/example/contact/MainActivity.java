package com.example.contact;
import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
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
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etDob, etEmail;
    private ImageView ivPreview;
    private DatabaseHelper db;

    private Uri currentPhotoUri;       // camera temp file
    private String selectedAvatarUri;  // persisted gallery/camera URI string

    // Permissions
    private ActivityResultLauncher<String> requestReadImagesPerm;
    private ActivityResultLauncher<String> requestCameraPerm;

    // MEDIA_IMAGES picker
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

    // Camera capture
    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && currentPhotoUri != null) {
                    selectedAvatarUri = currentPhotoUri.toString();
                    ivPreview.setImageURI(currentPhotoUri);
                }
            });

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        etName = findViewById(R.id.etName);
        etDob = findViewById(R.id.etDob);
        etEmail = findViewById(R.id.etEmail);
        ivPreview = findViewById(R.id.ivPreview);
        Button btnChangeAvatar = findViewById(R.id.btnChangeAvatar);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnView = findViewById(R.id.btnView);

        // Date picker trigger (DOB)
        etDob.setOnClickListener(v -> showDatePicker());

        // Permissions
        requestReadImagesPerm = registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) openMediaImagesPicker(); else toast(getString(R.string.perm_storage_denied));
        });
        requestCameraPerm = registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) launchCamera(); else toast(getString(R.string.perm_camera_denied));
        });

        // Avatar source chooser
        btnChangeAvatar.setOnClickListener(v -> showSourceChooser());

        btnSave.setOnClickListener(v -> savePerson());
        btnView.setOnClickListener(v -> startActivity(new Intent(this, DetailsActivity.class)));
    }

    // ===== Date Picker for DOB =====
    private void showDatePicker() {
        final Calendar cal = Calendar.getInstance();
        // If user already picked a date, try to keep it as default
        String cur = etDob.getText().toString().trim();
        if (!cur.isEmpty()) {
            try {
                Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(cur);
                if (d != null) cal.setTime(d);
            } catch (Exception ignored) {}
        }

        int y = cal.get(Calendar.YEAR);
        int m = cal.get(Calendar.MONTH);
        int d = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dlg = new DatePickerDialog(this, (DatePicker view, int year, int month, int dayOfMonth) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, dayOfMonth);
            String formatted = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(picked.getTime());
            etDob.setText(formatted);
        }, y, m, d);

        // Optional: prevent future DOB
        dlg.getDatePicker().setMaxDate(System.currentTimeMillis());
        dlg.show();
    }

    // ===== Save with email validation =====
    private void savePerson() {
        String name = etName.getText().toString().trim();
        String dob  = etDob.getText().toString().trim();
        String email= etEmail.getText().toString().trim();
        int fallbackRes = 0;

        // Simple validations
        if (name.isEmpty()) { etName.setError(getString(R.string.required)); etName.requestFocus(); return; }
        if (dob.isEmpty())  { etDob.setError(getString(R.string.required));  etDob.requestFocus();  return; }
        if (!isValidEmail(email)) { etEmail.setError(getString(R.string.invalid_email)); etEmail.requestFocus(); return; }

        long id = db.insertPerson(name, dob, email, fallbackRes, selectedAvatarUri);
        toast(getString(R.string.saved_id, id));

        // reset
        etName.setText("");
        etDob.setText("");
        etEmail.setText("");
        ivPreview.setImageResource(R.drawable.ic_launcher_foreground);
        selectedAvatarUri = null; currentPhotoUri = null;
    }

    private boolean isValidEmail(String s) {
        return s != null && Patterns.EMAIL_ADDRESS.matcher(s).matches();
    }

    // ===== Avatar: album or camera =====
    private void showSourceChooser() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.change_avatar)
                .setItems(new CharSequence[]{getString(R.string.from_album), getString(R.string.take_photo)}, (d, which) -> {
                    if (which == 0) ensureReadImagesPermThenPick();
                    else ensureCameraPermThenShoot();
                })
                .show();
    }

    private void ensureReadImagesPermThenPick() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED) openMediaImagesPicker();
            else requestReadImagesPerm.launch(Manifest.permission.READ_MEDIA_IMAGES);
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) openMediaImagesPicker();
            else requestReadImagesPerm.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
    }

    private void openMediaImagesPicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        pickMediaImagesLauncher.launch(Intent.createChooser(intent, getString(R.string.pick_image)));
    }

    private void ensureCameraPermThenShoot() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) launchCamera();
        else requestCameraPerm.launch(Manifest.permission.CAMERA);
    }

    private void launchCamera() {
        try {
            File photoFile = createImageFile();
            currentPhotoUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, currentPhotoUri);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            cameraLauncher.launch(intent);
        } catch (IOException e) {
            toast(getString(R.string.cannot_create_file));
        }
    }

    private File createImageFile() throws IOException {
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile("IMG_" + ts + "_", ".jpg", dir);
    }

    private void toast(String msg) { Toast.makeText(this, msg, Toast.LENGTH_SHORT).show(); }
}