package com.example.plant_care.ui.Profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
// ViewModelProvider is not needed if you remove ProfileViewModel
// import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.plant_care.R;
import com.example.plant_care.databinding.FragmentProfile2Binding;
import com.example.plant_care.ui.Edit.Edit_profile;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.io.File; // Required for checking if the local file exists

public class ProfileFragment extends Fragment {

    private FragmentProfile2Binding binding;
    private FirebaseAuth mAuth;
    private FirebaseAuth.AuthStateListener authStateListener;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        // Removed ProfileViewModel instantiation as it's not directly used for this logic
        // ProfileViewModel profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        binding = FragmentProfile2Binding.inflate(inflater, container, false);
        View root = binding.getRoot();

        mAuth = FirebaseAuth.getInstance();

        // Initialize AuthStateListener
        authStateListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                // This will be called whenever the user's sign-in state changes
                // or their profile data (like display name or photo URL) is refreshed/updated.
                updateUIWithUserData(firebaseAuth.getCurrentUser());
            }
        };

        binding.edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), Edit_profile.class);
                startActivity(intent);
            }
        });

        // Initial call to load data if user is already logged in when fragment is created
        // This is handled by onStart now, which attaches the listener and triggers updateUIWithUserData
        return root;
    }

    @Override
    public void onStart() {
        super.onStart();
        // Add the AuthStateListener here to ensure it's active when the fragment is visible
        mAuth.addAuthStateListener(authStateListener);
        // Also explicitly call updateUIWithUserData in onStart, as the listener might not fire immediately
        // if the user is already logged in and no state change occurs.
        updateUIWithUserData(mAuth.getCurrentUser());
    }

    @Override
    public void onStop() {
        super.onStop();
        if (authStateListener != null) {
            mAuth.removeAuthStateListener(authStateListener); // Detach the listener when the fragment stops
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // Helper method to update UI with Firebase user data and local image
    private void updateUIWithUserData(FirebaseUser currentUser) {
        TextView userNameTextView = binding.userNameTextView;
        TextView userEmailTextView = binding.userEmailTextView;
        ImageView profileImageView = binding.photo; // Reference to your ImageView with ID "photo"

        if (currentUser != null) {
            // Get Name
            String displayName = currentUser.getDisplayName();
            if (displayName != null && !displayName.isEmpty()) {
                userNameTextView.setText(displayName);
            } else {
                userNameTextView.setText("User Name Not Set");
            }

            // Get Email
            String email = currentUser.getEmail();
            if (email != null && !email.isEmpty()) {
                userEmailTextView.setText(email);
            } else {
                userEmailTextView.setText("Email Not Available");
            }

            // --- Load Profile Image: Prioritize local cache, then Firebase PhotoUrl, then default ---
            Uri locallySavedUri = getLocallySavedProfileImageUri(currentUser);

            if (locallySavedUri != null) {
                Log.d("ProfileFragment", "Loading image from locally saved URI: " + locallySavedUri.toString());
                Glide.with(this)
                        .load(locallySavedUri)
                        .placeholder(R.drawable.profile_image) // Show default while loading
                        .error(R.drawable.profile_image)     // Show default if error occurs
                        .into(profileImageView);
            } else {
                // If no local image, try to load from Firebase photoUrl (if previously set)
                Uri firebasePhotoUrl = currentUser.getPhotoUrl();
                if (firebasePhotoUrl != null) {
                    Log.d("ProfileFragment", "Loading image from Firebase photo URL: " + firebasePhotoUrl.toString());
                    Glide.with(this)
                            .load(firebasePhotoUrl)
                            .placeholder(R.drawable.profile_image)
                            .error(R.drawable.profile_image)
                            .into(profileImageView);
                } else {
                    Log.d("ProfileFragment", "No local or Firebase photo URL, setting default image.");
                    profileImageView.setImageResource(R.drawable.profile_image); // Set default if no photo URL
                }
            }

        } else {
            // No user logged in
            Toast.makeText(getContext(), "No user logged in. Please log in.", Toast.LENGTH_LONG).show();
            userNameTextView.setText("Guest User");
            userEmailTextView.setText("No Email");
            profileImageView.setImageResource(R.drawable.profile_image); // Set default image
        }
    }

    /**
     * Retrieves the URI of the locally copied image from SharedPreferences for the given user.
     * Checks if the file still exists on disk.
     * @param currentUser The current FirebaseUser.
     * @return Uri of the locally saved image, or null if not found or file does not exist.
     */
    private Uri getLocallySavedProfileImageUri(FirebaseUser currentUser) {
        if (currentUser == null || getContext() == null) return null; // Ensure context is not null in a Fragment
        String uriString = requireContext().getSharedPreferences("UserProfile", requireContext().MODE_PRIVATE)
                .getString("profile_image_uri_" + currentUser.getUid(), null);
        if (uriString != null) {
            File imageFile = new File(Uri.parse(uriString).getPath());
            if (imageFile.exists()) {
                Log.d("LocalImageStorage", "ProfileFragment: Retrieved existing local image URI: " + uriString + " for user: " + currentUser.getUid());
                return Uri.parse(uriString);
            } else {
                Log.w("LocalImageStorage", "ProfileFragment: Cached image file does not exist anymore: " + uriString + ". Clearing URI from preferences.");
                // Clear the broken reference from SharedPreferences
                requireContext().getSharedPreferences("UserProfile", requireContext().MODE_PRIVATE)
                        .edit()
                        .remove("profile_image_uri_" + currentUser.getUid())
                        .apply();
                return null;
            }
        }
        return null;
    }
}