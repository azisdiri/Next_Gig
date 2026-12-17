package com.example.nextgig.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nextgig.R;
import com.example.nextgig.data.EventRepository;
import com.example.nextgig.data.FavoriteDatabaseHelper;
import com.example.nextgig.model.Artist;
import com.example.nextgig.model.Event;
import com.example.nextgig.model.Venue;
import com.example.nextgig.util.ImageUploadManager;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface OnEventClickListener {
        void onEventClick(Event event);
    }

    public interface OnFavoriteChangeListener {
        void onFavoriteChanged();
    }

    private final List<Event> eventList;
    private final OnEventClickListener listener;
    private OnFavoriteChangeListener favoriteChangeListener;

    public EventAdapter(List<Event> eventList, OnEventClickListener listener) {
        this.eventList = eventList;
        this.listener = listener;
    }

    public void setOnFavoriteChangeListener(OnFavoriteChangeListener listener) {
        this.favoriteChangeListener = listener;
    }

    public void updateData(List<Event> newEvents) {
        this.eventList.clear();
        this.eventList.addAll(newEvents);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = eventList.get(position);
        Context context = holder.itemView.getContext();
        EventRepository repo = EventRepository.getInstance();
        Artist artist = repo.getArtistById(event.getArtistId());
        Venue venue = repo.getVenueById(event.getVenueId());

        int posterResId = event.getImageResId() != 0 ? event.getImageResId() : R.drawable.ic_launcher_background;
        ImageUploadManager.load(holder.ivEventPoster, event.getImageUrl(), posterResId);

        holder.tvTitle.setText(event.getTitle());
        holder.tvArtist.setText(artist != null ? artist.getName() : "");

        String venueText = (venue != null) ? venue.getName() + " — " + venue.getCity() : "";
        holder.tvVenue.setText(venueText);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String dateStr = sdf.format(new Date(event.getStartTimeMillis()));
        holder.tvDate.setText(dateStr);

        FavoriteDatabaseHelper dbHelper = FavoriteDatabaseHelper.getInstance(context);
        boolean isFav = dbHelper.isFavorite(event.getId());
        updateFavoriteIcon(holder.btnFavorite, isFav);

        holder.btnFavorite.setOnClickListener(v -> {
            boolean currentFav = dbHelper.isFavorite(event.getId());
            if (currentFav) {
                dbHelper.removeFavorite(event.getId());
                updateFavoriteIcon(holder.btnFavorite, false);
                Toast.makeText(context, R.string.favorite_removed, Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.addFavorite(event.getId());
                updateFavoriteIcon(holder.btnFavorite, true);
                Toast.makeText(context, R.string.favorite_added, Toast.LENGTH_SHORT).show();
            }
            if (favoriteChangeListener != null) {
                favoriteChangeListener.onFavoriteChanged();
            }
        });

        holder.btnDetails.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEventClick(event);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEventClick(event);
            }
        });
    }

    private void updateFavoriteIcon(ImageView imageView, boolean isFavorite) {
        imageView.setImageResource(R.drawable.ic_nav_favorites);
        imageView.setColorFilter(isFavorite ? 0xFFFF4081 : 0xFF888888);
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        ImageView ivEventPoster;
        TextView tvTitle, tvArtist, tvVenue, tvDate;
        MaterialButton btnDetails;
        ImageView btnFavorite;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            ivEventPoster = itemView.findViewById(R.id.ivEventPoster);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvArtist = itemView.findViewById(R.id.tvItemArtist);
            tvVenue = itemView.findViewById(R.id.tvItemVenue);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            btnDetails = itemView.findViewById(R.id.btnItemDetails);
            btnFavorite = itemView.findViewById(R.id.btnItemFavorite);
        }
    }
}
