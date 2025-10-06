package com.example.plant_care.ui.des;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.plant_care.R;
import com.example.plant_care.ui.MyGarden.AppDatabase;
import com.example.plant_care.ui.MyGarden.Plant;
import com.example.plant_care.ui.MyGarden.PlantDao;
import com.squareup.picasso.Picasso;

public class des_my extends AppCompatActivity {

    private static final String TAG = "DesMyActivity";
    private TextView plantNameTextView;
    private TextView plantDescriptionTextView;
    private TextView plantHeightTextView;
    private ImageView plantImageView;
    private ImageButton backButton;
    private TextView scienceNameTextView;
    private TextView waterTextView;
    private TextView lightTextView;
    private TextView humidTextView;

    private Button notification_button;

    // Class members to hold current plant data
    private String currentPlantCommonName;
    private String currentPlantImageUrl;
    private String currentPlantDescription;
    private String currentPlantHeight;
    private String currentPlantScienceName;
    private String currentPlantWaterCare;
    private String currentPlantLightCare;
    private String currentPlantHumidity;

    private PlantDao plantDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Ensure this layout exists and contains the correct IDs.
        // If your layout is named 'description.xml', change it here.
        setContentView(R.layout.des_mygarden);

        // Initialize Room Database DAO
        plantDao = AppDatabase.getDatabase(getApplicationContext()).plantDao();

        // Initialize views
        plantNameTextView = findViewById(R.id.plantDescriptionTextView); // Assuming this is for the main common name
        plantDescriptionTextView = findViewById(R.id.desc_plant);
        plantImageView = findViewById(R.id.image_data);
        backButton = findViewById(R.id.back_desc);
        plantHeightTextView = findViewById(R.id.height);
        scienceNameTextView = findViewById(R.id.plantScienceNameTextView);
        waterTextView = findViewById(R.id.water);
        lightTextView = findViewById(R.id.light);
        humidTextView = findViewById(R.id.humid);
        notification_button = findViewById(R.id.notification);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            currentPlantCommonName = extras.getString("PLANT_COMMON_NAME", "Unknown Plant");
            plantNameTextView.setText(currentPlantCommonName);
            Log.d(TAG, "Common Name: " + currentPlantCommonName);

            currentPlantImageUrl = extras.getString("PLANT_IMAGE_URL", "");
            if (!currentPlantImageUrl.isEmpty()) {
                Picasso.get().load(currentPlantImageUrl).placeholder(R.drawable.ic_launcher_background).error(R.drawable.ic_launcher_background).into(plantImageView);
                Log.d(TAG, "Image URL: " + currentPlantImageUrl);
            } else {
                plantImageView.setImageResource(R.drawable.ic_launcher_background);
                Log.w(TAG, "Image URL is null or empty.");
            }

            currentPlantDescription = extras.getString("PLANT_DESCRIPTION", "No description available.");
            plantDescriptionTextView.setText(currentPlantDescription);

            currentPlantHeight = extras.getString("PLANT_HEIGHT", "N/A");
            plantHeightTextView.setText(currentPlantHeight);

            currentPlantScienceName = extras.getString("PLANT_LIGHT_CARE", "N/A");
            scienceNameTextView.setText(currentPlantScienceName);

            currentPlantWaterCare = extras.getString("PLANT_WATER_CARE", "N/A");
            // Corrected: This should be waterTextView
            waterTextView.setText(currentPlantWaterCare);

            currentPlantLightCare = extras.getString("PLANT_HUMIDITY", "N/A");
            lightTextView.setText(currentPlantLightCare);

            currentPlantHumidity = extras.getString("PLANT_SCIENCE_NAME", "N/A");
            humidTextView.setText(currentPlantHumidity);


        } else {
            Toast.makeText(this, "No plant data available.", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "No extras found in Intent.");
            plantNameTextView.setText("N/A");
            plantDescriptionTextView.setText("No description available.");
            plantImageView.setImageResource(R.drawable.ic_launcher_background);
            plantHeightTextView.setText("N/A");
            scienceNameTextView.setText("N/A");
            waterTextView.setText("N/A");
            lightTextView.setText("N/A");
            humidTextView.setText("N/A");


            currentPlantCommonName = "Unknown Plant";
        }

        notification_button.setOnClickListener(v -> {
            if (currentPlantCommonName != null && !currentPlantCommonName.trim().isEmpty() &&
                    !currentPlantCommonName.equals("N/A") && !currentPlantCommonName.equals("Unknown Plant")) {
                Intent intent = new Intent(des_my.this, TimerActivity.class);
                intent.putExtra(TimerActivity.EXTRA_PLANT_NAME, currentPlantCommonName);
                startActivity(intent);
            } else {
                Toast.makeText(des_my.this, "Cannot set timer: Plant name not available.", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Attempted to start TimerActivity without a valid plant name.");
            }
        });


        backButton.setOnClickListener(v -> finish());
    }


}