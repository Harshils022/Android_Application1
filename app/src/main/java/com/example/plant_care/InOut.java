package com.example.plant_care;

import android.animation.Animator;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.GridLayoutManager;
// LinearLayoutManager is no longer needed as there's only one RecyclerView now
// import androidx.recyclerview.widget.LinearLayoutManager;

import com.airbnb.lottie.LottieAnimationView;
import com.example.plant_care.data.PlantDataFetchListener;
import com.example.plant_care.data.PlantDataFetcher;
import com.example.plant_care.ui.des.description_main;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InOut extends AppCompatActivity implements PlantDataFetchListener, MyAdapter_3.OnItemClickListener {

    private static final String TAG = "InOutActivity";

    private TextView inout_1;
    private RecyclerView recyclerView; // The ONLY RecyclerView for displaying plants
    private MyAdapter_3 adapter; // The ONLY adapter for the RecyclerView
    private List<ListItem_2> listItems; // The current list of items being displayed by the adapter

    // Search related views and data
    private EditText searchInput;
    private ImageButton searchButton; // This button will now serve as a "clear search" button
    private List<ListItem_2> allPlantsForSearchAndFilter; // Stores ALL plants (ListItem_2 converted) for both initial display and searching

    private ImageButton back_inout;
    private LottieAnimationView lottieAnimationView;

    public static final String EXTRA_PLANT_CATEGORY = "PLANT_CATEGORY_TO_DISPLAY";

    private String currentPlantCategory;
    private PlantDataFetcher plantDataFetcher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.inout);

        inout_1 = findViewById(R.id.inout_1);
        back_inout = findViewById(R.id.back_inout);

        // Initialize the single RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        listItems = new ArrayList<>(); // Initialize the list that adapter uses
        adapter = new MyAdapter_3(listItems, this);
        adapter.setOnItemClickListener(this); // Set listener for the adapter
        recyclerView.setAdapter(adapter);

        // Initialize search views
        searchInput = findViewById(R.id.search_input);
        searchButton = findViewById(R.id.search_button); // This will be the clear button now
        allPlantsForSearchAndFilter = new ArrayList<>(); // Initialize for storing all fetched data

        lottieAnimationView = findViewById(R.id.lottieAnimationView);
        lottieAnimationView.loop(false);

        currentPlantCategory = getIntent().getStringExtra(EXTRA_PLANT_CATEGORY);

        if (currentPlantCategory != null && !currentPlantCategory.isEmpty()) {
            inout_1.setText(currentPlantCategory + " Plants");
            Log.d(TAG, "Displaying category: " + currentPlantCategory);
        } else {
            inout_1.setText("MY GARDEN");
            Log.d(TAG, "Displaying all plants (My Garden).");
            Toast.makeText(this, "No specific category provided, showing all plants.", Toast.LENGTH_SHORT).show();
        }

        plantDataFetcher = new PlantDataFetcher(this, this);

        showLottieAnimation();

        lottieAnimationView.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animation) {
                // Animation has started
            }

            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
                Log.d(TAG, "Lottie entrance animation ended. Initiating data fetch.");
                lottieAnimationView.removeAnimatorListener(this);
                plantDataFetcher.fetchPlantData(); // This is the ONLY place data fetching is triggered
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
                Log.d(TAG, "Lottie entrance animation cancelled. Initiating data fetch.");
                lottieAnimationView.removeAnimatorListener(this);
                plantDataFetcher.fetchPlantData(); // Fetch even if cancelled
            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animation) {
                // This won't be called if loop(false) is set
            }
        });

        // Back button always finishes the activity
        back_inout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLottieAnimation(); // Show Lottie animation again before exiting
                lottieAnimationView.addAnimatorListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(@NonNull Animator animation) {}

                    @Override
                    public void onAnimationEnd(@NonNull Animator animation) {
                        lottieAnimationView.removeAnimatorListener(this);
                        finish(); // Navigate back after animation completes
                    }

                    @Override
                    public void onAnimationCancel(@NonNull Animator animation) {
                        lottieAnimationView.removeAnimatorListener(this);
                        finish(); // Go back even if animation is cancelled
                    }

                    @Override
                    public void onAnimationRepeat(@NonNull Animator animation) {}
                });
            }
        });

        // --- Setup Search Input Listener ---
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAndDisplayPlants(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not needed
            }
        });

        // Search button now acts as a clear button
        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!searchInput.getText().toString().isEmpty()) {
                    searchInput.setText(""); // Clear the search text
                }
                searchInput.clearFocus(); // Hide keyboard and clear focus
            }
        });
    }

    private void showLottieAnimation() {
        lottieAnimationView.setVisibility(View.VISIBLE);
        lottieAnimationView.playAnimation();
    }

    private void hideLottieAnimation() {
        lottieAnimationView.setVisibility(View.GONE);
        lottieAnimationView.cancelAnimation();
    }

    // Helper method to convert List<String> to a single String for ListItem_2
    private String getCategoryString(List<String> categories) {
        if (categories == null || categories.isEmpty()) {
            return "N/A";
        }
        return categories.get(0); // Take the first category for ListItem_2
    }

    // Helper method to convert ArrayList<String> to a single String for ListItem_2
    private String getShortDescString(ArrayList<String> shortDescs) {
        if (shortDescs == null || shortDescs.isEmpty()) {
            return "No short description.";
        }
        return String.join(", ", shortDescs); // Join all short descriptions
    }

    // --- PlantDataFetchListener implementation ---
    @Override
    public void onDataFetched(List<ListItem> allPlants, List<ListItem_2> floweringPlants,
                              List<ListItem_2> indoorPlants, List<ListItem_2> petFriendlyPlants,
                              List<ListItem_2> ediblePlants) {
        hideLottieAnimation(); // Hide Lottie animation once data is received

        // First, populate the master list (allPlantsForSearchAndFilter)
        allPlantsForSearchAndFilter.clear();
        for (ListItem item : allPlants) {
            String categoryForListItem2 = getCategoryString(item.getCategory());
            String shortDescForListItem2 = getShortDescString(item.getShort_desc());

            ListItem_2 convertedItem = new ListItem_2(
                    item.getcommon_name(),
                    item.getImage_Url(),
                    categoryForListItem2,
                    item.getDescription(),
                    shortDescForListItem2,
                    item.getLight(),
                    item.getWater(),
                    item.getHumid(),
                    item.getScience(),
                    item.getHeight()
            );
            allPlantsForSearchAndFilter.add(convertedItem);
        }
        Log.d(TAG, "All plants converted and stored: " + allPlantsForSearchAndFilter.size());

        // Now, filter and display based on the current category
        // or trigger a search if there's existing text in the search bar.
        String currentQuery = searchInput.getText().toString();
        if (currentQuery.isEmpty()) {
            // No search query, display based on category
            displayPlantsByCategory(allPlants, floweringPlants, indoorPlants, petFriendlyPlants, ediblePlants);
        } else {
            // There's a search query, filter by it
            filterAndDisplayPlants(currentQuery);
        }
    }

    // New method to handle initial category-based display
    private void displayPlantsByCategory(List<ListItem> allPlants, List<ListItem_2> floweringPlants,
                                         List<ListItem_2> indoorPlants, List<ListItem_2> petFriendlyPlants,
                                         List<ListItem_2> ediblePlants) {
        listItems.clear(); // Clear existing data to populate with filtered results for main display

        if (currentPlantCategory != null && !currentPlantCategory.isEmpty()) {
            if ("Indoor".equalsIgnoreCase(currentPlantCategory)) {
                listItems.addAll(indoorPlants);
            } else if ("Flowering".equalsIgnoreCase(currentPlantCategory)) {
                listItems.addAll(floweringPlants);
            } else if ("Pet-friendly".equalsIgnoreCase(currentPlantCategory)) {
                listItems.addAll(petFriendlyPlants);
            } else if ("Edible".equalsIgnoreCase(currentPlantCategory)) {
                listItems.addAll(ediblePlants);
            } else {
                // For "Exotic", "Medicinal", or any other specific category not pre-filtered
                for (ListItem item : allPlants) {
                    if (item.getCategory() != null && item.getCategory().contains(currentPlantCategory)) {
                        String categoryForListItem2 = getCategoryString(item.getCategory());
                        String shortDescForListItem2 = getShortDescString(item.getShort_desc());

                        ListItem_2 convertedItem = new ListItem_2(
                                item.getcommon_name(),
                                item.getImage_Url(),
                                categoryForListItem2,
                                item.getDescription(),
                                shortDescForListItem2,
                                item.getLight(),
                                item.getWater(),
                                item.getHumid(),
                                item.getScience(),
                                item.getHeight()
                        );
                        listItems.add(convertedItem);
                    }
                }
            }
        } else {
            // If no specific category is provided ("MY GARDEN"), show ALL plants
            listItems.addAll(allPlantsForSearchAndFilter); // Use the already converted full list
        }

        if (listItems.isEmpty()) {
            Toast.makeText(this, "No " + (currentPlantCategory != null && !currentPlantCategory.isEmpty() ? currentPlantCategory.toLowerCase() + " plants" : "plants") + " found.", Toast.LENGTH_LONG).show();
        }
        adapter.notifyDataSetChanged(); // Inform the adapter that data has changed
    }


    @Override
    public void onDataFetchError(String errorMessage) {
        hideLottieAnimation(); // Hide Lottie animation on error
        Log.e(TAG, "Error fetching data: " + errorMessage);
        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
        listItems.clear(); // Clear lists on error
        adapter.notifyDataSetChanged();
        allPlantsForSearchAndFilter.clear(); // Also clear master data on error
    }
    // --- End PlantDataFetchListener implementation ---

    // --- Search Filtering Logic for the main RecyclerView ---
    private void filterAndDisplayPlants(String query) {
        listItems.clear(); // Clear the current display list

        if (query == null || query.isEmpty()) {
            // If query is empty, revert to showing plants by category or all plants
            // This is crucial for when the user clears the search bar.
            if (currentPlantCategory != null && !currentPlantCategory.isEmpty()) {
                // Re-filter from allPlantsForSearchAndFilter based on currentPlantCategory
                for (ListItem_2 plant : allPlantsForSearchAndFilter) {
                    if (plant.getCategory() != null && plant.getCategory().equalsIgnoreCase(currentPlantCategory)) {
                        listItems.add(plant);
                    }
                }
            } else {
                // "MY GARDEN" (show all plants)
                listItems.addAll(allPlantsForSearchAndFilter);
            }
        } else {
            // If there's a query, filter from the master list (allPlantsForSearchAndFilter)
            String lowerCaseQuery = query.toLowerCase(Locale.getDefault());

            for (ListItem_2 plant : allPlantsForSearchAndFilter) {
                boolean matches = false;

                // Check common name
                if (plant.getcommon_name_2() != null && plant.getcommon_name_2().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                    matches = true;
                }

                // Check category
                if (!matches && plant.getCategory() != null && plant.getCategory().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                    matches = true;
                }

                // Check short description
                if (!matches && plant.getShort_desc() != null && plant.getShort_desc().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                    matches = true;
                }

                // Check science name
                if (!matches && plant.getScience() != null && plant.getScience().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                    matches = true;
                }

                if (matches) {
                    listItems.add(plant);
                }
            }
        }

        if (listItems.isEmpty() && !query.isEmpty()) {
            Toast.makeText(this, "No plants found for '" + query + "'", Toast.LENGTH_SHORT).show();
        } else if (listItems.isEmpty() && query.isEmpty()) {
            // This case means no plants in the category, or no plants overall
            Toast.makeText(this, "No " + (currentPlantCategory != null && !currentPlantCategory.isEmpty() ? currentPlantCategory.toLowerCase() + " plants" : "plants") + " found.", Toast.LENGTH_LONG).show();
        }
        adapter.notifyDataSetChanged(); // Update the main RecyclerView
    }


    // --- MyAdapter_3.OnItemClickListener implementation ---
    @Override
    public void onItemClick(ListItem_2 item) {
        Log.d(TAG, "Item clicked: " + item.getcommon_name_2());

        // Clear search text and focus when an item is clicked,
        // so the main category view appears upon returning.
        searchInput.setText("");
        searchInput.clearFocus();

        // Prepare Intent to navigate to description_main
        Intent intent = new Intent(this, description_main.class);
        intent.putExtra("PLANT_COMMON_NAME", item.getcommon_name_2());
        intent.putExtra("PLANT_IMAGE_URL", item.getImage_Url_2());

        intent.putExtra("PLANT_DESCRIPTION", item.getDesc_2()); // Full description (String)

        // Convert the single String category back to an ArrayList with one element for description_main
        ArrayList<String> categoryList = new ArrayList<>();
        if (item.getCategory() != null && !item.getCategory().isEmpty()) {
            categoryList.add(item.getCategory());
        }
        intent.putExtra("PLANT_CATEGORY", categoryList);

        // Convert the single String short_desc back to an ArrayList with one element for description_main
        ArrayList<String> shortDescList = new ArrayList<>();
        if (item.getShort_desc() != null && !item.getShort_desc().isEmpty()) {
            shortDescList.add(item.getShort_desc());
        }
        intent.putExtra("PLANT_SHORT_DESCRIPTION", shortDescList);

        intent.putExtra("PLANT_SCIENCE_NAME", item.getScience());
        intent.putExtra("PLANT_WATER_CARE", item.getWater());
        intent.putExtra("PLANT_LIGHT_CARE", item.getLight());
        intent.putExtra("PLANT_HUMIDITY", item.getHumid());
        intent.putExtra("PLANT_HEIGHT", item.getHeight());

        startActivity(intent);
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (lottieAnimationView != null && lottieAnimationView.isAnimating()) {
            lottieAnimationView.cancelAnimation();
        }
        if (plantDataFetcher != null) {
            plantDataFetcher.cancelPendingRequests();
        }
    }
}