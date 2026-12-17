package com.example.nextgig.ui.explore;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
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
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExploreFragment extends Fragment {

    private EditText etSearch;
    private Spinner spinnerGenre;
    private Spinner spinnerCity;
    private MaterialButton btnReset;
    private RecyclerView rvExploreEvents;
    private TextView tvEmptyState;
    private ProgressBar progressBar;
    private EventAdapter eventAdapter;

    private List<String> genreList;
    private List<String> cityList;
    private List<Event> exploreEvents = new ArrayList<>();
    private boolean eventsLoaded;

    private boolean isInitializingSpinners = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore, container, false);

        etSearch = view.findViewById(R.id.etSearch);
        spinnerGenre = view.findViewById(R.id.spinnerGenre);
        spinnerCity = view.findViewById(R.id.spinnerCity);
        btnReset = view.findViewById(R.id.btnReset);
        rvExploreEvents = view.findViewById(R.id.rvExploreEvents);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        progressBar = view.findViewById(R.id.progressBar);

        rvExploreEvents.setLayoutManager(new LinearLayoutManager(requireContext()));

        eventAdapter = new EventAdapter(new ArrayList<>(), event -> {
            Intent intent = new Intent(requireContext(), EventDetailActivity.class);
            intent.putExtra("event_id", event.getId());
            startActivity(intent);
        });
        rvExploreEvents.setAdapter(eventAdapter);

        setupSpinners();
        setupListeners();
        isInitializingSpinners = false;

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadExploreData();
    }

    private void loadExploreData() {
        if (!isAdded() || getView() == null) return;

        eventsLoaded = false;
        showLoading(true);

        FirestoreEventRepository.getInstance().getArtists(new FirestoreEventRepository.ArtistsCallback() {
            @Override
            public void onSuccess(List<Artist> artists, int skippedCount) {
                if (!isAdded() || getView() == null) return;
                EventRepository.getInstance().addArtists(artists);
                refreshFiltersAfterProfileLoad();
            }

            @Override
            public void onError(String errorMessage) {
                // Non-fatal, handled by fallback
            }
        });

        FirestoreEventRepository.getInstance().getVenues(new FirestoreEventRepository.VenuesCallback() {
            @Override
            public void onSuccess(List<Venue> venues, int skippedCount) {
                if (!isAdded() || getView() == null) return;
                EventRepository.getInstance().addVenues(venues);
                refreshFiltersAfterProfileLoad();
            }

            @Override
            public void onError(String errorMessage) {
                // Non-fatal, handled by fallback
            }
        });

        FirestoreEventRepository.getInstance().getPublishedEvents(new FirestoreEventRepository.EventsCallback() {
            @Override
            public void onSuccess(List<Event> events, int skippedCount) {
                if (!isAdded() || getView() == null) return;
                showLoading(false);

                exploreEvents = new ArrayList<>(events);
                eventsLoaded = true;
                EventRepository.getInstance().addEvents(events);
                setupSpinners();
                applyFilters();
            }

            @Override
            public void onError(String errorMessage) {
                if (!isAdded() || getView() == null) return;
                showLoading(false);

                // Fallback to local mock data
                exploreEvents = EventRepository.getInstance().getAllEvents();
                eventsLoaded = true;
                setupSpinners();
                applyFilters();

                Toast.makeText(requireContext(), R.string.fallback_mock_notice, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
        if (isLoading && eventAdapter.getItemCount() == 0) {
            if (rvExploreEvents != null) {
                rvExploreEvents.setVisibility(View.GONE);
            }
        }
    }

    private void setupSpinners() {
        if (!isAdded() || getContext() == null) return;
        EventRepository repo = EventRepository.getInstance();

        isInitializingSpinners = true;

        String selectedGenre = spinnerGenre.getSelectedItem() != null
                ? spinnerGenre.getSelectedItem().toString() : null;
        List<String> availableGenres = new ArrayList<>();
        for (Event event : exploreEvents) {
            String genre = event.getGenre();
            if (genre != null && !genre.isEmpty() && !availableGenres.contains(genre)) {
                availableGenres.add(genre);
            }
        }
        genreList = new ArrayList<>();
        if (availableGenres.isEmpty()) {
            genreList.add(getString(R.string.no_genres_available));
        } else {
            genreList.add(getString(R.string.all_genres));
            genreList.addAll(availableGenres);
        }

        ArrayAdapter<String> genreAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, genreList);
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGenre.setAdapter(genreAdapter);
        spinnerGenre.setEnabled(!availableGenres.isEmpty());
        if (selectedGenre != null && genreList.contains(selectedGenre)) {
            spinnerGenre.setSelection(genreList.indexOf(selectedGenre));
        }

        String selectedCity = spinnerCity.getSelectedItem() != null
                ? spinnerCity.getSelectedItem().toString() : null;
        List<String> availableCities = new ArrayList<>();
        for (Event event : exploreEvents) {
            Venue venue = repo.getVenueById(event.getVenueId());
            if (venue != null) {
                String city = venue.getCity();
                if (city != null && !city.isEmpty() && !availableCities.contains(city)) {
                    availableCities.add(city);
                }
            }
        }
        cityList = new ArrayList<>();
        if (availableCities.isEmpty()) {
            cityList.add(getString(R.string.no_cities_available));
        } else {
            cityList.add(getString(R.string.all_cities));
            cityList.addAll(availableCities);
        }

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, cityList);
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCity.setAdapter(cityAdapter);
        spinnerCity.setEnabled(!availableCities.isEmpty());
        if (selectedCity != null && cityList.contains(selectedCity)) {
            spinnerCity.setSelection(cityList.indexOf(selectedCity));
        }

        isInitializingSpinners = false;
    }

    private void refreshFiltersAfterProfileLoad() {
        if (!eventsLoaded || !isAdded() || getView() == null) return;
        setupSpinners();
        applyFilters();
    }

    private void setupListeners() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        AdapterView.OnItemSelectedListener spinnerListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!isInitializingSpinners) {
                    applyFilters();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinnerGenre.setOnItemSelectedListener(spinnerListener);
        spinnerCity.setOnItemSelectedListener(spinnerListener);

        btnReset.setOnClickListener(v -> resetFilters());
    }

    private void applyFilters() {
        if (!isAdded() || getView() == null) return;
        String query = etSearch.getText() != null ? etSearch.getText().toString() : "";

        int genrePos = spinnerGenre.getSelectedItemPosition();
        String genre = (genrePos > 0 && genrePos < genreList.size()) ? genreList.get(genrePos) : null;

        int cityPos = spinnerCity.getSelectedItemPosition();
        String city = (cityPos > 0 && cityPos < cityList.size()) ? cityList.get(cityPos) : null;

        List<Event> filtered = new ArrayList<>();
        String lowerQuery = query.trim().toLowerCase(Locale.ROOT);
        EventRepository repo = EventRepository.getInstance();
        for (Event event : exploreEvents) {
            boolean matchesQuery = lowerQuery.isEmpty();
            if (!matchesQuery) {
                Artist artist = repo.getArtistById(event.getArtistId());
                matchesQuery = event.getTitle().toLowerCase(Locale.ROOT).contains(lowerQuery)
                        || (artist != null && artist.getName().toLowerCase(Locale.ROOT).contains(lowerQuery));
            }

            boolean matchesGenre = genre == null || genre.isEmpty()
                    || event.getGenre().equalsIgnoreCase(genre);
            Venue venue = repo.getVenueById(event.getVenueId());
            boolean matchesCity = city == null || city.isEmpty()
                    || (venue != null && venue.getCity().equalsIgnoreCase(city));

            if (matchesQuery && matchesGenre && matchesCity) {
                filtered.add(event);
            }
        }
        eventAdapter.updateData(filtered);

        if (filtered.isEmpty()) {
            rvExploreEvents.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvExploreEvents.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    private void resetFilters() {
        isInitializingSpinners = true;
        etSearch.setText("");
        spinnerGenre.setSelection(0);
        spinnerCity.setSelection(0);
        isInitializingSpinners = false;

        applyFilters();
    }
}
