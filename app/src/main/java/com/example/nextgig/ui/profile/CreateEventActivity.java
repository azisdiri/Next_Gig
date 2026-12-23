package com.example.nextgig.ui.profile;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;

import com.example.nextgig.R;
import com.example.nextgig.data.AuthRepository;
import com.example.nextgig.data.EventRepository;
import com.example.nextgig.data.FirestoreEventRepository;
import com.example.nextgig.model.Artist;
import com.example.nextgig.model.Venue;
import com.example.nextgig.util.ImageUploadManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseUser;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CreateEventActivity extends AppCompatActivity {

    private TextInputEditText etTitle;
    private TextInputEditText etDescription;
    private TextInputEditText etGenre;
    private Spinner spinnerVenue;
    private TextView tvDateTime;
    private TextView tvVenueCity;
    private TextView tvAvailability;
    private MaterialButton btnChooseDateTime;
    private MaterialButton btnSelectImage;
    private MaterialButton btnSubmit;
    private ProgressBar progressBar;
    private ProgressBar uploadProgress;
    private ImageView ivSelectedImage;

    private final List<Venue> verifiedVenues = new ArrayList<>();
    private Uri selectedImageUri;
    private Artist verifiedArtist;
    private Calendar selectedStartTime;
    private boolean loadingProfiles = true;
    private boolean submitting;

    private final ActivityResultLauncher<PickVisualMediaRequest> imagePicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivSelectedImage.setImageURI(uri);
                    ivSelectedImage.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        etTitle = findViewById(R.id.etEventTitle);
        etDescription = findViewById(R.id.etEventDescription);
        etGenre = findViewById(R.id.etEventGenre);
        spinnerVenue = findViewById(R.id.spinnerEventVenue);
        tvDateTime = findViewById(R.id.tvEventDateTime);
        tvVenueCity = findViewById(R.id.tvEventVenueCity);
        tvAvailability = findViewById(R.id.tvEventAvailability);
        btnChooseDateTime = findViewById(R.id.btnChooseEventDateTime);
        btnSelectImage = findViewById(R.id.btnSelectEventImage);
        btnSubmit = findViewById(R.id.btnSubmitEvent);
        progressBar = findViewById(R.id.progressBar);
        uploadProgress = findViewById(R.id.uploadProgress);
        ivSelectedImage = findViewById(R.id.ivSelectedImage);
        btnSelectImage.setOnClickListener(v -> imagePicker.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));

        spinnerVenue.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new ArrayList<>()));
        ((ArrayAdapter<?>) spinnerVenue.getAdapter()).setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerVenue.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateVenueCity();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                tvVenueCity.setText("");
            }
        });

        btnChooseDateTime.setOnClickListener(v -> chooseDateTime());
        btnSubmit.setOnClickListener(v -> submitEvent());
        loadEligibleProfiles();
    }

    private void loadEligibleProfiles() {
        FirebaseUser user = AuthRepository.getInstance().getCurrentUser();
        if (user == null) {
            showAvailabilityError(R.string.event_sign_in_required);
            return;
        }

        setLoading(true);
        FirestoreEventRepository repository = FirestoreEventRepository.getInstance();
        repository.getVerifiedArtistByOwner(user.getUid(), new FirestoreEventRepository.ArtistCallback() {
            @Override
            public void onSuccess(Artist artist) {
                verifiedArtist = artist;
                EventRepository.getInstance().addArtist(artist);
                repository.getVenues(new FirestoreEventRepository.VenuesCallback() {
                    @Override
                    public void onSuccess(List<Venue> venues, int skippedCount) {
                        verifiedVenues.clear();
                        verifiedVenues.addAll(venues);
                        EventRepository.getInstance().addVenues(venues);
                        loadingProfiles = false;
                        setLoading(false);
                        if (verifiedVenues.isEmpty()) {
                            showAvailabilityError(R.string.event_no_verified_venues);
                        } else {
                            tvAvailability.setVisibility(View.GONE);
                            populateVenues();
                            btnSubmit.setEnabled(true);
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        loadingProfiles = false;
                        setLoading(false);
                        showAvailabilityError(R.string.event_profile_load_failed);
                        Toast.makeText(CreateEventActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onNotFound() {
                loadingProfiles = false;
                setLoading(false);
                showAvailabilityError(R.string.event_no_verified_artist);
            }

            @Override
            public void onError(String errorMessage) {
                loadingProfiles = false;
                setLoading(false);
                showAvailabilityError(R.string.event_profile_load_failed);
                Toast.makeText(CreateEventActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void populateVenues() {
        List<String> venueLabels = new ArrayList<>();
        for (Venue venue : verifiedVenues) {
            venueLabels.add(venue.getName());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, venueLabels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVenue.setAdapter(adapter);
        updateVenueCity();
    }

    private void updateVenueCity() {
        int position = spinnerVenue.getSelectedItemPosition();
        if (position >= 0 && position < verifiedVenues.size()) {
            String city = verifiedVenues.get(position).getCity();
            tvVenueCity.setText(city != null && !city.trim().isEmpty()
                    ? getString(R.string.event_venue_city, city) : "");
        } else {
            tvVenueCity.setText("");
        }
    }

    private void chooseDateTime() {
        Calendar initial = selectedStartTime != null ? selectedStartTime : Calendar.getInstance();
        new DatePickerDialog(this, (datePicker, year, month, day) -> {
            Calendar date = Calendar.getInstance();
            date.set(year, month, day);
            Calendar timeInitial = selectedStartTime != null ? selectedStartTime : Calendar.getInstance();
            new TimePickerDialog(this, (timePicker, hour, minute) -> {
                date.set(Calendar.HOUR_OF_DAY, hour);
                date.set(Calendar.MINUTE, minute);
                date.set(Calendar.SECOND, 0);
                date.set(Calendar.MILLISECOND, 0);
                selectedStartTime = date;
                tvDateTime.setText(DateFormat.getDateTimeInstance(
                        DateFormat.MEDIUM, DateFormat.SHORT).format(date.getTime()));
            }, timeInitial.get(Calendar.HOUR_OF_DAY), timeInitial.get(Calendar.MINUTE), true).show();
        }, initial.get(Calendar.YEAR), initial.get(Calendar.MONTH), initial.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void submitEvent() {
        if (submitting || loadingProfiles) return;
        if (verifiedArtist == null || verifiedVenues.isEmpty()) {
            showAvailabilityError(verifiedArtist == null
                    ? R.string.event_no_verified_artist : R.string.event_no_verified_venues);
            return;
        }

        String title = textOf(etTitle);
        String description = textOf(etDescription);
        String genre = textOf(etGenre);
        if (title.isEmpty()) {
            etTitle.setError(getString(R.string.profile_required_field));
            return;
        }
        if (description.isEmpty()) {
            etDescription.setError(getString(R.string.profile_required_field));
            return;
        }
        if (genre.isEmpty()) {
            etGenre.setError(getString(R.string.profile_required_field));
            return;
        }
        if (selectedStartTime == null) {
            Toast.makeText(this, R.string.event_date_time_required, Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedStartTime.getTimeInMillis() <= System.currentTimeMillis()) {
            Toast.makeText(this, R.string.event_date_time_future, Toast.LENGTH_SHORT).show();
            return;
        }
        int venuePosition = spinnerVenue.getSelectedItemPosition();
        if (venuePosition < 0 || venuePosition >= verifiedVenues.size()) {
            Toast.makeText(this, R.string.event_venue_required, Toast.LENGTH_SHORT).show();
            return;
        }

        submitting = true;
        setLoading(true);
        if (selectedImageUri != null) {
            uploadProgress.setVisibility(View.VISIBLE);
            ImageUploadManager.upload(this, selectedImageUri, "events",
                    new ImageUploadManager.UploadCallback() {
                        @Override
                        public void onProgress(int percent) {
                            uploadProgress.setProgress(percent);
                        }

                        @Override
                        public void onSuccess(String downloadUrl) {
                            uploadProgress.setVisibility(View.GONE);
                            saveEvent(title, description, genre, venuePosition, downloadUrl);
                        }

                        @Override
                        public void onError(String message) {
                            uploadProgress.setVisibility(View.GONE);
                            submitting = false;
                            setLoading(false);
                            Toast.makeText(CreateEventActivity.this,
                                    getString(R.string.image_upload_failed, message), Toast.LENGTH_LONG).show();
                        }
                    });
        } else {
            saveEvent(title, description, genre, venuePosition, null);
        }
    }

    private void saveEvent(String title, String description, String genre, int venuePosition, String imageUrl) {
        FirestoreEventRepository.getInstance().createEvent(title, description,
                selectedStartTime.getTimeInMillis(), genre, verifiedArtist,
                verifiedVenues.get(venuePosition), imageUrl, new FirestoreEventRepository.EventSubmissionCallback() {
                    @Override
                    public void onSuccess(String eventId) {
                        Toast.makeText(CreateEventActivity.this,
                                R.string.event_creation_success, Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        submitting = false;
                        setLoading(false);
                        Toast.makeText(CreateEventActivity.this,
                                getString(R.string.event_creation_failed, errorMessage), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String textOf(TextInputEditText field) {
        return field.getText() != null ? field.getText().toString().trim() : "";
    }

    private void showAvailabilityError(int messageResId) {
        tvAvailability.setText(messageResId);
        tvAvailability.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnSubmit.setEnabled(!isLoading && !loadingProfiles && verifiedArtist != null && !verifiedVenues.isEmpty());
        btnChooseDateTime.setEnabled(!isLoading);
        spinnerVenue.setEnabled(!isLoading && !verifiedVenues.isEmpty());
        btnSelectImage.setEnabled(!isLoading);
        etTitle.setEnabled(!isLoading);
        etDescription.setEnabled(!isLoading);
        etGenre.setEnabled(!isLoading);
    }
}
