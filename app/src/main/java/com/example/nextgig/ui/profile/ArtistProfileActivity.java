package com.example.nextgig.ui.profile;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.nextgig.R;
import com.example.nextgig.data.EventRepository;
import com.example.nextgig.model.Artist;

public class ArtistProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_artist_profile);

        String artistId = getIntent().getStringExtra("artist_id");
        Artist artist = EventRepository.getInstance().getArtistById(artistId);

        ImageView ivArtist = findViewById(R.id.ivArtist);
        TextView tvArtistName = findViewById(R.id.tvArtistName);
        TextView tvArtistGenres = findViewById(R.id.tvArtistGenres);
        TextView tvArtistCity = findViewById(R.id.tvArtistCity);
        TextView tvArtistBio = findViewById(R.id.tvArtistBio);

        if (artist != null) {
            ivArtist.setImageResource(artist.getImageResId());
            tvArtistName.setText(artist.getName());
            tvArtistGenres.setText(artist.getGenres());
            tvArtistCity.setText(getString(R.string.artist_city) + artist.getCity());
            tvArtistBio.setText(artist.getDescription());
        }
    }
}
