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
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nextgig.R;
import com.example.nextgig.data.EventRepository;
import com.example.nextgig.model.Event;
import com.example.nextgig.ui.adapter.EventAdapter;
import com.example.nextgig.ui.detail.EventDetailActivity;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ExploreFragment extends Fragment {

    private EditText etSearch;
    private Spinner spinnerGenre;
    private Spinner spinnerCity;
    private MaterialButton btnReset;
    private RecyclerView rvExploreEvents;
    private TextView tvEmptyState;
    private EventAdapter eventAdapter;

    private List<String> genreList;
    private List<String> cityList;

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

        rvExploreEvents.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<Event> allEvents = EventRepository.getInstance().getAllEvents();
        eventAdapter = new EventAdapter(allEvents, event -> {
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
        if (eventAdapter != null) {
            applyFilters();
        }
    }

    private void setupSpinners() {
        EventRepository repo = EventRepository.getInstance();

        genreList = new ArrayList<>();
        genreList.add(getString(R.string.all_genres));
        genreList.addAll(repo.getAvailableGenres());

        ArrayAdapter<String> genreAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, genreList);
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGenre.setAdapter(genreAdapter);

        cityList = new ArrayList<>();
        cityList.add(getString(R.string.all_cities));
        cityList.addAll(repo.getAvailableCities());

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, cityList);
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCity.setAdapter(cityAdapter);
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
        String query = etSearch.getText() != null ? etSearch.getText().toString() : "";

        int genrePos = spinnerGenre.getSelectedItemPosition();
        String genre = (genrePos > 0 && genrePos < genreList.size()) ? genreList.get(genrePos) : null;

        int cityPos = spinnerCity.getSelectedItemPosition();
        String city = (cityPos > 0 && cityPos < cityList.size()) ? cityList.get(cityPos) : null;

        List<Event> filtered = EventRepository.getInstance().searchAndFilter(query, genre, city);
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

        List<Event> allEvents = EventRepository.getInstance().getAllEvents();
        eventAdapter.updateData(allEvents);
        rvExploreEvents.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);
    }
}
