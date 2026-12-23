package com.example.nextgig.ui.profile;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.nextgig.R;
import com.example.nextgig.data.FirestoreEventRepository;
import com.example.nextgig.util.ImageUploadManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class VenueProfileSubmissionActivity extends AppCompatActivity {

    private TextInputEditText etName;
    private TextInputEditText etDescription;
    private TextInputEditText etAddress;
    private TextInputEditText etCity;
    private TextInputEditText etGovernorate;
    private TextInputEditText etCapacity;
    private MaterialButton btnSubmit;
    private MaterialButton btnSelectImage;
    private ProgressBar progressBar;
    private ProgressBar uploadProgress;
    private ImageView ivSelectedImage;
    private Uri selectedImageUri;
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
        setContentView(R.layout.activity_venue_profile_submission);

        etName = findViewById(R.id.etVenueName);
        etDescription = findViewById(R.id.etVenueDescription);
        etAddress = findViewById(R.id.etVenueAddress);
        etCity = findViewById(R.id.etVenueCity);
        etGovernorate = findViewById(R.id.etVenueGovernorate);
        etCapacity = findViewById(R.id.etVenueCapacity);
        btnSubmit = findViewById(R.id.btnSubmitVenueProfile);
        btnSelectImage = findViewById(R.id.btnSelectVenueImage);
        progressBar = findViewById(R.id.progressBar);
        uploadProgress = findViewById(R.id.uploadProgress);
        ivSelectedImage = findViewById(R.id.ivSelectedImage);
        btnSelectImage.setOnClickListener(v -> imagePicker.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        btnSubmit.setOnClickListener(v -> submitProfile());
    }

    private void submitProfile() {
        if (submitting) return;
        if (!requireField(etName) || !requireField(etAddress) || !requireField(etCity)
                || !requireField(etGovernorate) || !requireField(etCapacity)) {
            return;
        }

        int capacity;
        try {
            capacity = Integer.parseInt(textOf(etCapacity));
            if (capacity < 1) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            etCapacity.setError(getString(R.string.venue_capacity_invalid));
            return;
        }

        submitting = true;
        setLoading(true);
        if (selectedImageUri != null) {
            uploadProgress.setVisibility(View.VISIBLE);
            ImageUploadManager.upload(this, selectedImageUri, "venues",
                    new ImageUploadManager.UploadCallback() {
                        @Override
                        public void onProgress(int percent) {
                            uploadProgress.setProgress(percent);
                        }

                        @Override
                        public void onSuccess(String downloadUrl) {
                            uploadProgress.setVisibility(View.GONE);
                            saveProfile(capacity, downloadUrl);
                        }

                        @Override
                        public void onError(String message) {
                            uploadProgress.setVisibility(View.GONE);
                            submitting = false;
                            setLoading(false);
                            Toast.makeText(VenueProfileSubmissionActivity.this,
                                    getString(R.string.image_upload_failed, message), Toast.LENGTH_LONG).show();
                        }
                    });
        } else {
            saveProfile(capacity, null);
        }
    }

    private void saveProfile(int capacity, String imageUrl) {
        FirestoreEventRepository.getInstance().createVenueProfile(
                textOf(etName),
                textOf(etDescription),
                textOf(etAddress),
                textOf(etCity),
                textOf(etGovernorate),
                capacity,
                imageUrl,
                new FirestoreEventRepository.ProfileSubmissionCallback() {
                    @Override
                    public void onSuccess(String profileId) {
                        Toast.makeText(VenueProfileSubmissionActivity.this,
                                R.string.profile_submission_success, Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onAlreadyExists() {
                        Toast.makeText(VenueProfileSubmissionActivity.this,
                                R.string.profile_already_submitted, Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        submitting = false;
                        setLoading(false);
                        Toast.makeText(VenueProfileSubmissionActivity.this,
                                getString(R.string.profile_submission_failed, errorMessage), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean requireField(TextInputEditText field) {
        if (textOf(field).isEmpty()) {
            field.setError(getString(R.string.profile_required_field));
            return false;
        }
        return true;
    }

    private String textOf(TextInputEditText field) {
        return field.getText() != null ? field.getText().toString().trim() : "";
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnSubmit.setEnabled(!isLoading);
        btnSelectImage.setEnabled(!isLoading);
        etName.setEnabled(!isLoading);
        etDescription.setEnabled(!isLoading);
        etAddress.setEnabled(!isLoading);
        etCity.setEnabled(!isLoading);
        etGovernorate.setEnabled(!isLoading);
        etCapacity.setEnabled(!isLoading);
    }
}
