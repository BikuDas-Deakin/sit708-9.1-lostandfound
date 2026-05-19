package com.example.lostandfound.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.lostandfound.R;
import com.example.lostandfound.database.DatabaseHelper;
import com.example.lostandfound.model.LostItem;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CreateAdvertActivity extends AppCompatActivity {

    private RadioGroup rgPostType;
    private EditText etName, etPhone, etDescription, etLocation, etDateTime;
    private TextInputLayout tilName, tilPhone, tilDescription, tilLocation, tilDateTime;
    private Spinner spinnerCategory;
    private ImageView ivPreview;
    private Button btnPickImage, btnSave, btnGetLocation, btnPickOnMap;

    private String imagePath = "";
    private Uri photoUri;
    private double selectedLat = 0, selectedLng = 0;

    private FusedLocationProviderClient fusedClient;

    // Map picker launcher
    private final ActivityResultLauncher<Intent> mapPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedLat = result.getData().getDoubleExtra("lat", 0);
                    selectedLng = result.getData().getDoubleExtra("lng", 0);
                    String address = result.getData().getStringExtra("address");
                    etLocation.setText(address);
                    tilLocation.setError(null);
                }
            });

    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) showPreview(imagePath);
            });

    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    try {
                        File dest = createImageFile();
                        Bitmap bmp = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                        java.io.FileOutputStream fos = new java.io.FileOutputStream(dest);
                        bmp.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                        fos.close();
                        imagePath = dest.getAbsolutePath();
                        showPreview(imagePath);
                    } catch (IOException e) { e.printStackTrace(); }
                }
            });

    private final ActivityResultLauncher<String[]> permLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> openImageChooser());

    private final ActivityResultLauncher<String[]> locationPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarse = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) fetchCurrentLocation();
                else Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Create Advert");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        fusedClient = LocationServices.getFusedLocationProviderClient(this);

        rgPostType     = findViewById(R.id.rgPostType);
        etName         = findViewById(R.id.etName);
        etPhone        = findViewById(R.id.etPhone);
        etDescription  = findViewById(R.id.etDescription);
        etLocation     = findViewById(R.id.etLocation);
        etDateTime     = findViewById(R.id.etDateTime);
        tilName        = findViewById(R.id.tilName);
        tilPhone       = findViewById(R.id.tilPhone);
        tilDescription = findViewById(R.id.tilDescription);
        tilLocation    = findViewById(R.id.tilLocation);
        tilDateTime    = findViewById(R.id.tilDateTime);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        ivPreview      = findViewById(R.id.ivPreview);
        btnPickImage   = findViewById(R.id.btnPickImage);
        btnSave        = findViewById(R.id.btnSave);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnPickOnMap   = findViewById(R.id.btnPickOnMap);

        String[] categories = {"Electronics", "Clothing", "Pets", "Jewellery",
                "Documents", "Keys", "Bags", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        etDateTime.setOnClickListener(v -> pickDateTime());
        etLocation.setFocusable(false);
        etLocation.setClickable(false);

        btnPickImage.setOnClickListener(v -> checkPermissionsAndPickImage());
        btnSave.setOnClickListener(v -> saveItem());
        btnGetLocation.setOnClickListener(v -> requestCurrentLocation());
        btnPickOnMap.setOnClickListener(v ->
                mapPickerLauncher.launch(new Intent(this, LocationPickerActivity.class)));

        etName.addTextChangedListener(new SimpleWatcher(() -> tilName.setError(null)));
        etPhone.addTextChangedListener(new SimpleWatcher(() -> tilPhone.setError(null)));
        etDescription.addTextChangedListener(new SimpleWatcher(() -> tilDescription.setError(null)));
        etDateTime.addTextChangedListener(new SimpleWatcher(() -> tilDateTime.setError(null)));
    }

    private void requestCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fetchCurrentLocation();
        } else {
            locationPermLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    @SuppressLint("MissingPermission")
    private void fetchCurrentLocation() {
        fusedClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                selectedLat = location.getLatitude();
                selectedLng = location.getLongitude();
                etLocation.setText(selectedLat + ", " + selectedLng);
                tilLocation.setError(null);
            } else {
                Toast.makeText(this, "Could not get location. Try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void pickDateTime() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) ->
                new TimePickerDialog(this, (tv, h, min) -> {
                    String dt = String.format(Locale.getDefault(),
                            "%02d/%02d/%04d %02d:%02d", d, m + 1, y, h, min);
                    etDateTime.setText(dt);
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show(),
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void checkPermissionsAndPickImage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                    && checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED) {
                openImageChooser();
            } else {
                permLauncher.launch(new String[]{Manifest.permission.CAMERA, Manifest.permission.READ_MEDIA_IMAGES});
            }
        } else {
            if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                    && checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                openImageChooser();
            } else {
                permLauncher.launch(new String[]{Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE});
            }
        }
    }

    private void openImageChooser() {
        new AlertDialog.Builder(this)
                .setTitle("Add Image")
                .setItems(new String[]{"Take Photo", "Choose from Gallery"}, (dialog, which) -> {
                    if (which == 0) openCamera(); else openGallery();
                }).show();
    }

    private void openCamera() {
        try {
            File f = createImageFile();
            photoUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
            cameraLauncher.launch(intent);
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private File createImageFile() throws IOException {
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        File dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File f = File.createTempFile("IMG_" + ts, ".jpg", dir);
        imagePath = f.getAbsolutePath();
        return f;
    }

    private void showPreview(String path) {
        if (path != null && !path.isEmpty()) {
            Bitmap bmp = BitmapFactory.decodeFile(path);
            if (bmp != null) ivPreview.setImageBitmap(bmp);
        }
    }

    private void saveItem() {
        String name  = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String desc  = etDescription.getText().toString().trim();
        String loc   = etLocation.getText().toString().trim();
        String dt    = etDateTime.getText().toString().trim();

        boolean valid = true;
        if (name.isEmpty())  { tilName.setError("Name is required");              valid = false; }
        if (phone.isEmpty()) { tilPhone.setError("Phone number is required");      valid = false; }
        if (desc.isEmpty())  { tilDescription.setError("Description is required"); valid = false; }
        if (loc.isEmpty())   { tilLocation.setError("Location is required");       valid = false; }
        if (dt.isEmpty())    { tilDateTime.setError("Please pick a date & time");  valid = false; }
        if (!valid) return;

        String postType = ((RadioButton) findViewById(rgPostType.getCheckedRadioButtonId()))
                .getText().toString();
        String category = spinnerCategory.getSelectedItem().toString();

        LostItem item = new LostItem(0, postType, name, phone, category, desc, dt, loc,
                imagePath, selectedLat, selectedLng);
        DatabaseHelper db = new DatabaseHelper(this);
        db.insertItem(item);
        db.close();

        Toast.makeText(this, "Advert posted!", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }

    private static class SimpleWatcher implements android.text.TextWatcher {
        private final Runnable action;
        SimpleWatcher(Runnable action) { this.action = action; }
        public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
        public void onTextChanged(CharSequence s, int st, int b, int c) { action.run(); }
        public void afterTextChanged(android.text.Editable s) {}
    }
}