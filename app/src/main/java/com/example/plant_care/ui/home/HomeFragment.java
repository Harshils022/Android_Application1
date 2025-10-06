package com.example.plant_care.ui.home;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout; // Ensure this import is present
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageButton; // Ensure this import is present

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_care.ListItem;
import com.example.plant_care.MyAdapter_5;
import com.example.plant_care.databinding.FragmentHomeBinding;
import com.example.plant_care.diagnose;
// import com.example.plant_care.ui.dashboard.DashboardFragment; // No longer directly used in Intent
import com.example.plant_care.ui.des.description_main;
import com.example.plant_care.data.PlantDataFetcher;
import com.example.plant_care.data.PlantDataFetchListener;
import com.example.plant_care.ListItem_2;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.plant_care.Bell_icon;
import com.example.plant_care.InOut;
import com.example.plant_care.R;

import androidx.navigation.NavController;
import androidx.navigation.Navigation; // Important: Make sure this is imported

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment implements MyAdapter_5.OnItemClickListener, PlantDataFetchListener {

    private FragmentHomeBinding binding;

    private MyAdapter_5 plantAdapter;
    private List<ListItem> allPlants = new ArrayList<>();
    private PlantDataFetcher plantDataFetcher;

    // Weather-related members
    private TextView tvWeatherCity, tvTemperature, tvCondition, tvHumidity, tvCurrentDate;
    // private ImageView ivWeatherIcon; // Commented out based on your provided code
    private Button btnGetWeather;
    private ConstraintLayout weatherBackgroundLayout;

    private final String API_KEY = "272e497eab9739cadf0e710355143809\n"; // <--- REMEMBER TO REPLACE WITH YOUR ACTUAL KEY
    private final String WEATHER_URL_PREFIX = "https://api.openweathermap.org/data/2.5/weather?q=";
    private final String ICON_URL_PREFIX = "https://openweathermap.org/img/wn/";
    private final String DEFAULT_CITY = "Vadodara";

    private RelativeLayout soilTypeHeaderLayout;
    private RelativeLayout soilTypeContentLayout;
    private ImageButton soilTypeArrow;
    private boolean isSoilTypeExpanded = false;

    private RelativeLayout soilTypeHeaderLayout_1;
    private RelativeLayout soilTypeContentLayout_1;
    private ImageButton soilTypeArrow_1;
    private boolean isSoilType1Expanded = false;

    private RelativeLayout soilTypeHeaderLayout_2;
    private RelativeLayout soilTypeContentLayout_2;
    private ImageButton soilTypeArrow_2;
    private boolean isSoilType2Expanded = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // --- Initialize Weather UI Elements ---
        tvWeatherCity = root.findViewById(R.id.tvCity);
        tvTemperature = root.findViewById(R.id.tvTemperature);
        tvCondition = root.findViewById(R.id.tvCondition);
        tvHumidity = root.findViewById(R.id.tvHumidity);
        // ivWeatherIcon = root.findViewById(R.id.ivWeatherIcon); // Commented out
        tvCurrentDate = root.findViewById(R.id.dfg);

        btnGetWeather = root.findViewById(R.id.btnGetWeather);
        weatherBackgroundLayout = root.findViewById(R.id.df); // Initialize the ConstraintLayout

        // Set initial state of weather UI (empty or placeholder)
        tvWeatherCity.setText("Click button for Weather");
        tvTemperature.setText("--°C");
        tvCondition.setText("");
        tvHumidity.setText("Humidity: --%");
        tvCurrentDate.setText("Date: --");
        // ivWeatherIcon.setImageResource(R.drawable.ic_weather_placeholder); // Commented out
        weatherBackgroundLayout.setBackgroundResource(R.drawable.sky); // Set default background

        soilTypeHeaderLayout = root.findViewById(R.id.soilTypeHeaderLayout);
        soilTypeContentLayout = root.findViewById(R.id.soilTypeContentLayout);
        soilTypeArrow = root.findViewById(R.id.soilTypeArrow);

        soilTypeContentLayout.setVisibility(View.GONE);
        // Set initial rotation for the arrow (it's already 90 in XML, but good practice)
        soilTypeArrow.setRotation(90);

        // --- Set OnClickListener for Soil Type Dropdown ---
        soilTypeHeaderLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleSoilTypeContentVisibility();
            }
        });

        soilTypeHeaderLayout_1 = root.findViewById(R.id.soilTypeHeaderLayout_1);
        soilTypeContentLayout_1 = root.findViewById(R.id.soilTypeContentLayout_1);
        soilTypeArrow_1 = root.findViewById(R.id.soilTypeArrow_1);

        soilTypeContentLayout_1.setVisibility(View.GONE);
        // Set initial rotation for the arrow (it's already 90 in XML, but good practice)
        soilTypeArrow_1.setRotation(90);

        soilTypeHeaderLayout_2 = root.findViewById(R.id.soilTypeHeaderLayout_2);
        soilTypeContentLayout_2 = root.findViewById(R.id.soilTypeContentLayout_2);
        soilTypeArrow_2 = root.findViewById(R.id.soilTypeArrow_2);

        soilTypeContentLayout_2.setVisibility(View.GONE);
        // Set initial rotation for the arrow (it's already 90 in XML, but good practice)
        soilTypeArrow_2.setRotation(90);

        // --- Set OnClickListener for Soil Type Dropdown ---
        soilTypeHeaderLayout_1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleSoilTypeContentVisibility_1();
            }
        });

        // --- Set OnClickListener for Soil Type Dropdown ---
        soilTypeHeaderLayout_2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleSoilTypeContentVisibility_2();
            }
        });

        // --- Set OnClickListener for the weather button ---
        btnGetWeather.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getWeatherData(DEFAULT_CITY);
            }
        });

        // --- Plant Care Category Buttons ---
        binding.bell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), Bell_icon.class);
                startActivity(intent);
            }
        });

        binding.indoor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), InOut.class);
                intent.putExtra(InOut.EXTRA_PLANT_CATEGORY, "Indoor");
                startActivity(intent);
            }
        });

        binding.outdoor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), InOut.class);
                intent.putExtra(InOut.EXTRA_PLANT_CATEGORY, "Outdoor");
                startActivity(intent);
            }
        });

        binding.exotic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), InOut.class);
                intent.putExtra(InOut.EXTRA_PLANT_CATEGORY, "Exotic");
                startActivity(intent);
            }
        });

        binding.med.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), InOut.class);
                intent.putExtra(InOut.EXTRA_PLANT_CATEGORY, "Medicinal");
                startActivity(intent);
            }
        });

        binding.diagnoseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), diagnose.class);
                startActivity(intent);
            }
        });

        // THIS IS THE CRUCIAL CHANGE:
        // Instead of using an Intent to start a Fragment, use NavController to navigate
        binding.viewall3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get the NavController associated with this Fragment's NavHost
                NavController navController = Navigation.findNavController(v);
                // Navigate to the DashboardFragment's destination ID as defined in your nav_graph.xml
                // You NEED to replace R.id.your_dashboard_fragment_id with the actual ID from your navigation graph.
                // Common default IDs are R.id.navigation_dashboard if you're using a template.
                navController.navigate(R.id.navigation_dashboard); // <--- CHANGE THIS ID to your actual Dashboard Fragment ID in nav_graph.xml
            }
        });

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- Plant Search and RecyclerView Setup ---
        setupRecyclerView();
        fetchPlantData();
        setupSearch();
    }

    // --- Weather Fetching and Parsing Methods ---
    private void getWeatherData(String cityName) {
        tvWeatherCity.setText("Loading...");
        tvTemperature.setText("--°C");
        tvCondition.setText("");
        tvHumidity.setText("Humidity: --%");
        tvCurrentDate.setText("Date: --");
        // ivWeatherIcon.setImageResource(R.drawable.ic_weather_placeholder); // Commented out
        weatherBackgroundLayout.setBackgroundResource(R.drawable.sky); // Reset to default while loading

        String url = WEATHER_URL_PREFIX + cityName + "&appid=" + API_KEY + "&units=metric";

        RequestQueue queue = Volley.newRequestQueue(requireContext());

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        parseWeatherData(response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("WeatherApp", "Volley error: " + error.toString());

                        String errorMessage = "An unknown error occurred.";

                        if (error.networkResponse != null) {
                            int statusCode = error.networkResponse.statusCode;
                            String responseBody = new String(error.networkResponse.data);

                            if (statusCode == 404) {
                                errorMessage = "City not found. Please check the spelling.";
                            } else if (statusCode == 401) {
                                errorMessage = "API Key is invalid or missing. Please check your API Key.";
                                Log.e("WeatherApp", "HTTP 401 Unauthorized: " + responseBody);
                            } else if (statusCode >= 500) {
                                errorMessage = "Server error. Please try again later.";
                            } else {
                                errorMessage = "Error: HTTP " + statusCode + ". " + responseBody;
                            }
                            Log.e("WeatherApp", "HTTP Status Code: " + statusCode + ", Response Body: " + responseBody);
                        } else if (error.getMessage() != null && error.getMessage().contains("NoConnection")) {
                            errorMessage = "No internet connection. Please check your network settings.";
                        } else {
                            errorMessage = "Network error. Please try again.";
                        }
                        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show();
                        tvWeatherCity.setText("Error");
                        tvTemperature.setText("--°C");
                        tvCondition.setText("");
                        tvHumidity.setText("Humidity: --%");
                        tvCurrentDate.setText("Date: --");
                        // ivWeatherIcon.setImageResource(R.drawable.ic_weather_placeholder); // Commented out
                        weatherBackgroundLayout.setBackgroundResource(R.drawable.sky); // Keep default on error
                    }
                }
        );
        queue.add(jsonObjectRequest);
    }

    private void parseWeatherData(JSONObject response) {
        try {
            String city = response.getString("name");

            JSONArray weatherArray = response.getJSONArray("weather");
            JSONObject weatherObject = weatherArray.getJSONObject(0);
            String condition = weatherObject.getString("main"); // e.g., "Clouds", "Rain", "Clear"
            String iconCode = weatherObject.getString("icon");

            JSONObject mainObject = response.getJSONObject("main");
            double temp = mainObject.getDouble("temp");
            int humidity = mainObject.getInt("humidity");

            tvWeatherCity.setText("Weather in " + city);
            tvTemperature.setText(String.format(Locale.getDefault(), "%.0f°C", temp));
            tvCondition.setText(condition);
            tvHumidity.setText("Humidity: " + humidity + "%");
            tvCurrentDate.setText(new SimpleDateFormat("EEE, MMM dd", Locale.getDefault()).format(new Date()));

            // String iconUrl = ICON_URL_PREFIX + iconCode + "@2x.png"; // Commented out
            // Glide.with(this)
            //         .load(iconUrl)
            //         .placeholder(R.drawable.ic_weather_placeholder)
            //         .error(R.drawable.ic_weather_placeholder)
            //         .into(ivWeatherIcon); // Commented out

            // --- Dynamically change background based on weather condition ---
            setWeatherBackground(condition);

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Error parsing weather data from API response.", Toast.LENGTH_SHORT).show();
            Log.e("WeatherApp", "JSON Parsing error: " + e.getMessage());
            tvWeatherCity.setText("N/A");
            tvTemperature.setText("--°C");
            tvCondition.setText("Error");
            tvHumidity.setText("Humidity: --%");
            tvCurrentDate.setText("Date: --");
            // ivWeatherIcon.setImageResource(R.drawable.ic_weather_placeholder); // Commented out
            weatherBackgroundLayout.setBackgroundResource(R.drawable.sky); // Keep default on error
        }
    }

    private void setWeatherBackground(String condition) {
        if (weatherBackgroundLayout == null) {
            Log.e("HomeFragment", "weatherBackgroundLayout is null. Cannot set background.");
            return;
        }

        switch (condition.toLowerCase(Locale.getDefault())) {
            case "clear":
                weatherBackgroundLayout.setBackgroundResource(R.drawable.sunny);
                break;
            case "clouds":
                weatherBackgroundLayout.setBackgroundResource(R.drawable.cloudy);
                break;
            case "rain":
            case "drizzle":
            case "thunderstorm":
                weatherBackgroundLayout.setBackgroundResource(R.drawable.rainy);
                break;
            // You can add more cases for different weather conditions
            // such as "Snow", "Mist", "Fog", etc. and assign appropriate drawables.
            default:
                weatherBackgroundLayout.setBackgroundResource(R.drawable.sky); // Default background
                break;
        }
    }

    // --- Plant Data Fetching and Search Methods ---
    private void setupRecyclerView() {
        binding.plantsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        plantAdapter = new MyAdapter_5(new ArrayList<>(), getContext());
        plantAdapter.setOnItemClickListener(this);
        binding.plantsRecyclerView.setAdapter(plantAdapter);
    }

    private void fetchPlantData() {
        if (getContext() != null) {
            plantDataFetcher = new PlantDataFetcher(getContext(), this);
            plantDataFetcher.fetchPlantData();
        } else {
            Log.e("HomeFragment", "Context is null, cannot fetch plant data.");
        }
    }

    @Override
    public void onDataFetched(List<ListItem> allPlants, List<ListItem_2> floweringPlants,
                              List<ListItem_2> indoorPlants, List<ListItem_2> petFriendlyPlants,
                              List<ListItem_2> ediblePlants) {
        this.allPlants.clear();
        this.allPlants.addAll(allPlants);
        Log.d("HomeFragment", "Plant data successfully fetched and stored for search.");
        binding.plantsRecyclerView.setVisibility(View.GONE);
    }

    @Override
    public void onDataFetchError(String errorMessage) {
        Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
        Log.e("HomeFragment", "Error fetching plant data: " + errorMessage);
    }

    private void setupSearch() {
        binding.searchBar.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                binding.searchBar.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText == null || newText.isEmpty()) {
                    binding.plantsRecyclerView.setVisibility(View.GONE);
                } else {
                    binding.plantsRecyclerView.setVisibility(View.VISIBLE);
                }
                filterPlants(newText);
                return true;
            }
        });

        binding.searchBar.setOnCloseListener(() -> {
            binding.plantsRecyclerView.setVisibility(View.GONE);
            binding.searchBar.setQuery("", false);
            binding.searchBar.clearFocus();
            return false;
        });

        binding.searchBar.setOnQueryTextFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus && (binding.searchBar.getQuery() == null || binding.searchBar.getQuery().toString().isEmpty())) {
                binding.plantsRecyclerView.setVisibility(View.GONE);
            }
        });
    }

    private void filterPlants(String query) {
        List<ListItem> filteredPlants = new ArrayList<>();
        if (query == null || query.isEmpty()) {
            plantAdapter.setListItems(filteredPlants);
            return;
        }

        String lowerCaseQuery = query.toLowerCase(Locale.getDefault());

        for (ListItem plant : allPlants) {
            boolean matches = false;

            String commonName = plant.getcommon_name();
            if (commonName != null) {
                if (commonName.toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                    matches = true;
                }
            }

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

            if (matches) {
                filteredPlants.add(plant);
            }
        }
        plantAdapter.setListItems(filteredPlants);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        if (plantDataFetcher != null) {
            plantDataFetcher.cancelPendingRequests();
        }
    }

    @Override
    public void onItemClick(ListItem item) {
        binding.searchBar.setQuery("", false);
        binding.searchBar.clearFocus();
        binding.plantsRecyclerView.setVisibility(View.GONE);

        Intent intent = new Intent(getContext(), description_main.class);
        intent.putExtra("PLANT_COMMON_NAME", item.getcommon_name());
        intent.putExtra("PLANT_IMAGE_URL", item.getImage_Url());
        intent.putExtra("PLANT_DESCRIPTION", item.getDescription());

        ArrayList<String> categoryList = new ArrayList<>(item.getCategory());
        intent.putExtra("PLANT_CATEGORY", categoryList);

        intent.putExtra("PLANT_SCIENCE_NAME", item.getScience());
        intent.putExtra("PLANT_WATER_CARE", item.getWater());
        intent.putExtra("PLANT_LIGHT_CARE", item.getLight());
        intent.putExtra("PLANT_HUMIDITY", item.getHumid());
        intent.putExtra("PLANT_HEIGHT", item.getHeight());

        ArrayList<String> shortDescList = item.getShort_desc();
        intent.putExtra("PLANT_SHORT_DESCRIPTION", shortDescList != null ? shortDescList : new ArrayList<String>());

        // This check is generally not needed if you're using Fragment.startActivity
        // as getContext() from a Fragment will usually return the hosting Activity.
        // If it somehow returns an Application context in certain edge cases, the flag is useful.
        if (getContext() != null && !(getContext() instanceof android.app.Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        startActivity(intent);
    }

    private void toggleSoilTypeContentVisibility() {
        if (soilTypeContentLayout.getVisibility() == View.VISIBLE) {
            soilTypeContentLayout.setVisibility(View.GONE);
            ObjectAnimator.ofFloat(soilTypeArrow, "rotation", 270f, 90f).setDuration(200).start();
            isSoilTypeExpanded = false;
        } else {
            soilTypeContentLayout.setVisibility(View.VISIBLE);
            ObjectAnimator.ofFloat(soilTypeArrow, "rotation", 90f, 270f).setDuration(200).start();
            isSoilTypeExpanded = true;
        }
    }

    private void toggleSoilTypeContentVisibility_1() {
        if (soilTypeContentLayout_1.getVisibility() == View.VISIBLE) {
            soilTypeContentLayout_1.setVisibility(View.GONE);
            ObjectAnimator.ofFloat(soilTypeArrow_1, "rotation", 270f, 90f).setDuration(200).start();
            isSoilType1Expanded = false;
        } else {
            soilTypeContentLayout_1.setVisibility(View.VISIBLE);
            ObjectAnimator.ofFloat(soilTypeArrow_1, "rotation", 90f, 270f).setDuration(200).start();
            isSoilType1Expanded = true;
        }
    }

    private void toggleSoilTypeContentVisibility_2() {
        if (soilTypeContentLayout_2.getVisibility() == View.VISIBLE) {
            soilTypeContentLayout_2.setVisibility(View.GONE);
            ObjectAnimator.ofFloat(soilTypeArrow_2, "rotation", 270f, 90f).setDuration(200).start();
            isSoilType2Expanded = false;
        } else {
            soilTypeContentLayout_2.setVisibility(View.VISIBLE);
            ObjectAnimator.ofFloat(soilTypeArrow_2, "rotation", 90f, 270f).setDuration(200).start();
            isSoilType2Expanded = true;
        }
    }
}