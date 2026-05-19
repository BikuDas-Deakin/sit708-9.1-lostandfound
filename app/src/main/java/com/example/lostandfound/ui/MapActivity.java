package com.example.lostandfound.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.lostandfound.R;
import com.example.lostandfound.database.DatabaseHelper;
import com.example.lostandfound.model.LostItem;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.List;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedClient;
    private Location userLocation;
    private SeekBar seekBarRadius;
    private TextView tvRadius;
    private Button btnApplyRadius;
    private Circle radiusCircle;
    private int radiusKm = 10;

    // CancellationTokenSource needed for getCurrentLocation()
    private final CancellationTokenSource cancellationTokenSource = new CancellationTokenSource();

    private final ActivityResultLauncher<String[]> locationPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                if (Boolean.TRUE.equals(fine)) enableMyLocation();
                else Toast.makeText(this,
                        "Location permission needed for radius search",
                        Toast.LENGTH_SHORT).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Items on Map");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        fusedClient    = LocationServices.getFusedLocationProviderClient(this);
        seekBarRadius  = findViewById(R.id.seekBarRadius);
        tvRadius       = findViewById(R.id.tvRadius);
        btnApplyRadius = findViewById(R.id.btnApplyRadius);

        seekBarRadius.setMax(50);
        seekBarRadius.setProgress(radiusKm);
        tvRadius.setText("Radius: " + radiusKm + " km");

        seekBarRadius.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                radiusKm = Math.max(1, progress);
                tvRadius.setText("Radius: " + radiusKm + " km");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        btnApplyRadius.setOnClickListener(v -> {
            if (userLocation != null) {
                plotItemsWithRadius();
            } else {
                Toast.makeText(this, "Waiting for your location…", Toast.LENGTH_SHORT).show();
            }
        });

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        } else {
            locationPermLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }

        plotAllItems();
    }


    @SuppressLint("MissingPermission")
    private void enableMyLocation() {
        mMap.setMyLocationEnabled(true);

        fusedClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.getToken()
        ).addOnSuccessListener(location -> {
            if (location != null) {
                userLocation = location;
                LatLng userLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 14f));
            } else {
                // Fresh fix returned null (e.g. GPS warming up) — fall back to last known
                fusedClient.getLastLocation().addOnSuccessListener(last -> {
                    if (last != null) {
                        userLocation = last;
                        LatLng userLatLng = new LatLng(last.getLatitude(), last.getLongitude());
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 14f));
                    } else {
                        Toast.makeText(this,
                                "Could not determine your location",
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Location error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
        );
    }

    private void plotAllItems() {
        mMap.clear();
        DatabaseHelper db = new DatabaseHelper(this);
        List<LostItem> items = db.getAllItems();
        db.close();

        int plotted = 0;
        for (LostItem item : items) {
            if (item.getLatitude() == 0 && item.getLongitude() == 0) continue;
            LatLng pos = new LatLng(item.getLatitude(), item.getLongitude());
            float hue = "Lost".equals(item.getPostType())
                    ? BitmapDescriptorFactory.HUE_RED
                    : BitmapDescriptorFactory.HUE_GREEN;
            mMap.addMarker(new MarkerOptions()
                    .position(pos)
                    .title(item.getName() + " (" + item.getPostType() + ")")
                    .snippet(item.getLocation())
                    .icon(BitmapDescriptorFactory.defaultMarker(hue)));
            plotted++;
        }

        if (plotted == 0) {
            Toast.makeText(this, "No items with location data found", Toast.LENGTH_SHORT).show();
        }
    }

    private void plotItemsWithRadius() {
        mMap.clear();
        if (radiusCircle != null) radiusCircle.remove();

        LatLng userLatLng = new LatLng(userLocation.getLatitude(), userLocation.getLongitude());

        radiusCircle = mMap.addCircle(new CircleOptions()
                .center(userLatLng)
                .radius(radiusKm * 1000.0)
                .strokeColor(Color.BLUE)
                .fillColor(0x220000FF)
                .strokeWidth(3));

        DatabaseHelper db = new DatabaseHelper(this);
        List<LostItem> items = db.getAllItems();
        db.close();

        int plotted = 0;
        for (LostItem item : items) {
            if (item.getLatitude() == 0 && item.getLongitude() == 0) continue;
            float[] results = new float[1];
            Location.distanceBetween(
                    userLocation.getLatitude(), userLocation.getLongitude(),
                    item.getLatitude(), item.getLongitude(), results);
            float distanceKm = results[0] / 1000f;
            if (distanceKm > radiusKm) continue;

            LatLng pos = new LatLng(item.getLatitude(), item.getLongitude());
            float hue = "Lost".equals(item.getPostType())
                    ? BitmapDescriptorFactory.HUE_RED
                    : BitmapDescriptorFactory.HUE_GREEN;
            mMap.addMarker(new MarkerOptions()
                    .position(pos)
                    .title(item.getName() + " (" + item.getPostType() + ")")
                    .snippet(String.format("%.1f km away — %s", distanceKm, item.getLocation()))
                    .icon(BitmapDescriptorFactory.defaultMarker(hue)));
            plotted++;
        }

        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, getZoomLevel(radiusKm)));
        Toast.makeText(this, plotted + " item(s) within " + radiusKm + " km", Toast.LENGTH_SHORT).show();
    }

    private float getZoomLevel(int radiusKm) {
        if (radiusKm <= 2)  return 14f;
        if (radiusKm <= 5)  return 13f;
        if (radiusKm <= 10) return 12f;
        if (radiusKm <= 20) return 11f;
        return 10f;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cancel any pending location request to avoid leaks
        cancellationTokenSource.cancel();
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}