package com.example.nextgig.ui.detail;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nextgig.R;
import com.example.nextgig.data.EventRepository;
import com.example.nextgig.data.FavoriteDatabaseHelper;
import com.example.nextgig.model.Artist;
import com.example.nextgig.model.Event;
import com.example.nextgig.model.Venue;
import com.example.nextgig.ui.profile.ArtistProfileActivity;
import com.example.nextgig.ui.profile.VenueProfileActivity;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventDetailActivity extends AppCompatActivity {

    private String eventId;
    private ImageView btnDetailFavorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        eventId = getIntent().getStringExtra("event_id");
        Event event = EventRepository.getInstance().getEventById(eventId);

        ImageView ivEventPoster = findViewById(R.id.ivEventPoster);
        TextView tvConcertName = findViewById(R.id.tvConcertName);
        TextView tvArtist = findViewById(R.id.tvArtist);
        TextView tvDate = findViewById(R.id.tvDate);
        TextView tvVenue = findViewById(R.id.tvVenue);
        TextView tvPrice = findViewById(R.id.tvPrice);
        TextView tvDescription = findViewById(R.id.tvDescription);
        MaterialButton btnBook = findViewById(R.id.btnBook);
        btnDetailFavorite = findViewById(R.id.btnDetailFavorite);

        if (event != null) {
            EventRepository repo = EventRepository.getInstance();
            Artist artist = repo.getArtistById(event.getArtistId());
            Venue venue = repo.getVenueById(event.getVenueId());

            int posterResId = event.getImageResId() != 0 ? event.getImageResId() : R.drawable.ic_launcher_background;
            ivEventPoster.setImageResource(posterResId);

            tvConcertName.setText(event.getTitle());
            tvArtist.setText(artist != null ? artist.getName() + " (" + artist.getGenres() + ") — " + getString(R.string.view_artist_profile) : "");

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
        } else {
            tvConcertName.setText(R.string.event_not_found);
            btnBook.setEnabled(false);
            btnDetailFavorite.setEnabled(false);
        }

        btnBook.setOnClickListener(v -> Toast.makeText(this, R.string.book_ticket, Toast.LENGTH_SHORT).show());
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
