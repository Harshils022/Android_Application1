package com.example.plant_care.ui.dashboard;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Intent; // Needed for intent to description_main
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent; // For handling Enter key on EditText
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo; // For handling Editor actions
import android.widget.EditText; // For search input
import android.widget.ImageButton; // For search button
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.example.plant_care.ListItem;
import com.example.plant_care.ListItem_2;
import com.example.plant_care.MyAdapter; // Uses MyAdapter for main categories
import com.example.plant_care.MyAdapter_2; // Uses MyAdapter_2 for sub-categories
import com.example.plant_care.MyAdapter_5; // Uses MyAdapter_5 for search results
import com.example.plant_care.R;
import com.example.plant_care.data.PlantDataFetchListener;
import com.example.plant_care.data.PlantDataFetcher;
import com.example.plant_care.databinding.FragmentDashboardBinding;
import com.example.plant_care.ui.des.description_main; // For navigating to description

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// DashboardFragment now implements MyAdapter_5.OnItemClickListener for search results
public class DashboardFragment extends Fragment implements PlantDataFetchListener, MyAdapter_5.OnItemClickListener {

    private static final String TAG = "DashboardFragment";

    private FragmentDashboardBinding binding;

    // RecyclerViews for main category lists (Horizontal)
    private RecyclerView recyclerView; // For all plants (uses MyAdapter)
    private RecyclerView recyclerView_2; // For flowering plants (uses MyAdapter_2)
    private RecyclerView recyclerView_3; // For indoor plants (uses MyAdapter_2)
    private RecyclerView recyclerView_4; // For pet-friendly plants (uses MyAdapter_2)
    private RecyclerView recyclerView_5; // For edible plants (uses MyAdapter_2)

    // RecyclerView for displaying search results (Vertical)
    private RecyclerView plantsRecyclerView; // This one for search results

    // Adapters for main category lists
    private MyAdapter adapter;
    private MyAdapter_2 adapter2_flowering;
    private MyAdapter_2 adapter2_indoor;
    private MyAdapter_2 adapter2_pet;
    private MyAdapter_2 adapter2_edible;

    // Adapter for search results
    private MyAdapter_5 searchResultsAdapter;

    // Data lists for main categories
    private List<ListItem> listItems;
    private List<ListItem_2> listItemsflowering;
    private List<ListItem_2> listItemspet;
    private List<ListItem_2> listItemsEdible;
    private List<ListItem_2> listItemsIndoor;

    // Data lists for search functionality
    private List<ListItem> allPlantsData = new ArrayList<>(); // Stores all plants to search against
    private List<ListItem> currentSearchResults = new ArrayList<>(); // Stores filtered results for search display

    private LottieAnimationView lottieProgressBar;
    private PlantDataFetcher plantDataFetcher;

    // UI elements for the search bar (from fragment_dashboard.xml)
    private EditText searchInput;
    private ImageButton searchButton;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        // ViewModelProvider is not strictly necessary for this simple use case but keeping it as per original code.
        DashboardViewModel dashboardViewModel =
                new ViewModelProvider(this).get(DashboardViewModel.class);

        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        lottieProgressBar = binding.lottieProgressBar;

        // --- Initialize Search UI Elements from fragment_dashboard.xml ---
        // Note: binding.searchBar3 is the LinearLayout containing the search elements
        searchInput = binding.searchBar3.findViewById(R.id.search_input);
        searchButton = binding.searchBar3.findViewById(R.id.search_button);
        plantsRecyclerView = binding.plantsRecyclerView; // The RecyclerView specifically for search results

        // --- Setup for search results RecyclerView (plantsRecyclerView) ---
        plantsRecyclerView.setHasFixedSize(true);
        // Search results typically display vertically
        plantsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        searchResultsAdapter = new MyAdapter_5(currentSearchResults, requireContext());
        // DashboardFragment implements OnItemClickListener for search results
        searchResultsAdapter.setOnItemClickListener(this);
        plantsRecyclerView.setAdapter(searchResultsAdapter);
        plantsRecyclerView.setVisibility(View.GONE); // Initially hide search results RecyclerView

