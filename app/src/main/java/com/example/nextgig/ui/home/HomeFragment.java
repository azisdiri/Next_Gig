package com.example.nextgig.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nextgig.R;
import com.example.nextgig.data.EventRepository;
import com.example.nextgig.data.FirestoreEventRepository;
import com.example.nextgig.model.Artist;
import com.example.nextgig.model.Event;
import com.example.nextgig.model.Venue;
import com.example.nextgig.ui.adapter.EventAdapter;
import com.example.nextgig.ui.detail.EventDetailActivity;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private static final String TAG = "NextGigHome";
    private EventAdapter eventAdapter;
    private RecyclerView rvHomeEvents;
    private ProgressBar progressBar;
    private TextView tvStatusMessage;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        rvHomeEvents = view.findViewById(R.id.rvHomeEvents);
        progressBar = view.findViewById(R.id.progressBar);
        tvStatusMessage = view.findViewById(R.id.tvStatusMessage);

        rvHomeEvents.setLayoutManager(new LinearLayoutManager(requireContext()));

        eventAdapter = new EventAdapter(new ArrayList<>(), event -> {
            Intent intent = new Intent(requireContext(), EventDetailActivity.class);
            intent.putExtra("event_id", event.getId());
            startActivity(intent);
        });
        rvHomeEvents.setAdapter(eventAdapter);

        loadHomeData();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHomeData();
    }

    private void loadHomeData() {
        if (!isAdded() || getView() == null) return;

        showLoading(true);

        // Pre-fetch artists and venues to cache in EventRepository for adapter lookup
        FirestoreEventRepository.getInstance().getArtists(new FirestoreEventRepository.ArtistsCallback() {
            @Override
            public void onSuccess(List<Artist> artists, int skippedCount) {
                if (!isAdded() || getView() == null) return;
                EventRepository.getInstance().addArtists(artists);
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Failed to pre-fetch artists: " + errorMessage);
            }
        });

        FirestoreEventRepository.getInstance().getVenues(new FirestoreEventRepository.VenuesCallback() {
            @Override
            public void onSuccess(List<Venue> venues, int skippedCount) {
                if (!isAdded() || getView() == null) return;
                EventRepository.getInstance().addVenues(venues);
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "Failed to pre-fetch venues: " + errorMessage);
            }
        });

        // Fetch upcoming published events (limit 10)
        FirestoreEventRepository.getInstance().getUpcomingPublishedEvents(10, new FirestoreEventRepository.EventsCallback() {
            @Override
            public void onSuccess(List<Event> events, int skippedCount) {
                if (!isAdded() || getView() == null) return;
                showLoading(false);

                EventRepository.getInstance().addEvents(events);

                if (events.isEmpty()) {
                    rvHomeEvents.setVisibility(View.GONE);
                    tvStatusMessage.setText(R.string.no_events_home);
                    tvStatusMessage.setVisibility(View.VISIBLE);
                } else {
                    tvStatusMessage.setVisibility(View.GONE);
                    rvHomeEvents.setVisibility(View.VISIBLE);
                    eventAdapter.updateData(events);
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded() || getView() == null) return;
                showLoading(false);
                Log.e(TAG, "Firestore getUpcomingPublishedEvents error: " + errorMessage);

                // Fallback to mock EventRepository upcoming events
                List<Event> fallbackEvents = EventRepository.getInstance().getUpcomingEvents();
                tvStatusMessage.setVisibility(View.GONE);
                rvHomeEvents.setVisibility(View.VISIBLE);
                eventAdapter.updateData(fallbackEvents);

                Toast.makeText(requireContext(), R.string.fallback_mock_notice, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
        if (isLoading && eventAdapter.getItemCount() == 0) {
            if (tvStatusMessage != null) {
                tvStatusMessage.setText(R.string.loading_events);
                tvStatusMessage.setVisibility(View.VISIBLE);
            }
            if (rvHomeEvents != null) {
                rvHomeEvents.setVisibility(View.GONE);
            }
        } else if (!isLoading) {
            if (tvStatusMessage != null && tvStatusMessage.getText().toString().equals(getString(R.string.loading_events))) {
                tvStatusMessage.setVisibility(View.GONE);
            }
        }
    }
}
