package com.Rabi.taskcall.location;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.Rabi.taskcall.databinding.ActivityLocationPickerBinding;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;

public class LocationPickerActivity extends AppCompatActivity {

    public static final String EXTRA_LAT = "extra_lat";
    public static final String EXTRA_LON = "extra_lon";
    public static final String EXTRA_PLACE_NAME = "extra_place_name";

    private static final GeoPoint DEFAULT_CENTER = new GeoPoint(28.3949, 84.1240);

    private ActivityLocationPickerBinding binding;
    private FusedLocationProviderClient fusedLocationClient;
    private ActivityResultLauncher<String> locationPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Configuration.getInstance().load(this,
                PreferenceManager.getDefaultSharedPreferences(this));
        Configuration.getInstance().setUserAgentValue("TaskCallApp/1.0 (Android; personal use)");
        Configuration.getInstance().setOsmdroidBasePath(getExternalFilesDir("osmdroid"));
        Configuration.getInstance().setOsmdroidTileCache(getExternalFilesDir("osmdroid/tiles"));

        super.onCreate(savedInstanceState);
        binding = ActivityLocationPickerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        centerOnCurrentLocation();
                    } else {
                        Toast.makeText(this, "Location permission not granted", Toast.LENGTH_SHORT).show();
                    }
                });

        setupMap();

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnSearch.setOnClickListener(v -> {
            String query = binding.etSearch.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(this, "Type a place to search", Toast.LENGTH_SHORT).show();
                return;
            }
            binding.tvResolvedLocation.setText("Searching...");
            GeocodingHelper.searchPlace(query, new GeocodingHelper.GeocodeCallback() {
                @Override
                public void onResult(String placeName, double latitude, double longitude) {
                    binding.mapView.getController().setCenter(new GeoPoint(latitude, longitude));
                    binding.mapView.getController().setZoom(17.0);
                    binding.tvResolvedLocation.setText(placeName);
                }

                @Override
                public void onError(String message) {
                    binding.tvResolvedLocation.setText(message);
                }
            });
        });

        binding.btnUseCurrentLocation.setOnClickListener(v -> {
            boolean granted = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
            if (granted) {
                centerOnCurrentLocation();
            } else {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            }
        });

        binding.btnConfirm.setOnClickListener(v -> confirmSelection());
    }

    private void setupMap() {
        binding.mapView.setTileSource(TileSourceFactory.MAPNIK);
        binding.mapView.setMultiTouchControls(true);
        binding.mapView.getController().setZoom(15.0);
        binding.mapView.getController().setCenter(DEFAULT_CENTER);

        boolean granted = ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        if (granted) {
            centerOnCurrentLocation();
        }
    }

    @android.annotation.SuppressLint("MissingPermission")
    private void centerOnCurrentLocation() {
        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                new CancellationTokenSource().getToken()
        ).addOnSuccessListener(location -> {
            if (location == null) return;
            GeoPoint point = new GeoPoint(location.getLatitude(), location.getLongitude());
            binding.mapView.getController().setCenter(point);
            binding.mapView.getController().setZoom(17.0);
            binding.tvResolvedLocation.setText("Centered on your current location");
        });
    }

    private void confirmSelection() {
        GeoPoint center = (GeoPoint) binding.mapView.getMapCenter();
        double lat = center.getLatitude();
        double lon = center.getLongitude();

        binding.tvResolvedLocation.setText("Confirming...");
        binding.btnConfirm.setEnabled(false);

        GeocodingHelper.reverseGeocode(lat, lon, new GeocodingHelper.GeocodeCallback() {
            @Override
            public void onResult(String placeName, double latitude, double longitude) {
                returnResult(placeName, latitude, longitude);
            }

            @Override
            public void onError(String message) {
                returnResult("Custom location", lat, lon);
            }
        });
    }

    private void returnResult(String placeName, double lat, double lon) {
        Intent result = new Intent();
        result.putExtra(EXTRA_PLACE_NAME, placeName);
        result.putExtra(EXTRA_LAT, lat);
        result.putExtra(EXTRA_LON, lon);
        setResult(RESULT_OK, result);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        binding.mapView.onPause();
    }
}