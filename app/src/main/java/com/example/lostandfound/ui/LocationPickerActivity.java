package com.example.lostandfound.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.lostandfound.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class LocationPickerActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private LatLng selectedLatLng;
    private Button btnConfirm;
    private Button btnMyLocation;
    private Button btnSearchPlace;
    private FusedLocationProviderClient fusedClient;

    // ── Places Autocomplete launcher ─────────────────────────────────────────
    private final ActivityResultLauncher<Intent> autocompleteLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Place place = Autocomplete.getPlaceFromIntent(result.getData());
                    if (place.getLatLng() != null) {
                        selectedLatLng = place.getLatLng();
                        mMap.clear();
                        mMap.addMarker(new MarkerOptions()
                                .position(selectedLatLng)
                                .title(place.getName()));
                        mMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(selectedLatLng, 15f));
                        btnConfirm.setEnabled(true);
                    }
                } else if (result.getResultCode() == AutocompleteActivity.RESULT_ERROR) {
                    Toast.makeText(this,
                            getString(R.string.autocomplete_error),
                            Toast.LENGTH_SHORT).show();
                }
                // RESULT_CANCELED → user pressed back, do nothing
            });

    // ── Location permission launcher ─────────────────────────────────────────
    private final ActivityResultLauncher<String[]> locationPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine   = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION,   false);
                Boolean coarse = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) {
                    jumpToMyLocation();
                } else {
                    Toast.makeText(this,
                            getString(R.string.location_denied),
                            Toast.LENGTH_SHORT).show();
                }
            });

    // ────────────────────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_picker);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.pick_location_title));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialise Places SDK once (safe to call repeatedly)
        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), getString(R.string.google_maps_key));
        }

        fusedClient    = LocationServices.getFusedLocationProviderClient(this);
        btnSearchPlace = findViewById(R.id.btnSearchPlace);
        btnMyLocation  = findViewById(R.id.btnMyLocation);
        btnConfirm     = findViewById(R.id.btnConfirmLocation);
        btnConfirm.setEnabled(false);

        // Use FragmentContainerView-compatible lookup
        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.pickerMap);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        btnSearchPlace.setOnClickListener(v -> launchAutocomplete());
        btnMyLocation.setOnClickListener(v  -> requestAndJumpToLocation());

        btnConfirm.setOnClickListener(v -> {
            if (selectedLatLng == null) {
                Toast.makeText(this,
                        getString(R.string.tap_to_select),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            // Reverse-geocode to a human-readable address
            String address = selectedLatLng.latitude + ", " + selectedLatLng.longitude;
            try {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                List<Address> addresses = geocoder.getFromLocation(
                        selectedLatLng.latitude, selectedLatLng.longitude, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address a = addresses.get(0);
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i <= a.getMaxAddressLineIndex(); i++) {
                        if (i > 0) sb.append(", ");
                        sb.append(a.getAddressLine(i));
                    }
                    address = sb.toString();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            Intent resultIntent = new Intent();
            resultIntent.putExtra("lat",     selectedLatLng.latitude);
            resultIntent.putExtra("lng",     selectedLatLng.longitude);
            resultIntent.putExtra("address", address);
            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }

    // ── Launch Places Autocomplete full-screen dialog ────────────────────────
    private void launchAutocomplete() {
        List<Place.Field> fields = Arrays.asList(
                Place.Field.ID,
                Place.Field.NAME,
                Place.Field.LAT_LNG,
                Place.Field.ADDRESS
        );
        Intent intent = new Autocomplete.IntentBuilder(
                AutocompleteActivityMode.FULLSCREEN, fields)
                .build(this);
        autocompleteLauncher.launch(intent);
    }

    // ── Map ready ────────────────────────────────────────────────────────────
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(-25.0, 133.0), 4f));
        mMap.getUiSettings().setZoomControlsEnabled(true);

        // Tap the map to drop a pin (alternative to autocomplete)
        mMap.setOnMapClickListener(latLng -> {
            selectedLatLng = latLng;
            mMap.clear();
            mMap.addMarker(new MarkerOptions()
                    .position(latLng)
                    .title("Selected Location"));
            btnConfirm.setEnabled(true);
        });
    }

    // ── Location helpers ─────────────────────────────────────────────────────
    private void requestAndJumpToLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            jumpToMyLocation();
        } else {
            locationPermLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    @SuppressLint("MissingPermission")
    private void jumpToMyLocation() {
        fusedClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                LatLng myLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myLatLng, 15f));
                Toast.makeText(this,
                        getString(R.string.location_centred),
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                        getString(R.string.location_failed),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}