package com.example.nextgig.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.nextgig.R;
import com.example.nextgig.data.AuthRepository;
import com.example.nextgig.ui.auth.LoginActivity;
import com.example.nextgig.ui.auth.RegisterActivity;
import com.google.firebase.auth.FirebaseUser;
import com.google.android.material.button.MaterialButton;

import java.util.Map;

public class ProfileFragment extends Fragment {

    private LinearLayout layoutLoggedOut, layoutLoggedIn;
    private TextView tvDisplayName, tvEmail, tvRole;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        layoutLoggedOut = view.findViewById(R.id.layoutLoggedOut);
        layoutLoggedIn = view.findViewById(R.id.layoutLoggedIn);
        tvDisplayName = view.findViewById(R.id.tvDisplayName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvRole = view.findViewById(R.id.tvRole);

        MaterialButton btnLogin = view.findViewById(R.id.btnLogin);
        MaterialButton btnRegister = view.findViewById(R.id.btnRegister);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);

        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            startActivity(intent);
        });

        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), RegisterActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            AuthRepository.getInstance().logout();
            updateUI();
            Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateUI();
    }

    private void updateUI() {
        if (getContext() == null) return;
        FirebaseUser currentUser = AuthRepository.getInstance().getCurrentUser();
        if (currentUser == null) {
            layoutLoggedOut.setVisibility(View.VISIBLE);
            layoutLoggedIn.setVisibility(View.GONE);
        } else {
            layoutLoggedOut.setVisibility(View.GONE);
            layoutLoggedIn.setVisibility(View.VISIBLE);

            tvEmail.setText(getString(R.string.label_email) + currentUser.getEmail());
            tvDisplayName.setText(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "User");
            tvRole.setText(getString(R.string.label_role) + "Loading...");

            AuthRepository.getInstance().getUserProfile(currentUser.getUid(), new AuthRepository.ProfileCallback() {
                @Override
                public void onSuccess(Map<String, Object> profileData) {
                    if (isAdded() && profileData != null) {
                        String name = (String) profileData.get("displayName");
                        String role = (String) profileData.get("role");
                        if (name != null) {
                            tvDisplayName.setText(name);
                        }
                        tvRole.setText(getString(R.string.label_role) + (role != null ? role : "public"));
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    if (isAdded()) {
                        tvRole.setText(getString(R.string.label_role) + "public");
                    }
                }
            });
        }
    }
}
