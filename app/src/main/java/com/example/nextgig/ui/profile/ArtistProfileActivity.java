package com.example.nextgig.ui.profile;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.nextgig.R;
import com.example.nextgig.data.AuthRepository;
import com.example.nextgig.data.EventRepository;
import com.example.nextgig.data.FirestoreEventRepository;
import com.example.nextgig.model.Artist;
import com.example.nextgig.util.ImageUploadManager;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseUser;

public class ArtistProfileActivity extends AppCompatActivity {
    private Artist artist;
    private ImageView ivArtist;
    private MaterialButton btnChangeImage;
    private ProgressBar uploadProgress;

    private final ActivityResultLauncher<PickVisualMediaRequest> imagePicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) uploadImage(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_artist_profile);

        String artistId = getIntent().getStringExtra("artist_id");
        artist = EventRepository.getInstance().getArtistById(artistId);

        ivArtist = findViewById(R.id.ivArtist);
        btnChangeImage = findViewById(R.id.btnChangeArtistImage);
        uploadProgress = findViewById(R.id.uploadProgress);
        TextView tvArtistName = findViewById(R.id.tvArtistName);
        TextView tvArtistGenres = findViewById(R.id.tvArtistGenres);
        TextView tvArtistCity = findViewById(R.id.tvArtistCity);
        TextView tvArtistBio = findViewById(R.id.tvArtistBio);

        if (artist != null) {
            int fallbackResId = artist.getImageResId() != 0
                    ? artist.getImageResId() : R.drawable.ic_launcher_background;
            ImageUploadManager.load(ivArtist, artist.getImageUrl(), fallbackResId);
            tvArtistName.setText(artist.getName());
            tvArtistGenres.setText(artist.getGenresString());
            tvArtistCity.setText(getString(R.string.artist_city) + artist.getCity());
            tvArtistBio.setText(artist.getDescription());
            FirebaseUser user = AuthRepository.getInstance().getCurrentUser();
            if (user != null && user.getUid().equals(artist.getOwnerUid())) {
                btnChangeImage.setVisibility(View.VISIBLE);
                btnChangeImage.setOnClickListener(v -> imagePicker.launch(
                        new PickVisualMediaRequest.Builder()
                                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                                .build()));
            }
        }
    }

    private void uploadImage(Uri imageUri) {
        btnChangeImage.setEnabled(false);
        uploadProgress.setVisibility(View.VISIBLE);
        ImageUploadManager.upload(this, imageUri, "artists", new ImageUploadManager.UploadCallback() {
            @Override
            public void onProgress(int percent) {
                uploadProgress.setProgress(percent);
            }

            @Override
            public void onSuccess(String downloadUrl) {
                FirestoreEventRepository.getInstance().updateArtistImage(
                        artist.getId(), artist.getOwnerUid(), downloadUrl,
                        new FirestoreEventRepository.ImageUpdateCallback() {
                            @Override
                            public void onSuccess() {
                                EventRepository.getInstance().updateArtistImage(artist.getId(), downloadUrl);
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
            ImageUploadManager.load(ivArtist, imageUrl, R.drawable.ic_launcher_background);
            Toast.makeText(this, R.string.image_updated, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, getString(R.string.image_upload_failed, errorMessage), Toast.LENGTH_LONG).show();
        }
    }
}
