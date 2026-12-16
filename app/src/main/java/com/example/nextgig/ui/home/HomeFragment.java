package com.example.nextgig.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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

import java.util.List;

public class HomeFragment extends Fragment {

    private EventAdapter eventAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        RecyclerView rvHomeEvents = view.findViewById(R.id.rvHomeEvents);
        rvHomeEvents.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<Event> upcomingEvents = EventRepository.getInstance().getUpcomingEvents();
        eventAdapter = new EventAdapter(upcomingEvents, event -> {
            Intent intent = new Intent(requireContext(), EventDetailActivity.class);
            intent.putExtra("event_id", event.getId());
            startActivity(intent);
        });
        rvHomeEvents.setAdapter(eventAdapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (eventAdapter != null) {
            List<Event> upcomingEvents = EventRepository.getInstance().getUpcomingEvents();
            eventAdapter.updateData(upcomingEvents);
        }
    }
}
