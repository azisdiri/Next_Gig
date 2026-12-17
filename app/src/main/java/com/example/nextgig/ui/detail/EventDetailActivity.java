package com.example.nextgig.ui.detail;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nextgig.R;
import com.example.nextgig.data.EventRepository;
import com.example.nextgig.data.FirestoreEventRepository;
import com.example.nextgig.data.FavoriteDatabaseHelper;
import com.example.nextgig.model.Artist;
import com.example.nextgig.model.Event;
import com.example.nextgig.model.Venue;
import com.example.nextgig.util.ImageUploadManager;
import com.example.nextgig.ui.profile.ArtistProfileActivity;
import com.example.nextgig.ui.profile.VenueProfileActivity;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventDetailActivity extends AppCompatActivity {

    private String eventId;
    private ImageView btnDetailFavorite;
    private TextView tvConcertName, tvArtist, tvDate, tvVenue, tvPrice, tvDescription;
    private ImageView ivEventPoster;
    private MaterialButton btnBook;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        eventId = getIntent().getStringExtra("event_id");

        ivEventPoster = findViewById(R.id.ivEventPoster);
        tvConcertName = findViewById(R.id.tvConcertName);
        tvArtist = findViewById(R.id.tvArtist);
        tvDate = findViewById(R.id.tvDate);
        tvVenue = findViewById(R.id.tvVenue);
        tvPrice = findViewById(R.id.tvPrice);
        tvDescription = findViewById(R.id.tvDescription);
        btnBook = findViewById(R.id.btnBook);
        btnDetailFavorite = findViewById(R.id.btnDetailFavorite);

        // 1. First check mock/cached EventRepository
        Event event = EventRepository.getInstance().getEventById(eventId);
        if (event != null) {
            bindEventDetails(event);
        } else {
            // 2. Fetch from Firestore if not found locally
            fetchEventFromFirestore(eventId);
        }

        btnBook.setOnClickListener(v -> Toast.makeText(this, R.string.book_ticket, Toast.LENGTH_SHORT).show());
    }

    private void fetchEventFromFirestore(String id) {
        FirestoreEventRepository.getInstance().getEventById(id, new FirestoreEventRepository.EventCallback() {
            @Override
            public void onSuccess(Event event) {
                if (isFinishing() || isDestroyed()) return;
                EventRepository.getInstance().addEvent(event);

                // Fetch associated artist and venue
                fetchAssociatedProfiles(event);
            }

            @Override
            public void onNotFound() {
                if (isFinishing() || isDestroyed()) return;
                showNotFoundError();
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing() || isDestroyed()) return;
                showNotFoundError();
            }
        });
    }

    private void fetchAssociatedProfiles(Event event) {
        EventRepository repo = EventRepository.getInstance();
        Artist cachedArtist = repo.getArtistById(event.getArtistId());
        Venue cachedVenue = repo.getVenueById(event.getVenueId());

        final boolean[] artistReady = {cachedArtist != null};
        final boolean[] venueReady = {cachedVenue != null};

        if (artistReady[0] && venueReady[0]) {
            bindEventDetails(event);
            return;
        }

        if (!artistReady[0]) {
            FirestoreEventRepository.getInstance().getArtistById(event.getArtistId(), new FirestoreEventRepository.ArtistCallback() {
                @Override
                public void onSuccess(Artist artist) {
                    if (isFinishing() || isDestroyed()) return;
                    repo.addArtist(artist);
                    artistReady[0] = true;
                    if (artistReady[0] && venueReady[0]) {
                        bindEventDetails(event);
                    }
                }

                @Override
                public void onNotFound() {
                    if (isFinishing() || isDestroyed()) return;
                    artistReady[0] = true;
                    if (artistReady[0] && venueReady[0]) {
                        bindEventDetails(event);
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    if (isFinishing() || isDestroyed()) return;
                    artistReady[0] = true;
                    if (artistReady[0] && venueReady[0]) {
                        bindEventDetails(event);
                    }
                }
            });
        }

        if (!venueReady[0]) {
            FirestoreEventRepository.getInstance().getVenueById(event.getVenueId(), new FirestoreEventRepository.VenueCallback() {
                @Override
                public void onSuccess(Venue venue) {
                    if (isFinishing() || isDestroyed()) return;
                    repo.addVenue(venue);
                    venueReady[0] = true;
                    if (artistReady[0] && venueReady[0]) {
                        bindEventDetails(event);
                    }
                }

                @Override
                public void onNotFound() {
                    if (isFinishing() || isDestroyed()) return;
                    venueReady[0] = true;
                    if (artistReady[0] && venueReady[0]) {
                        bindEventDetails(event);
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    if (isFinishing() || isDestroyed()) return;
                    venueReady[0] = true;
                    if (artistReady[0] && venueReady[0]) {
                        bindEventDetails(event);
                    }
                }
            });
        }
    }

    private void bindEventDetails(Event event) {
        EventRepository repo = EventRepository.getInstance();
        Artist artist = repo.getArtistById(event.getArtistId());
        Venue venue = repo.getVenueById(event.getVenueId());

        int posterResId = event.getImageResId() != 0 ? event.getImageResId() : R.drawable.ic_launcher_background;
        ImageUploadManager.load(ivEventPoster, event.getImageUrl(), posterResId);

        tvConcertName.setText(event.getTitle());
        tvArtist.setText(artist != null ? artist.getName() + " (" + artist.getGenresString() + ") — " + getString(R.string.view_artist_profile) : "");

        if (artist != null) {
            tvArtist.setOnClickListener(v -> {
                Intent intent = new Intent(this, ArtistProfileActivity.class);
                intent.putExtra("artist_id", artist.getId());
                startActivity(intent);
            });
        }

        SimpleDateFormat sdf = new SimpleDateFormat("EEEE dd MMMM yyyy, HH:mm", Locale.getDefault());
        String dateStr = sdf.format(new Date(event.getStartTimeMillis()));
        tvDate.setText(dateStr);

        String venueStr = (venue != null) ? venue.getName() + ", " + venue.getAddress() + ", " + venue.getCity() + " — " + getString(R.string.view_venue_profile) : "";
        tvVenue.setText(venueStr);

        if (venue != null) {
            tvVenue.setOnClickListener(v -> {
                Intent intent = new Intent(this, VenueProfileActivity.class);
                intent.putExtra("venue_id", venue.getId());
                startActivity(intent);
            });
        }

        String priceStr = getString(R.string.price_label) + event.getPriceTnd() + " TND";
        tvPrice.setText(priceStr);

        tvDescription.setText(event.getDescription());

        FavoriteDatabaseHelper dbHelper = FavoriteDatabaseHelper.getInstance(this);
        boolean isFav = dbHelper.isFavorite(eventId);
        updateFavoriteIcon(isFav);

        btnDetailFavorite.setOnClickListener(v -> {
            boolean currentFav = dbHelper.isFavorite(eventId);
            if (currentFav) {
                dbHelper.removeFavorite(eventId);
                updateFavoriteIcon(false);
                Toast.makeText(this, R.string.favorite_removed, Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.addFavorite(eventId);
                updateFavoriteIcon(true);
                Toast.makeText(this, R.string.favorite_added, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showNotFoundError() {
        tvConcertName.setText(R.string.event_not_found);
        btnBook.setEnabled(false);
        btnDetailFavorite.setEnabled(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (eventId != null && btnDetailFavorite != null) {
            boolean isFav = FavoriteDatabaseHelper.getInstance(this).isFavorite(eventId);
            updateFavoriteIcon(isFav);
        }
    }

    private void updateFavoriteIcon(boolean isFavorite) {
        btnDetailFavorite.setImageResource(R.drawable.ic_nav_favorites);
        btnDetailFavorite.setColorFilter(isFavorite ? 0xFFFF4081 : 0xFF888888);
    }
}
