package com.example.plant_care; // Make sure this matches your project's actual package name!

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper; // Import Looper for the Handler constructor

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.plant_care.ui.activity_signup.activity_signup;

public class launcher extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this); // Enables edge-to-edge display
        setContentView(R.layout.activity_launcher); // Sets the layout for this splash screen activity

        // Corrected syntax for postDelayed:
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(launcher.this, activity_signup.class); // Create an intent to launch MainActivity
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
// Start MainActivity
                finish(); // Finish this launcher activity so the user can't navigate back to it
            }
        }, 3550); // <-- The delayMillis parameter goes here

        // Apply window insets for edge-to-edge display, assuming your activity_launcher.xml
        // has a root view with the ID "main".
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
