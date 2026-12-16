package com.example.nextgig.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.nextgig.R;
import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {

    private int currentRoleIndex = 0;
    private final int[] roleStrings = {
            R.string.role_public,
            R.string.role_musician,
            R.string.role_venue
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView tvRoleDisplay = view.findViewById(R.id.tvRoleDisplay);
        MaterialButton btnSwitchRole = view.findViewById(R.id.btnSwitchRole);

        btnSwitchRole.setOnClickListener(v -> {
            currentRoleIndex = (currentRoleIndex + 1) % roleStrings.length;
            tvRoleDisplay.setText(roleStrings[currentRoleIndex]);
            Toast.makeText(requireContext(), getString(roleStrings[currentRoleIndex]), Toast.LENGTH_SHORT).show();
        });

        return view;
    }
}
