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
import com.example.nextgig.data.EventRepository;
import com.example.nextgig.data.FirestoreEventRepository;
import com.example.nextgig.model.Artist;
import com.example.nextgig.model.Venue;
import com.example.nextgig.ui.auth.LoginActivity;
import com.example.nextgig.ui.auth.RegisterActivity;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private LinearLayout layoutLoggedOut, layoutLoggedIn;
    private TextView tvDisplayName, tvEmail, tvRole, tvRoleDescription, tvRoleProfileStatus;
    private MaterialButton btnRoleProfileAction, btnCreateEvent;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        layoutLoggedOut = view.findViewById(R.id.layoutLoggedOut);
        layoutLoggedIn = view.findViewById(R.id.layoutLoggedIn);
        tvDisplayName = view.findViewById(R.id.tvDisplayName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvRole = view.findViewById(R.id.tvRole);
        tvRoleDescription = view.findViewById(R.id.tvRoleDescription);
        tvRoleProfileStatus = view.findViewById(R.id.tvRoleProfileStatus);
        btnRoleProfileAction = view.findViewById(R.id.btnRoleProfileAction);
        btnCreateEvent = view.findViewById(R.id.btnCreateEvent);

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
            clearAccountInfo();
            updateUI();
            Toast.makeText(requireContext(), R.string.logged_out_toast, Toast.LENGTH_SHORT).show();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateUI();
    }

    private void clearAccountInfo() {
        tvDisplayName.setText("");
        tvEmail.setText("");
        tvRole.setText("");
        tvRoleDescription.setText("");
        tvRoleProfileStatus.setVisibility(View.GONE);
        btnRoleProfileAction.setVisibility(View.GONE);
        btnCreateEvent.setVisibility(View.GONE);
    }

    private void updateUI() {
        if (getContext() == null) return;
        FirebaseUser currentUser = AuthRepository.getInstance().getCurrentUser();
        if (currentUser == null) {
            clearAccountInfo();
            layoutLoggedOut.setVisibility(View.VISIBLE);
            layoutLoggedIn.setVisibility(View.GONE);
        } else {
            layoutLoggedOut.setVisibility(View.GONE);
            layoutLoggedIn.setVisibility(View.VISIBLE);

            String requestUid = currentUser.getUid();
            tvEmail.setText(getString(R.string.label_email) + currentUser.getEmail());
            tvDisplayName.setText(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : getString(R.string.profile_user_default));
            tvRole.setText(getString(R.string.label_role) + getString(R.string.profile_loading));
            tvRoleDescription.setText("");
            tvRoleProfileStatus.setVisibility(View.GONE);
            btnRoleProfileAction.setVisibility(View.GONE);
            btnCreateEvent.setVisibility(View.GONE);

            AuthRepository.getInstance().getUserProfile(requestUid, new AuthRepository.ProfileCallback() {
                @Override
                public void onSuccess(Map<String, Object> profileData) {
                    if (!isAdded() || getView() == null) return;
                    FirebaseUser latestUser = AuthRepository.getInstance().getCurrentUser();
                    if (latestUser == null || !requestUid.equals(latestUser.getUid())) {
                        return; // Stale callback ignored
                    }

                    if (profileData == null) {
                        tvRole.setText(getString(R.string.profile_error_invalid_role));
                        tvRoleDescription.setText("");
                        tvRoleProfileStatus.setVisibility(View.GONE);
                        btnRoleProfileAction.setVisibility(View.GONE);
                        btnCreateEvent.setVisibility(View.GONE);
                        return;
                    }

                    String name = (String) profileData.get("displayName");
                    String role = (String) profileData.get("role");
                    if (name != null) {
                        tvDisplayName.setText(name);
                    }

                    if (role == null || (!role.equals("public") && !role.equals("musician") && !role.equals("venue_owner"))) {
                        tvRole.setText(getString(R.string.profile_error_invalid_role));
                        tvRoleDescription.setText("");
                        tvRoleProfileStatus.setVisibility(View.GONE);
                        btnRoleProfileAction.setVisibility(View.GONE);
                        btnCreateEvent.setVisibility(View.GONE);
                        return;
                    }

                    int roleResId;
                    switch (role) {
                        case "musician":
                            roleResId = R.string.role_musician;
                            tvRoleDescription.setText(R.string.role_desc_musician);
                            break;
                        case "venue_owner":
                            roleResId = R.string.role_venue;
                            tvRoleDescription.setText(R.string.role_desc_venue);
                            break;
                        case "public":
                        default:
                            roleResId = R.string.role_public;
                            tvRoleDescription.setText(R.string.role_desc_public);
                            break;
                    }

                    tvRole.setText(getString(R.string.label_role) + getString(roleResId));
                    if ("musician".equals(role)) {
                        loadOwnedArtistProfile(requestUid);
                    } else if ("venue_owner".equals(role)) {
                        loadOwnedVenueProfile(requestUid);
                    } else {
                        tvRoleProfileStatus.setVisibility(View.GONE);
                        btnRoleProfileAction.setVisibility(View.GONE);
                        btnCreateEvent.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onNotFound() {
                    if (!isAdded() || getView() == null) return;
                    FirebaseUser latestUser = AuthRepository.getInstance().getCurrentUser();
                    if (latestUser == null || !requestUid.equals(latestUser.getUid())) {
                        return;
                    }
                    tvRole.setText(getString(R.string.profile_error_missing_doc));
                    tvRoleDescription.setText("");
                    tvRoleProfileStatus.setVisibility(View.GONE);
                    btnRoleProfileAction.setVisibility(View.GONE);
                    btnCreateEvent.setVisibility(View.GONE);
                }

                @Override
                public void onError(String errorMessage) {
                    if (!isAdded() || getView() == null) return;
                    FirebaseUser latestUser = AuthRepository.getInstance().getCurrentUser();
                    if (latestUser == null || !requestUid.equals(latestUser.getUid())) {
                        return;
                    }

                    tvRole.setText(getString(R.string.profile_loading_error));
                    tvRoleDescription.setText("");
                    tvRoleProfileStatus.setVisibility(View.GONE);
                    btnRoleProfileAction.setVisibility(View.GONE);
                    btnCreateEvent.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), R.string.profile_loading_error, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void loadOwnedArtistProfile(String ownerUid) {
        tvRoleProfileStatus.setText(R.string.profile_checking);
        tvRoleProfileStatus.setVisibility(View.VISIBLE);
        btnRoleProfileAction.setVisibility(View.GONE);
        btnCreateEvent.setVisibility(View.GONE);
        FirestoreEventRepository.getInstance().getArtistsByOwner(ownerUid,
                new FirestoreEventRepository.ArtistsCallback() {
                    @Override
                    public void onSuccess(List<Artist> artists, int skippedCount) {
                        if (!isCurrentUser(ownerUid)) return;
                        if (artists.isEmpty()) {
                            tvRoleProfileStatus.setText(R.string.artist_profile_prompt);
                            showProfileAction(R.string.submit_artist_profile, () ->
                                    startActivity(new Intent(requireContext(), ArtistProfileSubmissionActivity.class)));
                        } else {
                            Artist artist = artists.get(0);
                            EventRepository.getInstance().addArtist(artist);
                            tvRoleProfileStatus.setText(R.string.profile_already_submitted);
                            showProfileAction(R.string.view_artist_profile, () -> {
                                Intent intent = new Intent(requireContext(), ArtistProfileActivity.class);
                                intent.putExtra("artist_id", artist.getId());
                                startActivity(intent);
                            });
                            Artist verifiedArtist = null;
                            for (Artist ownedArtist : artists) {
                                if ("verified".equals(ownedArtist.getVerificationStatus())) {
                                    EventRepository.getInstance().addArtist(ownedArtist);
                                    verifiedArtist = ownedArtist;
                                    break;
                                }
                            }
                            if (verifiedArtist != null) {
                                showCreateEventAction();
                            }
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        showProfileLoadError(ownerUid, errorMessage);
                    }
                });
    }

    private void loadOwnedVenueProfile(String ownerUid) {
        tvRoleProfileStatus.setText(R.string.profile_checking);
        tvRoleProfileStatus.setVisibility(View.VISIBLE);
        btnRoleProfileAction.setVisibility(View.GONE);
        btnCreateEvent.setVisibility(View.GONE);
        FirestoreEventRepository.getInstance().getVenuesByOwner(ownerUid,
                new FirestoreEventRepository.VenuesCallback() {
                    @Override
                    public void onSuccess(List<Venue> venues, int skippedCount) {
                        if (!isCurrentUser(ownerUid)) return;
                        if (venues.isEmpty()) {
                            tvRoleProfileStatus.setText(R.string.venue_profile_prompt);
                            showProfileAction(R.string.submit_venue_profile, () ->
                                    startActivity(new Intent(requireContext(), VenueProfileSubmissionActivity.class)));
                        } else {
                            Venue venue = venues.get(0);
                            EventRepository.getInstance().addVenue(venue);
                            tvRoleProfileStatus.setText(R.string.profile_already_submitted);
                            showProfileAction(R.string.view_venue_profile, () -> {
                                Intent intent = new Intent(requireContext(), VenueProfileActivity.class);
                                intent.putExtra("venue_id", venue.getId());
                                startActivity(intent);
                            });
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        showProfileLoadError(ownerUid, errorMessage);
                    }
                });
    }

    private boolean isCurrentUser(String ownerUid) {
        if (!isAdded() || getView() == null) return false;
        FirebaseUser currentUser = AuthRepository.getInstance().getCurrentUser();
        return currentUser != null && ownerUid.equals(currentUser.getUid());
    }

    private void showProfileLoadError(String ownerUid, String errorMessage) {
        if (!isCurrentUser(ownerUid)) return;
        tvRoleProfileStatus.setText(R.string.profile_loading_error);
        tvRoleProfileStatus.setVisibility(View.VISIBLE);
        btnRoleProfileAction.setVisibility(View.GONE);
        btnCreateEvent.setVisibility(View.GONE);
        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show();
    }

    private void showProfileAction(int labelResId, Runnable action) {
        btnRoleProfileAction.setText(labelResId);
        btnRoleProfileAction.setOnClickListener(v -> action.run());
        btnRoleProfileAction.setVisibility(View.VISIBLE);
    }

    private void showCreateEventAction() {
        btnCreateEvent.setText(R.string.create_event);
        btnCreateEvent.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CreateEventActivity.class)));
        btnCreateEvent.setVisibility(View.VISIBLE);
    }
}
