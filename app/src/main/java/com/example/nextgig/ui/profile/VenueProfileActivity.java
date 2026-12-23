package com.example.nextgig.ui.profile;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.nextgig.R;
import com.example.nextgig.data.AuthRepository;
import com.example.nextgig.data.EventRepository;
import com.example.nextgig.data.FirestoreEventRepository;
import com.example.nextgig.model.Venue;
import com.example.nextgig.util.ImageUploadManager;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseUser;
import com.example.nextgig.util.MapStyleConfig;

import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapView;

import java.util.Locale;

public class VenueProfileActivity extends AppCompatActivity {

    private MapView mapView;
    private Venue venue;
    private ImageView ivVenue;
    private MaterialButton btnChangeImage;
    private ProgressBar uploadProgress;

    private final ActivityResultLauncher<PickVisualMediaRequest> imagePicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) uploadImage(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Initialize MapLibre before setContentView
        MapLibre.getInstance(this);
        setContentView(R.layout.activity_venue_profile);

        String venueId = getIntent().getStringExtra("venue_id");
        venue = EventRepository.getInstance().getVenueById(venueId);

        ivVenue = findViewById(R.id.ivVenue);
        btnChangeImage = findViewById(R.id.btnChangeVenueImage);
        uploadProgress = findViewById(R.id.uploadProgress);
        TextView tvVenueName = findViewById(R.id.tvVenueName);
        TextView tvVenueAddress = findViewById(R.id.tvVenueAddress);
        TextView tvVenueCity = findViewById(R.id.tvVenueCity);
        TextView tvVenueCapacity = findViewById(R.id.tvVenueCapacity);
        TextView tvVenueDescription = findViewById(R.id.tvVenueDescription);

        mapView = findViewById(R.id.mapView);
        TextView tvMapAttribution = findViewById(R.id.tvMapAttribution);
        TextView tvLocationUnavailable = findViewById(R.id.tvLocationUnavailable);
        MaterialButton btnOpenInMaps = findViewById(R.id.btnOpenInMaps);

        // Always call mapView.onCreate(savedInstanceState) exactly once independently of coordinates
        if (mapView != null) {
            mapView.onCreate(savedInstanceState);
        }

        if (venue != null) {
            int fallbackResId = venue.getImageResId() != 0
                    ? venue.getImageResId() : R.drawable.ic_launcher_background;
            ImageUploadManager.load(ivVenue, venue.getImageUrl(), fallbackResId);
            tvVenueName.setText(venue.getName());
            tvVenueAddress.setText(getString(R.string.venue_address) + venue.getAddress());
            tvVenueCity.setText(getString(R.string.artist_city) + venue.getCity() + " (" + venue.getGovernorate() + ")");
            tvVenueCapacity.setText(getString(R.string.venue_capacity) + venue.getCapacity());
            tvVenueDescription.setText(venue.getDescription());
            FirebaseUser user = AuthRepository.getInstance().getCurrentUser();
            if (user != null && user.getUid().equals(venue.getOwnerUid())) {
                btnChangeImage.setVisibility(View.VISIBLE);
                btnChangeImage.setOnClickListener(v -> imagePicker.launch(
                        new PickVisualMediaRequest.Builder()
                                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                                .build()));
            }

            // Robust coordinate validation (not null, finite, valid lat/lon ranges)
            if (isValidCoordinates(venue.getLatitude(), venue.getLongitude())) {
                mapView.setVisibility(View.VISIBLE);
                if (tvMapAttribution != null) tvMapAttribution.setVisibility(View.VISIBLE);
                btnOpenInMaps.setVisibility(View.VISIBLE);
                tvLocationUnavailable.setVisibility(View.GONE);

                mapView.getMapAsync(mapboxMap -> mapboxMap.setStyle(
                        MapStyleConfig.OPENFREEMAP_LIBERTY_STYLE_URL,
                        style -> {
                            LatLng venueLatLng = new LatLng(venue.getLatitude(), venue.getLongitude());
                            mapboxMap.moveCamera(CameraUpdateFactory.newLatLngZoom(venueLatLng, 14.0));
                            mapboxMap.addMarker(new MarkerOptions()
                                    .position(venueLatLng)
                                    .title(venue.getName()));
                        }
                ));

                btnOpenInMaps.setOnClickListener(v -> openInExternalMaps());
            } else {
                mapView.setVisibility(View.GONE);
                if (tvMapAttribution != null) tvMapAttribution.setVisibility(View.GONE);
                btnOpenInMaps.setVisibility(View.GONE);
                tvLocationUnavailable.setVisibility(View.VISIBLE);
            }
        }
    }

    private void uploadImage(Uri imageUri) {
        btnChangeImage.setEnabled(false);
        uploadProgress.setVisibility(View.VISIBLE);
        ImageUploadManager.upload(this, imageUri, "venues", new ImageUploadManager.UploadCallback() {
            @Override
            public void onProgress(int percent) {
                uploadProgress.setProgress(percent);
            }

            @Override
            public void onSuccess(String downloadUrl) {
                FirestoreEventRepository.getInstance().updateVenueImage(
                        venue.getId(), venue.getOwnerUid(), downloadUrl,
                        new FirestoreEventRepository.ImageUpdateCallback() {
                            @Override
                            public void onSuccess() {
                                EventRepository.getInstance().updateVenueImage(venue.getId(), downloadUrl);
                                finishImageUpdate(downloadUrl, null);
                            }

                            @Override
                            public void onError(String errorMessage) {
                                finishImageUpdate(null, errorMessage);
                            }
                        });
            }

            @Override
            public void onError(String message) {
                finishImageUpdate(null, message);
            }
        });
    }

    private void finishImageUpdate(String imageUrl, String errorMessage) {
        uploadProgress.setVisibility(View.GONE);
        btnChangeImage.setEnabled(true);
        if (imageUrl != null) {
            ImageUploadManager.load(ivVenue, imageUrl, R.drawable.ic_launcher_background);
            Toast.makeText(this, R.string.image_updated, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, getString(R.string.image_upload_failed, errorMessage), Toast.LENGTH_LONG).show();
        }
    }

    private boolean isValidCoordinates(Double lat, Double lon) {
        if (lat == null || lon == null) return false;
        if (Double.isNaN(lat) || Double.isInfinite(lat)) return false;
        if (Double.isNaN(lon) || Double.isInfinite(lon)) return false;
        if (lat < -90.0 || lat > 90.0) return false;
        if (lon < -180.0 || lon > 180.0) return false;
        return true;
    }

    private void openInExternalMaps() {
        if (venue != null && isValidCoordinates(venue.getLatitude(), venue.getLongitude())) {
            String uri = String.format(Locale.ENGLISH, "geo:%f,%f?q=%f,%f(%s)",
                    venue.getLatitude(), venue.getLongitude(),
                    venue.getLatitude(), venue.getLongitude(),
                    Uri.encode(venue.getName()));
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, R.string.map_app_not_found, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mapView != null) mapView.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mapView != null) mapView.onStop();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) mapView.onSaveInstanceState(outState);
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if (mapView != null) mapView.onLowMemory();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mapView != null) mapView.onDestroy();
    }
}
