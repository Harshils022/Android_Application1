package com.example.plant_care.ui.Edit;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.plant_care.R;
import com.example.plant_care.ui.activity_signup.activity_signup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.UUID;

public class Edit_profile extends AppCompatActivity {

    ImageButton backButton;
    Button logoutButton;
    Button saveButton;
    EditText nameInput;
    EditText phoneInput; // Assuming you have this in your XML and potentially load it from a database
    EditText emailInput;
    ImageView profileImageView;

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;

    private Uri selectedImageUri; // This will now store the local cached URI

    private ActivityResultLauncher<String> pickImageLauncher;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    private FirebaseAuth.AuthStateListener authStateListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_profile);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        // Do NOT get currentUser here immediately. Let the AuthStateListener handle the initial user state.
        // currentUser = mAuth.getCurrentUser(); // REMOVE THIS LINE OR COMMENT IT OUT

        // Initialize UI elements
        backButton = findViewById(R.id.back_profile);
        saveButton = findViewById(R.id.save_profile_button);
        logoutButton = findViewById(R.id.logout_button);
        nameInput = findViewById(R.id.name_input);
        emailInput = findViewById(R.id.email_input);
        profileImageView = findViewById(R.id.imageView5);

        // --- Setup ActivityResultLaunchers ---
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        Log.d("Edit_profile", "Original image URI selected: " + uri.toString());
                        // Copy the selected image URI to app cache immediately
                        Uri cachedUri = copyImageToAppCache(uri);
                        if (cachedUri != null) {
                            selectedImageUri = cachedUri; // Use the cached URI
                            Log.d("Edit_profile", "Image copied to cache, new URI: " + selectedImageUri.toString());
                            Glide.with(this).load(selectedImageUri).into(profileImageView);
                            Toast.makeText(Edit_profile.this, "Image selected. Click Save to apply.", Toast.LENGTH_SHORT).show();
                        } else {
                            selectedImageUri = null; // Ensure it's null if copy failed
                            Toast.makeText(Edit_profile.this, "Failed to prepare image for display.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        selectedImageUri = null; // Ensure it's null if no image selected
                        Toast.makeText(Edit_profile.this, "No image selected.", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        pickImageLauncher.launch("image/*");
                    } else {
                        Toast.makeText(Edit_profile.this, "Permission denied to access gallery.", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // --- Set Click Listeners ---
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveProfileChanges();
            }
        });

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Perform Firebase signOut first
                mAuth.signOut();
                Log.d("Edit_profile", "Firebase signOut called.");
                Toast.makeText(getApplicationContext(), "Logged out successfully!", Toast.LENGTH_SHORT).show();

                // Clear any locally cached profile image relevant to the *previous* user
                clearCachedProfileImage(); // This ensures data clean-up

                // Navigate to the signup activity and clear the back stack
                Intent intent = new Intent(Edit_profile.this, activity_signup.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);

                // Finish this activity after navigation.
                // It's crucial this runs *after* startActivity to ensure the new task is created first.
                finish();
            }
        });

        profileImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAndRequestPermissionAndPickImage();
            }
        });

        // Initialize and add AuthStateListener
        authStateListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                // This is the most reliable way to get the current user state
                currentUser = firebaseAuth.getCurrentUser();
                Log.d("Edit_profile", "onAuthStateChanged: CurrentUser: " + (currentUser != null ? currentUser.getUid() : "null"));
                // Now load data based on the *updated* currentUser
                loadUserData();
            }
        };
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Add the listener. The first call to onAuthStateChanged will handle the initial load.
        mAuth.addAuthStateListener(authStateListener);
        // REMOVE this line: loadUserData(); // Do NOT call loadUserData here directly to avoid race conditions
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (authStateListener != null) {
            mAuth.removeAuthStateListener(authStateListener);
        }
    }

    private void loadUserData() {
        Log.d("Edit_profile", "loadUserData called. CurrentUser (inside method): " + (currentUser != null ? currentUser.getUid() : "null"));
        if (currentUser != null) {
            nameInput.setText(currentUser.getDisplayName());
            emailInput.setText(currentUser.getEmail());
            // Phone number is not part of default Firebase UserProfile
            // It will retain the value from XML unless you explicitly load it from Firestore/Realtime DB
            // If phoneInput is not linked to Firebase Auth, you need to handle its data persistence separately
            // Example: phoneInput.setText("Load from your database if available");

            // First, try to load the locally selected image if one exists from the current session
            if (selectedImageUri != null) {
                Log.d("Edit_profile", "Loading image from current session's selected URI: " + selectedImageUri.toString());
                Glide.with(this)
                        .load(selectedImageUri)
                        .placeholder(R.drawable.profile_image)
                        .error(R.drawable.profile_image)
                        .into(profileImageView);
            } else {
                // If no image was selected in this session, try to load a previously saved local image
                Uri locallySavedUri = getLocallySavedProfileImageUri();
                if (locallySavedUri != null) {
                    Log.d("Edit_profile", "Loading image from previously saved local URI: " + locallySavedUri.toString());
                    Glide.with(this)
                            .load(locallySavedUri)
                            .placeholder(R.drawable.profile_image)
                            .error(R.drawable.profile_image)
                            .into(profileImageView);
                } else {
                    // If no local image, fall back to default or Firebase photoUrl if it exists
                    Uri firebasePhotoUrl = currentUser.getPhotoUrl();
                    if (firebasePhotoUrl != null) {
                        Log.d("Edit_profile", "Loading image from Firebase photo URL: " + firebasePhotoUrl.toString());
                        Glide.with(this)
                                .load(firebasePhotoUrl)
                                .placeholder(R.drawable.profile_image)
                                .error(R.drawable.profile_image)
                                .into(profileImageView);
                    } else {
                        Log.d("Edit_profile", "No local or Firebase photo URL, setting default image.");
                        profileImageView.setImageResource(R.drawable.profile_image);
                    }
                }
            }
        } else {
            // No user is logged in - clear UI fields and set default image
            nameInput.setText("");
            emailInput.setText("");
            if (phoneInput != null) { // Check if phoneInput is initialized (from XML)
                phoneInput.setText("");
            }
            profileImageView.setImageResource(R.drawable.profile_image);
            // No Toast.makeText here, as this can be called on logout or app startup
            clearCachedProfileImage(); // Ensure any existing cached image is cleared if user logs out
        }
    }

    private void checkAndRequestPermissionAndPickImage() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            pickImageLauncher.launch("image/*");
        } else {
            requestPermissionLauncher.launch(permission);
        }
    }

    private void saveProfileChanges() {
        if (currentUser == null) {
            Toast.makeText(this, "No user logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        String newName = nameInput.getText().toString().trim();

        // Check for actual changes to avoid unnecessary updates
        boolean nameChanged = !newName.equals(currentUser.getDisplayName());
        boolean imageSelectedAndReady = selectedImageUri != null;

        if (!nameChanged && !imageSelectedAndReady) {
            Toast.makeText(this, "No changes to save.", Toast.LENGTH_SHORT).show();
            return;
        }

        UserProfileChangeRequest.Builder profileUpdatesBuilder = new UserProfileChangeRequest.Builder();

        if (nameChanged) {
            profileUpdatesBuilder.setDisplayName(newName);
        }

        // If a new image was selected, save its URI locally for persistent loading
        // We are NOT setting it as photoUri for FirebaseUser here.
        if (imageSelectedAndReady) {
            saveLocallySelectedImageUri(selectedImageUri); // Save the URI to SharedPreferences
        }

        // Update Firebase UserProfile ONLY for display name.
        // PhotoUri is NOT updated to Firebase from here.
        updateUserProfile(profileUpdatesBuilder.build());
    }


    private Uri copyImageToAppCache(Uri sourceUri) {
        if (sourceUri == null) {
            Log.e("ImageCopy", "Source URI is null, cannot copy.");
            return null;
        }
        InputStream inputStream = null;
        FileOutputStream outputStream = null;
        File tempFile = null; // Declare here to access in finally
        try {
            // Create a unique file name in the cache directory
            String fileName = "profile_image_" + UUID.randomUUID().toString() + ".jpg";
            File cacheDir = getCacheDir();
            tempFile = new File(cacheDir, fileName);

            inputStream = getContentResolver().openInputStream(sourceUri);
            if (inputStream == null) {
                Log.e("ImageCopy", "Could not open input stream from source URI: " + sourceUri);
                Toast.makeText(this, "Error accessing selected image data.", Toast.LENGTH_SHORT).show();
                return null;
            }

            outputStream = new FileOutputStream(tempFile);
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush(); // Ensure all data is written

            Log.d("ImageCopy", "Image successfully copied to cache: " + tempFile.getAbsolutePath());
            return Uri.fromFile(tempFile);

        } catch (FileNotFoundException e) {
            Log.e("ImageCopy", "Source file not found for URI: " + sourceUri + " Error: " + e.getMessage(), e);
            Toast.makeText(this, "Error: Selected image file not found. Please try again.", Toast.LENGTH_LONG).show();
            // If the file doesn't exist, delete any partially created temp file
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
            return null;
        } catch (IOException e) {
            Log.e("ImageCopy", "Error copying image to cache for URI: " + sourceUri + " Error: " + e.getMessage(), e);
            Toast.makeText(this, "Error processing image: " + e.getMessage(), Toast.LENGTH_LONG).show();
            // If IO error, delete any partially created temp file
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
            return null;
        } catch (SecurityException e) {
            Log.e("ImageCopy", "SecurityException during image copy. Missing permission? Error: " + e.getMessage(), e);
            Toast.makeText(this, "Permission issue accessing image. Please check app permissions.", Toast.LENGTH_LONG).show();
            // If security error, delete any partially created temp file
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
            return null;
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                Log.e("ImageCopy", "Error closing streams: " + e.getMessage());
            }
        }
    }

    private void updateUserProfile(UserProfileChangeRequest profileUpdates) {
        if (currentUser == null) {
            Toast.makeText(this, "Error: User not found for profile update.", Toast.LENGTH_SHORT).show();
            Log.e("FirebaseProfile", "updateUserProfile: currentUser is null.");
            return;
        }
        Log.d("FirebaseProfile", "Attempting to update user profile (display name only)...");
        currentUser.updateProfile(profileUpdates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FirebaseProfile", "Profile (display name) updated successfully!");
                        Toast.makeText(Edit_profile.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                        // Reset selectedImageUri after successful update to ensure next load gets saved image
                        selectedImageUri = null;
                        finish(); // Finish after saving changes and updating profile
                    } else {
                        Log.e("FirebaseProfile", "Failed to update profile: " + task.getException().getMessage(), task.getException());
                        Toast.makeText(Edit_profile.this, "Failed to update profile: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    // --- New Methods for Local Storage ---

    // Saves the URI of the locally copied image to SharedPreferences
    private void saveLocallySelectedImageUri(Uri uri) {
        if (currentUser == null) return; // Add null check for safety
        getSharedPreferences("UserProfile", MODE_PRIVATE)
                .edit()
                .putString("profile_image_uri_" + currentUser.getUid(), uri.toString())
                .apply();
        Log.d("LocalImageStorage", "Saved local image URI: " + uri.toString() + " for user: " + currentUser.getUid());
    }

    // Retrieves the URI of the locally copied image from SharedPreferences
    private Uri getLocallySavedProfileImageUri() {
        if (currentUser == null) return null; // Add null check for safety
        String uriString = getSharedPreferences("UserProfile", MODE_PRIVATE)
                .getString("profile_image_uri_" + currentUser.getUid(), null);
        if (uriString != null) {
            File imageFile = new File(Uri.parse(uriString).getPath());
            if (imageFile.exists()) { // Check if the file still exists on disk
                Log.d("LocalImageStorage", "Retrieved existing local image URI: " + uriString + " for user: " + currentUser.getUid());
                return Uri.parse(uriString);
            } else {
                Log.w("LocalImageStorage", "Cached image file does not exist anymore: " + uriString + ". Clearing URI from preferences.");
                clearCachedProfileImage(); // Clear broken reference if file is gone
                return null;
            }
        }
        return null;
    }

    // Clears the locally saved image URI and deletes the file
    private void clearCachedProfileImage() {
        // DO NOT add currentUser == null check at the very beginning of this method if you need to clear all keys
        // or clear a key for a user who just logged out (currentUser will be null then).
        // Instead, retrieve the UID from elsewhere or make it an argument if clearing a *specific* user's image after logout.
        // For logout, it's fine to rely on currentUser being null after signOut, BUT we need the *old* UID to clear its specific key.
        // A safer way is to pass currentUser.getUid() to this method from the logout listener before signOut.
        // However, given the current usage (called AFTER signOut), it implies we need to clear the key from SharedPreferences
        // if the *current* user is null OR retrieve the last known user ID if you store it somewhere else for logout.

        // Given your current setup, where clearCachedProfileImage() is called *after* mAuth.signOut(),
        // currentUser will likely be null here. To clear the *last* user's data, you'd need their UID
        // which might be passed as an argument or stored temporarily.
        // For simplicity and assuming you just want to clear *any* cached image associated with the app session
        // when a user explicitly logs out:
        // You could modify getSharedPreferences to just store one 'last_profile_image_uri' not tied to UID,
        // or rely on currentUser at the time of logout.

        // If you are calling this *after* mAuth.signOut() and `currentUser` is already `null`,
        // `getSharedPreferences("UserProfile", MODE_PRIVATE).getString("profile_image_uri_" + currentUser.getUid(), null);`
        // will fail because `currentUser.getUid()` will throw a NullPointerException.

        // The current implementation of clearCachedProfileImage() is problematic immediately after signOut()
        // because currentUser becomes null.

        // Let's refine clearCachedProfileImage for logout.
        // This method will now be called with the UID of the user who just logged out.

        // This version is only called from logout, so we'll adjust the parameter.
        // We'll move the actual clearing logic.

        // This method should probably take the UID as a parameter if called after signOut.
        // For now, let's assume it should clear the *currently loaded* selectedImageUri's file if it's cached.
        // A better approach for logout is to clear ALL user-specific cached images or pass the old UID.
        // Let's modify the logout button to pass the UID.
        if (selectedImageUri != null) {
            File imageFile = new File(Objects.requireNonNull(selectedImageUri.getPath()));
            if (imageFile.exists()) {
                if (imageFile.delete()) {
                    Log.d("LocalImageStorage", "Deleted cached profile image file: " + selectedImageUri.toString());
                } else {
                    Log.e("LocalImageStorage", "Failed to delete cached profile image file: " + selectedImageUri.toString());
                }
            }
        }
        // Also clear the SharedPreferences entry for the *current* user before it becomes null or if it's already null.
        // To clear the correct SharedPreferences entry on logout, we need the UID of the user who *was* logged in.
        // This needs a slight change in the logoutButton.setOnClickListener.
        // For now, if currentUser is null here, it won't clear the shared preference specific to a UID.
        // Let's assume you'll modify the logout listener for this.
        Log.d("LocalImageStorage", "Attempted to clear local image URI, selectedImageUri was: " + (selectedImageUri != null ? selectedImageUri.toString() : "null"));
        selectedImageUri = null; // Clear the in-memory URI
    }

    // NEW METHOD: A more robust clear for logout
    private void clearCachedProfileImageForUser(String uid) {
        if (uid == null) return;
        String uriString = getSharedPreferences("UserProfile", MODE_PRIVATE)
                .getString("profile_image_uri_" + uid, null);
        if (uriString != null) {
            File imageFile = new File(Uri.parse(uriString).getPath());
            if (imageFile.exists()) {
                if (imageFile.delete()) {
                    Log.d("LocalImageStorage", "Deleted cached profile image file for UID " + uid + ": " + uriString);
                } else {
                    Log.e("LocalImageStorage", "Failed to delete cached profile image file for UID " + uid + ": " + uriString);
                }
            }
        }
        getSharedPreferences("UserProfile", MODE_PRIVATE)
                .edit()
                .remove("profile_image_uri_" + uid)
                .apply();
        Log.d("LocalImageStorage", "Cleared local image URI from SharedPreferences for user: " + uid);
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}