package com.example.plant_care.ui.activity_signup; // Keep your package name

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher; // Add this import
import androidx.activity.result.contract.ActivityResultContracts; // Add this import
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.plant_care.MainActivity;
import com.example.plant_care.R;
import com.google.android.gms.auth.api.signin.GoogleSignIn; // Add this import
import com.google.android.gms.auth.api.signin.GoogleSignInAccount; // Add this import
import com.google.android.gms.auth.api.signin.GoogleSignInClient; // Add this import
import com.google.android.gms.auth.api.signin.GoogleSignInOptions; // Add this import
import com.google.android.gms.common.api.ApiException; // Add this import
import com.google.android.gms.tasks.OnCompleteListener; // Add this import
import com.google.android.gms.tasks.Task; // Add this import
import com.google.firebase.auth.AuthCredential; // Add this import
import com.google.firebase.auth.AuthResult; // Add this import
import com.google.firebase.auth.FirebaseAuth; // Add this import
import com.google.firebase.auth.FirebaseUser; // Add this import
import com.google.firebase.auth.GoogleAuthProvider; // Add this import
// Don't forget to add the Google SignInButton in your XML if you want the branded button

public class activity_signin extends AppCompatActivity {
    private static final String TAG = "SignInActivity"; // For logging

    private EditText Email;
    private EditText Password;
    private Button signin_Button;
    private TextView sign_up_back;
    private LinearLayout googleSignInButton; // Declared Google Sign-In Button (or SignInButton from com.google.android.gms.common.SignInButton)


    private FirebaseAuth mAuth; // Firebase Authentication instance
    private GoogleSignInClient mGoogleSignInClient; // Google Sign-In client

    // ActivityResultLauncher for Google Sign-In intent
    private final ActivityResultLauncher<Intent> googleSignInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent data = result.getData();
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
                    try {
                        // Google Sign In was successful, authenticate with Firebase
                        GoogleSignInAccount account = task.getResult(ApiException.class);
                        Log.d(TAG, "firebaseAuthWithGoogle:id=" + account.getId());
                        firebaseAuthWithGoogle(account.getIdToken());
                    } catch (ApiException e) {
                        // Google Sign In failed, update UI appropriately
                        Log.w(TAG, "Google sign in failed", e);
                        Toast.makeText(activity_signin.this, "Google sign in failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // User cancelled the Google Sign-In flow (e.g., pressed back button)
                    Toast.makeText(activity_signin.this, "Google Sign In cancelled.", Toast.LENGTH_SHORT).show();
                }
            });


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signin);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Configure Google Sign In options
        // requestIdToken is crucial for Firebase Authentication
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id)) // This ID is in your google-services.json
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);


        Email = findViewById(R.id.email_in);
        Password = findViewById(R.id.password_in);
        signin_Button = findViewById(R.id.signin_Button);
        sign_up_back = findViewById(R.id.sign_up_here);
        googleSignInButton = findViewById(R.id.googleButton); // Initialize Google Sign-In Button


        // Set up listeners
        signin_Button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleEmailPasswordSignIn();
            }
        });

        sign_up_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate to the sign-up activity
                // Removed the Toast "Text clicked!" as it's not typically needed here.
                Intent intent = new Intent(activity_signin.this, activity_signup.class);
                startActivity(intent);
                // No finish() here, so user can go back to sign-in from sign-up if they change their mind
            }
        });

        googleSignInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signInWithGoogle();
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if(currentUser != null){

            startActivity(new Intent(activity_signin.this, MainActivity.class));
            finish(); // Finish this activity so user can't go back to login screen
        }
    }

    private void handleEmailPasswordSignIn() {
        String email = Email.getText().toString().trim();
        String password = Password.getText().toString().trim();

        // Basic client-side validation
        if (TextUtils.isEmpty(email)) {
            Email.setError("Email is required.");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            Password.setError("Password is required.");
            return;
        }


        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {

                        if (task.isSuccessful()) {
                            // Sign in success, update UI with the signed-in user's information
                            FirebaseUser user = mAuth.getCurrentUser();
                            Log.d(TAG, "Email/Password sign in successful: " + user.getEmail());
                            Toast.makeText(activity_signin.this, "Sign In successful. Welcome " + user.getEmail(), Toast.LENGTH_SHORT).show();

                            // Navigate to MainActivity
                            Intent intent = new Intent(activity_signin.this, MainActivity.class);
                            startActivity(intent);
                            finish(); // Prevent going back to sign-in
                        } else {
                            // If sign in fails, display a message to the user.
                            Log.w(TAG, "Email/Password sign in failed", task.getException());
                            Toast.makeText(activity_signin.this, "Authentication failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        googleSignInLauncher.launch(signInIntent); // Use the ActivityResultLauncher
    }

    private void firebaseAuthWithGoogle(String idToken) {
        // Build a Firebase credential from the Google ID token
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);

        // Sign in to Firebase with the Google credential
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {

                        if (task.isSuccessful()) {
                            // Sign in success, update UI with the signed-in user's information
                            FirebaseUser user = mAuth.getCurrentUser();
                            Log.d(TAG, "Firebase authentication with Google successful: " + user.getDisplayName());
                            Toast.makeText(activity_signin.this, "Google login successful: " + user.getDisplayName(), Toast.LENGTH_SHORT).show();

                            // Navigate to MainActivity
                            Intent intent = new Intent(activity_signin.this, MainActivity.class);
                            startActivity(intent);
                            finish(); // Prevent going back to sign-in
                        } else {
                            // If sign in fails, display a message to the user.
                            Log.w(TAG, "Firebase authentication with Google failed", task.getException());
                            Toast.makeText(activity_signin.this, "Firebase authentication with Google failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}