package com.example.plant_care.ui.des;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.AsyncTask; // For background thread operations
import android.os.Bundle;
import android.util.Log; // Keep Log for other debugging, but remove specific save logs
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast; // Keep Toast for general use, but remove specific save toasts

import androidx.appcompat.app.AppCompatActivity;

import com.example.plant_care.R;
import com.example.plant_care.ui.MyGarden.AppDatabase; // Import database
import com.example.plant_care.ui.MyGarden.Plant;     // Import Plant entity
import com.example.plant_care.ui.MyGarden.PlantDao; // Import DAO
import com.squareup.picasso.Picasso;

public class description_main extends AppCompatActivity {

    private static final String TAG = "DescriptionMain";

    private TextView plantNameTextView;
    private TextView plantDescriptionTextView;
    private TextView plantHeightTextView;
    private ImageView plantImageView;
    private ImageButton backButton;
    private TextView scienceNameTextView;
    private TextView waterTextView;
    private TextView lightTextView;
    private TextView humidTextView;
    private TextView tagCategory1TextView;
    private TextView tagShortDesc1TextView;
    private TextView tagShortDesc2TextView;
    private Button savePlantButton;

    // Class members to hold current plant data
    private String currentPlantCommonName;
    private String currentPlantImageUrl;
    private String currentPlantDescription;
    private String currentPlantHeight;
    private String currentPlantScienceName;
    private String currentPlantWaterCare;
    private String currentPlantLightCare;
    private String currentPlantHumidity;

    private PlantDao plantDao; // Declare PlantDao

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.description);

        // Initialize Room Database DAO
        plantDao = AppDatabase.getDatabase(getApplicationContext()).plantDao();

        // Initialize views (unchanged from previous version)
        plantNameTextView = findViewById(R.id.plantDescriptionTextView);
        plantDescriptionTextView = findViewById(R.id.desc_plant);
        plantImageView = findViewById(R.id.image_data);
        backButton = findViewById(R.id.back_desc);
        plantHeightTextView = findViewById(R.id.height);
        scienceNameTextView = findViewById(R.id.plantScienceNameTextView);
        waterTextView = findViewById(R.id.water);
        lightTextView = findViewById(R.id.light);
        humidTextView = findViewById(R.id.humid);

        savePlantButton = findViewById(R.id.save_button);

        // Retrieve and store plant data from the Intent (unchanged)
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

            currentPlantScienceName = extras.getString("PLANT_SCIENCE_NAME", "N/A");
            scienceNameTextView.setText(currentPlantScienceName);

            currentPlantWaterCare = extras.getString("PLANT_WATER_CARE", "N/A");
            waterTextView.setText(currentPlantWaterCare);

            currentPlantLightCare = extras.getString("PLANT_LIGHT_CARE", "N/A");
            lightTextView.setText(currentPlantLightCare);

            currentPlantHumidity = extras.getString("PLANT_HUMIDITY", "N/A");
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



        savePlantButton.setOnClickListener(v -> savePlantToMyGarden());

        backButton.setOnClickListener(v -> finish());
    }

    @SuppressLint("StaticFieldLeak")
    private void savePlantToMyGarden() {
        if (currentPlantCommonName == null || currentPlantCommonName.isEmpty() || currentPlantCommonName.equals("N/A") || currentPlantCommonName.equals("Unknown Plant")) {
            Toast.makeText(this, "Cannot save plant: Name not available.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create the Plant object
        Plant newPlant = new Plant(
                currentPlantCommonName,
                currentPlantImageUrl,
                currentPlantDescription,
                currentPlantHeight,
                currentPlantScienceName,
                currentPlantWaterCare,
                currentPlantLightCare,
                currentPlantHumidity
        );

        new AsyncTask<Void, Void, Boolean>() {
            @Override
            protected Boolean doInBackground(Void... voids) {
                // Check if plant already exists before inserting
                Plant existingPlant = plantDao.getPlantByCommonName(newPlant.getCommonName());
                if (existingPlant == null) {
                    plantDao.insertPlant(newPlant);
                    return true; // Plant was inserted
                }
                return false; // Plant already existed
            }

            @Override
            protected void onPostExecute(Boolean isInserted) {
                // Removed Toast and Log messages here as per your request.
                // The plant will still be saved or checked for existence, but no feedback will be given.
                // If you need *any* feedback in the future, you'd add it back here.
            }
        }.execute();
    }
}