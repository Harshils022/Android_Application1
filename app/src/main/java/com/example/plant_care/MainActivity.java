package com.example.plant_care;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI; // This import is not strictly needed if only using setOnItemSelectedListener directly

import com.example.plant_care.databinding.ActivityMainBinding;
import com.example.plant_care.ui.activity_signup.activity_signin;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private FirebaseAuth mAuth;
    private NavController navController;

    // Keys for passing FAB coordinates are no longer needed for NotificationsFragment,
    // but kept here if you use them elsewhere. Can be removed if not.
    public static final String ARG_CX = "reveal_cx";
    public static final String ARG_CY = "reveal_cy";

    // Define the order of your bottom navigation tabs (left to right)
    private final List<Integer> tabOrder = Arrays.asList(
            R.id.navigation_home,
            R.id.navigation_dashboard,
            R.id.navigation_notifications, // Scan/Notifications fragment
            R.id.navigation_save,
            R.id.navigation_profile
    );

    // private int currentTabIndex = -1; // No longer needed for animations, can be removed

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please sign in to continue.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, activity_signin.class);
            startActivity(intent);
            finish();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat windowInsetsController =
                new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        windowInsetsController.setAppearanceLightStatusBars(true);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_activity_main);

        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();

            BottomNavigationView navView = binding.navView;

            // Define your top-level destinations
            AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.navigation_home, R.id.navigation_dashboard, R.id.navigation_save, R.id.navigation_profile, R.id.navigation_notifications)
                    .build();

            navView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                // Build NavOptions with no animations
                NavOptions noAnimOptions = new NavOptions.Builder()
                        .setEnterAnim(0) // No enter animation
                        .setExitAnim(0)  // No exit animation
                        .setPopEnterAnim(0) // No pop enter animation
                        .setPopExitAnim(0)  // No pop exit animation
                        .setLaunchSingleTop(true) // Keep this for efficiency if fragment is already on top
                        .build();

                // Check if the current destination is the same as the selected item
                if (navController.getCurrentDestination() != null && itemId == navController.getCurrentDestination().getId()) {
                    // If re-selecting the current tab, simply navigate without popping
                    navController.navigate(itemId, null, noAnimOptions);
                } else {
                    // Otherwise, navigate normally with no animations
                    navController.navigate(itemId, null, noAnimOptions);
                }
                return true;
            });

            // This listener ensures the correct tab is checked if navigation happens via other means (e.g., deep link)
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                if (destination.getId() != navView.getSelectedItemId()) {
                    try {
                        navView.getMenu().findItem(destination.getId()).setChecked(true);
                    } catch (Exception e) {
                        Log.w("MainActivity", "Destination ID " + destination.getId() + " not found in BottomNavigationView menu.");
                    }
                }
                // currentTabIndex is no longer needed for animation logic, can be removed.
                // currentTabIndex = tabOrder.indexOf(destination.getId());
            });


            binding.fabScan.setOnClickListener(v -> {
                // No need to get FAB coordinates here anymore,
                // as NotificationsFragment calculates reveal origin locally.

                if (navController.getCurrentDestination() == null ||
                        navController.getCurrentDestination().getId() != R.id.navigation_notifications) {

                    // NavOptions with no animations for FAB click
                    NavOptions fabNavOptions = new NavOptions.Builder()
                            .setEnterAnim(0) // No enter animation
                            .setExitAnim(0)  // No exit animation
                            .setPopEnterAnim(0) // No pop enter animation
                            .setPopExitAnim(0)  // No pop exit animation
                            .setPopUpTo(navController.getGraph().getStartDestinationId(), false) // Keep this to clear back stack if desired
                            .setLaunchSingleTop(true)
                            .build();

                    // Navigate to Notifications fragment. No arguments are needed for reveal coordinates.
                    navController.navigate(R.id.navigation_notifications, null, fabNavOptions);
                    binding.navView.setSelectedItemId(R.id.navigation_notifications);
                } else {
                    Toast.makeText(MainActivity.this, "Already on Scan screen.", Toast.LENGTH_SHORT).show();
                }
            });


        } else {
            Log.e("MainActivity", "NavHostFragment with ID R.id.nav_host_fragment_activity_main not found!");
            Toast.makeText(this, "Navigation setup failed. Please contact support.", Toast.LENGTH_LONG).show();
        }
    }




}