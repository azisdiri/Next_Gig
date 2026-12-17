package com.example.nextgig.ui.profile;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.ImageView;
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

import java.util.ArrayList;
import java.util.List;

public class ArtistProfileSubmissionActivity extends AppCompatActivity {

    private TextInputEditText etName;
    private TextInputEditText etDescription;
    private TextInputEditText etGenres;
    private TextInputEditText etCity;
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
        setContentView(R.layout.activity_artist_profile_submission);

        etName = findViewById(R.id.etArtistName);
        etDescription = findViewById(R.id.etArtistDescription);
        etGenres = findViewById(R.id.etArtistGenres);
        etCity = findViewById(R.id.etArtistCity);
        btnSubmit = findViewById(R.id.btnSubmitArtistProfile);
        btnSelectImage = findViewById(R.id.btnSelectArtistImage);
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
        String name = textOf(etName);
        if (name.isEmpty()) {
            etName.setError(getString(R.string.profile_required_field));
            return;
        }

        List<String> genres = new ArrayList<>();
        String rawGenres = textOf(etGenres);
        if (!rawGenres.isEmpty()) {
            for (String genre : rawGenres.split(",")) {
                String trimmed = genre.trim();
                if (!trimmed.isEmpty() && !genres.contains(trimmed)) {
                    genres.add(trimmed);
                }
            }
        }

        submitting = true;
        setLoading(true);
        if (selectedImageUri != null) {
            uploadProgress.setVisibility(View.VISIBLE);
            ImageUploadManager.upload(this, selectedImageUri, "artists",
                    new ImageUploadManager.UploadCallback() {
                        @Override
                        public void onProgress(int percent) {
                            uploadProgress.setProgress(percent);
                        }

                        @Override
                        public void onSuccess(String downloadUrl) {
                            uploadProgress.setVisibility(View.GONE);
                            saveProfile(name, genres, downloadUrl);
                        }

                        @Override
                        public void onError(String message) {
                            uploadProgress.setVisibility(View.GONE);
                            submitting = false;
                            setLoading(false);
                            Toast.makeText(ArtistProfileSubmissionActivity.this,
                                    getString(R.string.image_upload_failed, message), Toast.LENGTH_LONG).show();
                        }
                    });
        } else {
            saveProfile(name, genres, null);
        }
    }

    private void saveProfile(String name, List<String> genres, String imageUrl) {
        FirestoreEventRepository.getInstance().createArtistProfile(
                name,
                textOf(etDescription),
                genres,
                textOf(etCity),
                imageUrl,
                new FirestoreEventRepository.ProfileSubmissionCallback() {
                    @Override
                    public void onSuccess(String profileId) {
                        Toast.makeText(ArtistProfileSubmissionActivity.this,
                                R.string.profile_submission_success, Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onAlreadyExists() {
                        Toast.makeText(ArtistProfileSubmissionActivity.this,
                                R.string.profile_already_submitted, Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        submitting = false;
                        setLoading(false);
                        Toast.makeText(ArtistProfileSubmissionActivity.this,
                                getString(R.string.profile_submission_failed, errorMessage), Toast.LENGTH_LONG).show();
                    }
                });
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
        etGenres.setEnabled(!isLoading);
        etCity.setEnabled(!isLoading);
    }
}
