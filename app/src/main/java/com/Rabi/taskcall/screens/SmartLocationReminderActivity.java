package com.Rabi.taskcall.screens;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.Rabi.taskcall.data.model.LocationReminder;
import com.Rabi.taskcall.databinding.ActivitySmartLocationReminderBinding;
import com.Rabi.taskcall.databinding.DialogAddLocationReminderBinding;
import com.Rabi.taskcall.location.GeocodingHelper;
import com.Rabi.taskcall.location.GeofenceHelper;
import com.Rabi.taskcall.location.LocationPickerActivity;
import com.Rabi.taskcall.ui.viewmodel.LocationReminderViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

public class SmartLocationReminderActivity extends AppCompatActivity {

    private ActivitySmartLocationReminderBinding binding;
    private LocationReminderViewModel viewModel;
    private LocationReminderAdapter adapter;
    private FusedLocationProviderClient fusedLocationClient;

    private ActivityResultLauncher<String[]> foregroundLocationLauncher;
    private ActivityResultLauncher<String> backgroundLocationLauncher;
    private ActivityResultLauncher<Intent> locationPickerLauncher;

    private double pendingLat;
    private double pendingLon;
    private String pendingPlaceName;
    private DialogAddLocationReminderBinding activeDialogBinding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySmartLocationReminderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(LocationReminderViewModel.class);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        registerPermissionLaunchers();
        registerLocationPickerLauncher();
        setupRecyclerView();
        setupObservers();

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnAddReminder.setOnClickListener(v -> showReminderDialog(null));
    }

    // ---------------------------------------------------------------
    // Permissions (contextual — only triggered by a user action)
    // ---------------------------------------------------------------

    private void registerPermissionLaunchers() {
        foregroundLocationLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                grants -> {
                    boolean granted = Boolean.TRUE.equals(grants.get(Manifest.permission.ACCESS_FINE_LOCATION))
                            || Boolean.TRUE.equals(grants.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                    if (!granted) {
                        Toast.makeText(this,
                                "Location permission is needed for location reminders to work",
                                Toast.LENGTH_LONG).show();
                    }
                });

        backgroundLocationLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (!granted) {
                        Toast.makeText(this,
                                "For reminders to trigger with the app closed, allow \"all the time\" location access in Settings",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void registerLocationPickerLauncher() {
        locationPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null) return;
                    Intent data = result.getData();
                    String placeName = data.getStringExtra(LocationPickerActivity.EXTRA_PLACE_NAME);
                    double lat = data.getDoubleExtra(LocationPickerActivity.EXTRA_LAT, 0);
                    double lon = data.getDoubleExtra(LocationPickerActivity.EXTRA_LON, 0);

                    pendingLat = lat;
                    pendingLon = lon;
                    pendingPlaceName = placeName;

                    if (activeDialogBinding != null) {
                        activeDialogBinding.tvResolvedLocation.setText(formatResolved(placeName, lat, lon));
                    }
                });
    }

    private boolean hasFineLocationPermission() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestLocationPermissions() {
        foregroundLocationLauncher.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            boolean backgroundGranted = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED;
            if (!backgroundGranted) {
                backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION);
            }
        }
    }

    // ---------------------------------------------------------------
    // List
    // ---------------------------------------------------------------

    private void setupRecyclerView() {
        adapter = new LocationReminderAdapter(new LocationReminderAdapter.OnReminderInteractionListener() {
            @Override
            public void onReminderClick(LocationReminder reminder) {
                showReminderDialog(reminder);
            }

            @Override
            public void onStatusToggle(LocationReminder reminder) {
                reminder.isActive = !reminder.isActive;
                reminder.updatedAt = System.currentTimeMillis();
                viewModel.update(reminder);

                if (reminder.isActive) {
                    registerGeofenceIfPermitted(reminder);
                } else {
                    GeofenceHelper.removeGeofence(SmartLocationReminderActivity.this, reminder.id);
                }
            }
        });
        binding.rvReminders.setLayoutManager(new LinearLayoutManager(this));
        binding.rvReminders.setAdapter(adapter);
    }

    private void setupObservers() {
        viewModel.reminders.observe(this, reminders -> {
            adapter.submitList(reminders);
            boolean empty = reminders == null || reminders.isEmpty();
            binding.rvReminders.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.tvEmptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        });
    }

    private void registerGeofenceIfPermitted(LocationReminder reminder) {
        if (!hasFineLocationPermission()) {
            Toast.makeText(this, "Grant location permission to enable this reminder", Toast.LENGTH_SHORT).show();
            requestLocationPermissions();
            return;
        }
        GeofenceHelper.addGeofence(this, reminder,
                () -> {},
                () -> Toast.makeText(this, "Couldn't enable reminder — check location settings",
                        Toast.LENGTH_SHORT).show());
    }

    // ---------------------------------------------------------------
    // Add / Edit dialog
    // ---------------------------------------------------------------

    private void showReminderDialog(LocationReminder existing) {
        DialogAddLocationReminderBinding db =
                DialogAddLocationReminderBinding.inflate(getLayoutInflater());
        activeDialogBinding = db;

        if (existing != null) {
            db.etTitle.setText(existing.title);
            db.cbActive.setChecked(existing.isActive);
            db.btnDeleteReminder.setVisibility(View.VISIBLE);

            pendingLat = existing.latitude;
            pendingLon = existing.longitude;
            pendingPlaceName = existing.placeName;
            db.tvResolvedLocation.setText(formatResolved(existing.placeName, existing.latitude, existing.longitude));

            selectRadiusButton(db, existing.radiusMeters);
        } else {
            pendingLat = 0;
            pendingLon = 0;
            pendingPlaceName = null;
            db.tvResolvedLocation.setText("No location selected yet");
        }

        db.btnUseCurrentLocation.setOnClickListener(v -> {
            if (!hasFineLocationPermission()) {
                requestLocationPermissions();
                Toast.makeText(this, "Grant location permission, then tap again", Toast.LENGTH_SHORT).show();
                return;
            }
            db.tvResolvedLocation.setText("Getting current location...");
            useCurrentLocation(db);
        });

        db.btnPickOnMap.setOnClickListener(v ->
                locationPickerLauncher.launch(new Intent(this, LocationPickerActivity.class)));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Location Reminder" : "Edit Location Reminder")
                .setView(db.getRoot())
                .create();

        db.btnSaveReminder.setOnClickListener(v -> {
            String title = db.etTitle.getText().toString().trim();
            if (title.isEmpty()) {
                db.etTitle.setError("Task name required");
                return;
            }
            if (pendingPlaceName == null) {
                Toast.makeText(this, "Use current location or pick on map first", Toast.LENGTH_SHORT).show();
                return;
            }

            int radius = selectedRadius(db);
            boolean active = db.cbActive.isChecked();

            if (existing == null) {
                LocationReminder reminder = new LocationReminder(
                        title, pendingPlaceName, pendingLat, pendingLon, radius, active);
                viewModel.insert(reminder, id -> {
                    reminder.id = (int) id;
                    if (active) runOnUiThread(() -> registerGeofenceIfPermitted(reminder));
                });
            } else {
                GeofenceHelper.removeGeofence(this, existing.id);

                existing.title = title;
                existing.placeName = pendingPlaceName;
                existing.latitude = pendingLat;
                existing.longitude = pendingLon;
                existing.radiusMeters = radius;
                existing.isActive = active;
                existing.updatedAt = System.currentTimeMillis();
                viewModel.update(existing);

                if (active) registerGeofenceIfPermitted(existing);
            }
            dialog.dismiss();
        });

        db.btnDeleteReminder.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete reminder?")
                        .setMessage("This can't be undone.")
                        .setPositiveButton("Delete", (d, which) -> {
                            GeofenceHelper.removeGeofence(this, existing.id);
                            viewModel.delete(existing);
                            dialog.dismiss();
                            Toast.makeText(this, "Reminder deleted", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        dialog.show();
    }

    @android.annotation.SuppressLint("MissingPermission")
    private void useCurrentLocation(DialogAddLocationReminderBinding db) {
        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                new CancellationTokenSource().getToken()
        ).addOnSuccessListener(location -> {
            if (location == null) {
                db.tvResolvedLocation.setText("Couldn't get current location — try again");
                return;
            }
            GeocodingHelper.reverseGeocode(location.getLatitude(), location.getLongitude(),
                    new GeocodingHelper.GeocodeCallback() {
                        @Override
                        public void onResult(String placeName, double latitude, double longitude) {
                            pendingLat = latitude;
                            pendingLon = longitude;
                            pendingPlaceName = placeName;
                            db.tvResolvedLocation.setText(formatResolved(placeName, latitude, longitude));
                        }

                        @Override
                        public void onError(String message) {
                            db.tvResolvedLocation.setText(message);
                        }
                    });
        }).addOnFailureListener(e ->
                db.tvResolvedLocation.setText("Couldn't get current location — try again"));
    }

    private String formatResolved(String placeName, double lat, double lon) {
        return placeName + String.format("\n(%.5f, %.5f)", lat, lon);
    }

    private void selectRadiusButton(DialogAddLocationReminderBinding db, int meters) {
        RadioButton target;
        switch (meters) {
            case 50: target = db.radio50; break;
            case 200: target = db.radio200; break;
            case 500: target = db.radio500; break;
            default: target = db.radio100; break;
        }
        target.setChecked(true);
    }

    private int selectedRadius(DialogAddLocationReminderBinding db) {
        if (db.radio50.isChecked()) return 50;
        if (db.radio200.isChecked()) return 200;
        if (db.radio500.isChecked()) return 500;
        return 100;
    }
}