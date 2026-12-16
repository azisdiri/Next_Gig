package com.example.nextgig.ui.favorites;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nextgig.R;
import com.example.nextgig.data.EventRepository;
import com.example.nextgig.data.FavoriteDatabaseHelper;
import com.example.nextgig.model.Event;
import com.example.nextgig.ui.adapter.EventAdapter;
import com.example.nextgig.ui.detail.EventDetailActivity;

import java.util.ArrayList;
import java.util.List;

public class FavoritesFragment extends Fragment {

    private RecyclerView rvFavorites;
    private TextView tvFavoritesEmpty;
    private EventAdapter eventAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);

        rvFavorites = view.findViewById(R.id.rvFavorites);
        tvFavoritesEmpty = view.findViewById(R.id.tvFavoritesEmpty);

        rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));

        eventAdapter = new EventAdapter(new ArrayList<>(), event -> {
            Intent intent = new Intent(requireContext(), EventDetailActivity.class);
            intent.putExtra("event_id", event.getId());
            startActivity(intent);
        });

        eventAdapter.setOnFavoriteChangeListener(this::loadFavorites);

        rvFavorites.setAdapter(eventAdapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        if (getContext() == null) return;
        List<String> favIds = FavoriteDatabaseHelper.getInstance(requireContext()).getAllFavoriteEventIds();
        List<Event> favEvents = new ArrayList<>();
        EventRepository repo = EventRepository.getInstance();

        for (String id : favIds) {
            Event event = repo.getEventById(id);
            if (event != null) {
                favEvents.add(event);
            }
        }

        eventAdapter.updateData(favEvents);

        if (favEvents.isEmpty()) {
            rvFavorites.setVisibility(View.GONE);
            tvFavoritesEmpty.setVisibility(View.VISIBLE);
        } else {
            rvFavorites.setVisibility(View.VISIBLE);
            tvFavoritesEmpty.setVisibility(View.GONE);
        }
    }
}
