package com.example.plant_care.ui.MyGarden;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable; // NEW: For TextWatcher
import android.text.TextWatcher; // NEW: For TextWatcher
import android.view.KeyEvent; // NEW: For EditorActionListener
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo; // NEW: For EditorActionListener
import android.widget.EditText; // NEW: For Search Input
import android.widget.ImageButton; // NEW: For Search Button
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_care.R;
import com.example.plant_care.databinding.FragmentMyGradenBinding;
import com.example.plant_care.ui.des.des_my;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale; // NEW: For case-insensitive search

public class MyGarden extends Fragment implements PlantAdapter.OnItemClickListener, PlantAdapter.OnRemoveClickListener {

    private FragmentMyGradenBinding binding;
    private RecyclerView myGardenRecyclerView;
    private PlantAdapter plantAdapter;
    private List<Plant> savedPlants; // This list will hold the CURRENTLY displayed (filtered) plants
    private List<Plant> allMyGardenPlants; // NEW: This list will hold ALL plants from the database
    private TextView noPlantsMessage;

    private PlantDao plantDao;

    // NEW: Search bar UI elements - declare them here
    private EditText searchInput;
    private ImageButton searchButton;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentMyGradenBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        myGardenRecyclerView = root.findViewById(R.id.my_garden_recycler_view);
        noPlantsMessage = root.findViewById(R.id.no_plants_message);

        // NEW: Initialize search UI elements using the binding
        searchInput = binding.searchBar2.findViewById(R.id.search_input);
        searchButton = binding.searchBar2.findViewById(R.id.search_button);

        plantDao = AppDatabase.getDatabase(requireActivity().getApplicationContext()).plantDao();

        myGardenRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        savedPlants = new ArrayList<>();
        allMyGardenPlants = new ArrayList<>(); // NEW: Initialize the list to hold all fetched plants
        plantAdapter = new PlantAdapter(savedPlants, this, this);
        myGardenRecyclerView.setAdapter(plantAdapter);

        // NEW: Setup search bar listeners - call this method
        setupSearchBarListeners();

        // Observe changes from the Room database
        plantDao.getAllPlants().observe(getViewLifecycleOwner(), new Observer<List<Plant>>() {
            @Override
            public void onChanged(List<Plant> plants) {
                // When data changes in the DB, update our 'all' list
                allMyGardenPlants.clear();
                allMyGardenPlants.addAll(plants);

                // Then, apply any current search filter to this new data
                // This ensures if data changes (e.g., a plant is removed) while a search is active,
                // the displayed results are immediately updated.
                filterMyGardenPlants(searchInput.getText().toString());
            }
        });

        return root;
    }

    /**
     * NEW: Sets up listeners for the search input field and search button.
     * Handles text changes and search actions to trigger filtering.
     */
    private void setupSearchBarListeners() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not used
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Trigger filtering whenever text changes
                filterMyGardenPlants(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not used
            }
        });

        // Handle "Search" action on the keyboard (e.g., pressing Enter)
        searchInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                        (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    // Perform search when Enter/Search key is pressed
                    filterMyGardenPlants(searchInput.getText().toString());
                    searchInput.clearFocus(); // Hide keyboard after search
                    return true;
                }
                return false;
            }
        });

        // Handle click on the search button
        searchButton.setOnClickListener(v -> {
            filterMyGardenPlants(searchInput.getText().toString());
            searchInput.clearFocus(); // Hide keyboard after search
        });
    }

    /**
     * NEW: Filters the 'allMyGardenPlants' list based on the given query.
     * Updates the 'savedPlants' list (which the adapter uses) and refreshes the RecyclerView.
     * Also manages the visibility of the "no plants message."
     * @param query The search string.
     */
    private void filterMyGardenPlants(String query) {
        savedPlants.clear(); // Start with an empty list for the current results

        if (query == null || query.isEmpty()) {
            // If the query is empty, display all plants
            savedPlants.addAll(allMyGardenPlants);
        } else {
            // Otherwise, filter based on the query
            String lowerCaseQuery = query.toLowerCase(Locale.getDefault());
            for (Plant plant : allMyGardenPlants) {
                // Check if the common name or description contains the query (case-insensitive)
                boolean matchesCommonName = plant.getCommonName() != null &&
                        plant.getCommonName().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery);
                boolean matchesDescription = plant.getDescription() != null &&
                        plant.getDescription().toLowerCase(Locale.getDefault()).contains(lowerCaseQuery);

                if (matchesCommonName || matchesDescription) {
                    savedPlants.add(plant); // Add plant if it matches
                }
            }
        }

        plantAdapter.setPlants(savedPlants); // Update the adapter with the filtered list
        // plantAdapter.notifyDataSetChanged() is called inside setPlants()

        // Update the visibility of the "no plants message"
        if (savedPlants.isEmpty()) {
            noPlantsMessage.setVisibility(View.VISIBLE);
            myGardenRecyclerView.setVisibility(View.GONE);
        } else {
            noPlantsMessage.setVisibility(View.GONE);
            myGardenRecyclerView.setVisibility(View.VISIBLE);
        }
    }


    @Override
    public void onItemClick(Plant plant) {
        // Handle click on a saved plant item to navigate to its description
        Intent intent = new Intent(getContext(), des_my.class);
        intent.putExtra("PLANT_COMMON_NAME", plant.getCommonName());
        intent.putExtra("PLANT_IMAGE_URL", plant.getImageUrl());
        intent.putExtra("PLANT_DESCRIPTION", plant.getDescription());
        intent.putExtra("PLANT_HEIGHT", plant.getHeight());
        intent.putExtra("PLANT_SCIENCE_NAME", plant.getScienceName());
        intent.putExtra("PLANT_WATER_CARE", plant.getWaterCare());
        intent.putExtra("PLANT_LIGHT_CARE", plant.getLightCare());
        intent.putExtra("PLANT_HUMIDITY", plant.getHumidity());
        startActivity(intent);
    }

    @Override
    public void onRemoveClick(Plant plant) {
        // Handle remove button click to delete a plant from the database
        removePlantFromMyGarden(plant);
        Toast.makeText(getContext(), plant.getCommonName() + " removed from My Garden.", Toast.LENGTH_SHORT).show();
    }

    private void removePlantFromMyGarden(Plant plant) {
        // Perform database operation on a background thread
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected Void doInBackground(Void... voids) {
                plantDao.deletePlantByCommonName(plant.getCommonName());
                return null;
            }
            // LiveData handles the UI update automatically after deletion,
            // so onPostExecute is not explicitly needed for refreshing the list.
        }.execute();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // Clear binding reference to prevent memory leaks
    }
}