        // --- Initialize all category RecyclerViews and their respective lists/adapters ---
        // RecyclerView 1: All Plants
        recyclerView = binding.recyclerView;
        recyclerView.setHasFixedSize(true);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);
        listItems = new ArrayList<>();
        adapter = new MyAdapter(listItems, requireContext());
        recyclerView.setAdapter(adapter);

        // RecyclerView 2: Flowering Plants
        recyclerView_2 = binding.recyclerView2;
        recyclerView_2.setHasFixedSize(true);
        LinearLayoutManager layoutManager2 = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        recyclerView_2.setLayoutManager(layoutManager2);
        listItemsflowering = new ArrayList<>();
        adapter2_flowering = new MyAdapter_2(listItemsflowering, requireContext());
        recyclerView_2.setAdapter(adapter2_flowering);

        // RecyclerView 3: Indoor Plants
        recyclerView_3 = binding.recyclerView3;
        recyclerView_3.setHasFixedSize(true);
        LinearLayoutManager layoutManager3 = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        recyclerView_3.setLayoutManager(layoutManager3);
        listItemsIndoor = new ArrayList<>();
        adapter2_indoor = new MyAdapter_2(listItemsIndoor, requireContext());
        recyclerView_3.setAdapter(adapter2_indoor);

        // RecyclerView 4: Pet-Friendly Plants
        recyclerView_4 = binding.recyclerView4;
        recyclerView_4.setHasFixedSize(true);
        LinearLayoutManager layoutManager4 = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        recyclerView_4.setLayoutManager(layoutManager4);
        listItemspet = new ArrayList<>();
        adapter2_pet = new MyAdapter_2(listItemspet, requireContext());
        recyclerView_4.setAdapter(adapter2_pet);

        // RecyclerView 5: Edible Plants
        recyclerView_5 = binding.recyclerView5;
        recyclerView_5.setHasFixedSize(true);
        LinearLayoutManager layoutManager5 = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
        recyclerView_5.setLayoutManager(layoutManager5);
        listItemsEdible = new ArrayList<>();
        adapter2_edible = new MyAdapter_2(listItemsEdible, requireContext());
        recyclerView_5.setAdapter(adapter2_edible);

        // Initialize the PlantDataFetcher (this will fetch all the raw plant data)
        plantDataFetcher = new PlantDataFetcher(requireContext(), this);

        // Set up search bar listeners
        setupSearchBarListeners();

        // START LOTTIE ANIMATION AND LISTEN FOR COMPLETION
        lottieProgressBar.setVisibility(View.VISIBLE);
        lottieProgressBar.loop(false); // Ensure it does not loop
        lottieProgressBar.playAnimation();

        lottieProgressBar.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animation) {
                Log.d(TAG, "Lottie animation started.");
            }

            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
                Log.d(TAG, "Lottie animation ended. Initiating data fetch.");
                lottieProgressBar.removeAnimatorListener(this); // Remove listener to prevent multiple calls
                plantDataFetcher.fetchPlantData(); // Call the data fetcher here
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
                Log.d(TAG, "Lottie animation cancelled. Initiating data fetch.");
                lottieProgressBar.removeAnimatorListener(this); // Remove listener
                plantDataFetcher.fetchPlantData(); // Call the data fetcher here
            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animation) {
                Log.d(TAG, "Lottie animation repeated. This should not happen if loop(false) is set.");
            }
        });

        return root;
    }

    /**
     * Sets up listeners for the search input field and search button.
     * Manages visibility of search results RecyclerView and main content NestedScrollView.
     */
    private void setupSearchBarListeners() {
        // Listen for text changes in the search input
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not used
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Trigger filtering whenever text changes
                filterPlants(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Not used
            }
        });

        // Handle "Search" action on the keyboard
        searchInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                        (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    // Perform search when Enter/Search key is pressed
                    filterPlants(searchInput.getText().toString());
                    searchInput.clearFocus(); // Hide keyboard after search
                    return true;
                }
                return false;
            }
        });

        // Handle click on the search button
        searchButton.setOnClickListener(v -> {
            filterPlants(searchInput.getText().toString());
            searchInput.clearFocus(); // Hide keyboard after search
        });

        // Control visibility based on search input focus and content
        searchInput.setOnFocusChangeListener((v, hasFocus) -> {
            // If search input loses focus AND is empty, hide search results and show main content
            if (!hasFocus && searchInput.getText().toString().isEmpty()) {
                plantsRecyclerView.setVisibility(View.GONE);
                binding.nestedScrollView.setVisibility(View.VISIBLE); // Show main content
            }
        });
    }

    /**
     * Filters the allPlantsData list based on the query and updates the searchResultsAdapter.
     * Manages visibility of the search results RecyclerView and the main content NestedScrollView.
     * @param query The search string.
     */
    private void filterPlants(String query) {
        currentSearchResults.clear(); // Clear previous search results

        // If query is null or empty, hide search results and show main content
        if (query == null || query.isEmpty()) {
            plantsRecyclerView.setVisibility(View.GONE);
            binding.nestedScrollView.setVisibility(View.VISIBLE);; // Show main content
            searchResultsAdapter.setListItems(new ArrayList<>()); // Pass empty list to search adapter
            return;
        }

        // If query is not empty, show search results RecyclerView and hide main content
        plantsRecyclerView.setVisibility(View.VISIBLE);
//        binding.nestedScrollView.setVisibility(View.GONE);

        String lowerCaseQuery = query.toLowerCase(Locale.getDefault());

        // Iterate through the full list of plants to find matches
        for (ListItem plant : allPlantsData) {
            boolean matches = false;

            // Check common name
            String commonName = plant.getcommon_name();
            if (commonName != null && commonName.toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                matches = true;
            }

            // Check categories (if not already matched)
            if (!matches) {
                List<String> categories = plant.getCategory();
                if (categories != null) {
                    for (String category : categories) {
                        if (category != null && category.toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                            matches = true;
                            break;
                        }
                    }
                }
            }

            // Check short descriptions (if not already matched)
            if (!matches) {
                ArrayList<String> shortDescriptions = plant.getShort_desc();
                if (shortDescriptions != null) {
                    for (String shortDesc : shortDescriptions) {
                        if (shortDesc != null && shortDesc.toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                            matches = true;
                            break;
                        }
                    }
                }
            }

            // Check main description (if not already matched)
            if (!matches) {
                String fullDescription = plant.getDescription();
                if (fullDescription != null && fullDescription.toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                    matches = true;
                }
            }

            if (matches) {
                currentSearchResults.add(plant); // Add matching plant to search results
            }
        }
        searchResultsAdapter.setListItems(currentSearchResults); // Update the search results adapter

        // Show a toast if no results are found for a non-empty query
        if (currentSearchResults.isEmpty() && !query.isEmpty()) {
            Toast.makeText(requireContext(), "No results found for '" + query + "'", Toast.LENGTH_SHORT).show();
        }
    }


    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onDataFetched(List<ListItem> allPlants, List<ListItem_2> floweringPlants,
                              List<ListItem_2> indoorPlants, List<ListItem_2> petFriendlyPlants,
                              List<ListItem_2> ediblePlants) {
        // Hide and cancel Lottie animation on successful data fetch
        lottieProgressBar.setVisibility(View.GONE);
        lottieProgressBar.cancelAnimation();
        Log.d(TAG, "Data received from PlantDataFetcher.");

        // Store the full list of plants for searching (this.allPlantsData)
        this.allPlantsData.clear();
        this.allPlantsData.addAll(allPlants);

        // Populate main category RecyclerViews' lists
        listItems.clear();
        listItems.addAll(allPlants);

        listItemsflowering.clear();
        listItemsflowering.addAll(floweringPlants);

        listItemsIndoor.clear();
        listItemsIndoor.addAll(indoorPlants);

        listItemspet.clear();
        listItemspet.addAll(petFriendlyPlants);

        listItemsEdible.clear();
        listItemsEdible.addAll(ediblePlants);

        // Notify all adapters that their data has changed
        adapter.notifyDataSetChanged();
        adapter2_flowering.notifyDataSetChanged();
        adapter2_indoor.notifyDataSetChanged();
        adapter2_pet.notifyDataSetChanged();
        adapter2_edible.notifyDataSetChanged();

        // Check if any plant data was found
        if (allPlantsData.isEmpty()) {
            Toast.makeText(requireContext(), "No plant data found.", Toast.LENGTH_LONG).show();
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onDataFetchError(String errorMessage) {
        lottieProgressBar.setVisibility(View.GONE);
        lottieProgressBar.cancelAnimation();
        Log.e(TAG, "Error fetching data: " + errorMessage);
        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show();

        // Clear all lists and notify adapters even on error to reflect empty state
        allPlantsData.clear();
        currentSearchResults.clear();
        listItems.clear();
        listItemsflowering.clear();
        listItemspet.clear();
        listItemsEdible.clear();
        listItemsIndoor.clear();

        adapter.notifyDataSetChanged();
        adapter2_flowering.notifyDataSetChanged();
        adapter2_indoor.notifyDataSetChanged();
        adapter2_pet.notifyDataSetChanged();
        adapter2_edible.notifyDataSetChanged();
        searchResultsAdapter.notifyDataSetChanged(); // Also update search results adapter
    }

    /**
     * Handles item clicks from the search results RecyclerView (plantsRecyclerView).
     * Navigates to description_main activity with plant details.
     * @param item The ListItem object that was clicked.
     */
    @Override
    public void onItemClick(ListItem item) {
        Toast.makeText(getContext(), "Clicked: " + item.getcommon_name(), Toast.LENGTH_SHORT).show();

        // Clear search input and hide search results after a click
        searchInput.setText("");
        searchInput.clearFocus();
        plantsRecyclerView.setVisibility(View.GONE);
        binding.nestedScrollView.setVisibility(View.VISIBLE); // Show main content again

        // Prepare intent to description_main activity
        Intent intent = new Intent(getContext(), description_main.class);
        intent.putExtra("PLANT_COMMON_NAME", item.getcommon_name());
        intent.putExtra("PLANT_IMAGE_URL", item.getImage_Url());
        intent.putExtra("PLANT_DESCRIPTION", item.getDescription());

        // Category is a List<String>, pass it as ArrayList<String>
        ArrayList<String> categoryList = new ArrayList<>(item.getCategory());
        intent.putExtra("PLANT_CATEGORY", categoryList);

        intent.putExtra("PLANT_SCIENCE_NAME", item.getScience());
        intent.putExtra("PLANT_WATER_CARE", item.getWater());
        intent.putExtra("PLANT_LIGHT_CARE", item.getLight());
        intent.putExtra("PLANT_HUMIDITY", item.getHumid());
        intent.putExtra("PLANT_HEIGHT", item.getHeight());

        ArrayList<String> shortDescList = item.getShort_desc();
        intent.putExtra("PLANT_SHORT_DESCRIPTION", shortDescList != null ? shortDescList : new ArrayList<String>());

        // Standard way to start activity from a Fragment
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        // Cancel Lottie animation if it's still running
        if (lottieProgressBar != null && lottieProgressBar.isAnimating()) {
            lottieProgressBar.cancelAnimation();
        }
        // Clear all lists to free up memory when fragment's view is destroyed
        allPlantsData.clear();
        currentSearchResults.clear();
        listItems.clear();
        listItemsflowering.clear();
        listItemspet.clear();
        listItemsEdible.clear();
        listItemsIndoor.clear();
    }
}