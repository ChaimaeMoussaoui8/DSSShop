package es.ugr.dss.dssshop;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Warehouse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final LatLng GRANADA = new LatLng(37.1773, -3.5986);

    private GoogleMap map;
    private TextView txtMapInfo;
    private FusedLocationProviderClient locationClient;

    private final List<Warehouse> warehouses = new ArrayList<>();
    private Location userLocation;
    private Warehouse nearestWarehouse;

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                Boolean coarse = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);
                if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) {
                    enableUserLocation();
                } else {
                    txtMapInfo.setText("Location permission denied. Showing warehouses only.");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        txtMapInfo = findViewById(R.id.txtMapInfo);
        locationClient = LocationServices.getFusedLocationProviderClient(this);

        Button btnDirections = findViewById(R.id.btnDirections);
        Button btnBack = findViewById(R.id.btnMapBack);

        btnDirections.setOnClickListener(v -> {
            Warehouse target = nearestWarehouse != null ? nearestWarehouse
                    : (warehouses.isEmpty() ? null : warehouses.get(0));
            if (target == null) {
                Toast.makeText(this, "No warehouses loaded yet", Toast.LENGTH_SHORT).show();
                return;
            }
            openDirections(target);
        });
        btnBack.setOnClickListener(v -> finish());

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        map.getUiSettings().setZoomControlsEnabled(true);
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(GRANADA, 12));

        map.setOnInfoWindowClickListener(marker -> {
            Object tag = marker.getTag();
            if (tag instanceof Warehouse) {
                openDirections((Warehouse) tag);
            }
        });

        loadWarehouses();
        requestUserLocation();
    }

    private void loadWarehouses() {
        ApiClient.getWarehouseApi().getWarehouses().enqueue(new Callback<List<Warehouse>>() {
            @Override
            public void onResponse(Call<List<Warehouse>> call, Response<List<Warehouse>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    txtMapInfo.setText("Could not load warehouses (HTTP " + response.code() + ")");
                    return;
                }

                warehouses.clear();
                warehouses.addAll(response.body());

                for (Warehouse w : warehouses) {
                    Marker marker = map.addMarker(new MarkerOptions()
                            .position(new LatLng(w.getLatitude(), w.getLongitude()))
                            .title(w.getName())
                            .snippet(w.getAddress() + " - tap for directions"));
                    if (marker != null) {
                        marker.setTag(w);
                    }
                }

                updateNearestWarehouse();
                fitCamera();
            }

            @Override
            public void onFailure(Call<List<Warehouse>> call, Throwable t) {
                txtMapInfo.setText("Connection error: " + t.getMessage());
            }
        });
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestUserLocation() {
        if (hasLocationPermission()) {
            enableUserLocation();
        } else {
            permissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    @SuppressLint("MissingPermission")
    private void enableUserLocation() {
        if (map == null || !hasLocationPermission()) {
            return;
        }
        map.setMyLocationEnabled(true);

        locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        onUserLocation(location);
                    } else {
                        locationClient.getLastLocation().addOnSuccessListener(last -> {
                            if (last != null) {
                                onUserLocation(last);
                            } else {
                                txtMapInfo.setText("Current location not available yet.");
                            }
                        });
                    }
                });
    }

    private void onUserLocation(Location location) {
        userLocation = location;
        updateNearestWarehouse();
        fitCamera();
    }

    private void updateNearestWarehouse() {
        if (warehouses.isEmpty()) {
            return;
        }
        if (userLocation == null) {
            txtMapInfo.setText(warehouses.size() + " warehouses. Allow location to find the nearest one.");
            return;
        }

        float bestDistance = Float.MAX_VALUE;
        for (Warehouse w : warehouses) {
            float[] result = new float[1];
            Location.distanceBetween(userLocation.getLatitude(), userLocation.getLongitude(),
                    w.getLatitude(), w.getLongitude(), result);
            if (result[0] < bestDistance) {
                bestDistance = result[0];
                nearestWarehouse = w;
            }
        }

        txtMapInfo.setText(String.format(Locale.getDefault(),
                "Nearest warehouse: %s (%.1f km)\n%s",
                nearestWarehouse.getName(), bestDistance / 1000f, nearestWarehouse.getAddress()));
    }

    private void fitCamera() {
        if (map == null || warehouses.isEmpty()) {
            return;
        }
        LatLngBounds.Builder bounds = new LatLngBounds.Builder();
        for (Warehouse w : warehouses) {
            bounds.include(new LatLng(w.getLatitude(), w.getLongitude()));
        }
        if (userLocation != null) {
            bounds.include(new LatLng(userLocation.getLatitude(), userLocation.getLongitude()));
        }
        try {
            map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), 150));
        } catch (IllegalStateException e) {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(GRANADA, 12));
        }
    }

    private void openDirections(Warehouse w) {
        String url = "https://www.google.com/maps/dir/?api=1&destination="
                + w.getLatitude() + "," + w.getLongitude();
        if (userLocation != null) {
            url += "&origin=" + userLocation.getLatitude() + "," + userLocation.getLongitude();
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No app available to show directions", Toast.LENGTH_SHORT).show();
        }
    }
}