package com.example.nextgig.data;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AuthRepository {
    private static final String TAG = "NextGigAuth";
    private static AuthRepository instance;
    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore firestore;

    public interface AuthCallback {
        void onSuccess();
        void onError(String errorMessage);
    }

    public interface ProfileCallback {
        void onSuccess(Map<String, Object> profileData);
        void onNotFound();
        void onError(String errorMessage);
    }

    private AuthRepository() {
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
    }

    public static synchronized AuthRepository getInstance() {
        if (instance == null) {
            instance = new AuthRepository();
        }
        return instance;
    }

    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    public void login(String email, String password, AuthCallback callback) {
        Log.d(TAG, "login() started for email: " + email);
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    Log.d(TAG, "login() success. UID: " + (authResult.getUser() != null ? authResult.getUser().getUid() : "null"));
                    callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "login() failed: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Login failed");
                });
    }

    public void logout() {
        Log.d(TAG, "logout() invoked");
        firebaseAuth.signOut();
    }

    public void register(String displayName, String email, String password, String role, AuthCallback callback) {
        Log.d(TAG, "register() started for email: " + email + ", role: " + role);
        if ("admin".equalsIgnoreCase(role)) {
            Log.w(TAG, "register() rejected: Admin registration attempt.");
            callback.onError("Admin registration is not allowed.");
            return;
        }

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user != null) {
                        String uid = user.getUid();
                        Log.d(TAG, "createUserWithEmailAndPassword success. UID: " + uid);
                        Map<String, Object> profileData = new HashMap<>();
                        profileData.put("uid", uid);
                        profileData.put("displayName", displayName);
                        profileData.put("email", email);
                        profileData.put("role", role);
                        profileData.put("createdAt", FieldValue.serverTimestamp());

                        Log.d(TAG, "Starting Firestore user profile .set() for UID: " + uid);
                        firestore.collection("users").document(uid)
                                .set(profileData)
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "Firestore user profile .set() success for UID: " + uid);
                                    callback.onSuccess();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Firestore user profile .set() failed for UID: " + uid + ", error: " + e.getMessage(), e);
                                    callback.onError("Account created, but profile could not be saved: " + e.getMessage());
                                });
                    } else {
                        Log.e(TAG, "createUserWithEmailAndPassword returned null user.");
                        callback.onError("User creation failed.");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "createUserWithEmailAndPassword failed: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Registration failed");
                });
    }

    public void getUserProfile(String uid, ProfileCallback callback) {
        Log.d(TAG, "getUserProfile() started for UID: " + uid);
        if (uid == null) {
            Log.w(TAG, "getUserProfile() aborted: UID is null");
            callback.onError("User ID is null");
            return;
        }

        firestore.collection("users").document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Log.d(TAG, "getUserProfile() success for UID: " + uid);
                        callback.onSuccess(documentSnapshot.getData());
                    } else {
                        Log.w(TAG, "getUserProfile() failed: Profile document not found for UID: " + uid);
                        callback.onNotFound();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "getUserProfile() failed for UID: " + uid + ", error: " + e.getMessage(), e);
                    callback.onError(e.getMessage() != null ? e.getMessage() : "Failed to load profile");
                });
    }
}
