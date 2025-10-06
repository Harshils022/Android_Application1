package com.example.plant_care.ui.notifications;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewAnimationUtils; // Import for CircularReveal
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.android.volley.Request;
import com.android.volley.toolbox.Volley;
import com.example.plant_care.MainActivity; // Import MainActivity to access ARG constants
import com.example.plant_care.databinding.FragmentNotificationsBinding;
import com.example.plant_care.utils.VolleyMultipartRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

public class NotificationsFragment extends Fragment {

    private FragmentNotificationsBinding binding;
    private final String apiKey = "2b10Bu1CItkNQsHoBuzTC7TRNe"; // Keep your API key
    private final String apiUrl = "https://my-api.plantnet.org/v2/identify/all"; // Keep your API URL

    // Variables to store FAB coordinates, initialized to default (center)
    private int revealCenterX = 0;
    private int revealCenterY = 0;

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                    Bitmap bitmap = (Bitmap) result.getData().getExtras().get("data");
                    binding.plantImageView.setImageBitmap(bitmap);
                    uploadImageAndIdentify(bitmap);
                }
            }
    );

    // This method is called very early in the fragment lifecycle.
    // Use it to retrieve arguments before view creation.
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            revealCenterX = getArguments().getInt(MainActivity.ARG_CX, 0);
            revealCenterY = getArguments().getInt(MainActivity.ARG_CY, 0);
        }
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        NotificationsViewModel notificationsViewModel =
                new ViewModelProvider(this).get(NotificationsViewModel.class);

        binding = FragmentNotificationsBinding.inflate(inflater, container, false);
        View root = binding.getRoot(); // This is the LinearLayout root from fragment_notifications.xml

        // Initially hide the root view so it can be revealed
        root.setVisibility(View.INVISIBLE); // CRITICAL for reveal animation

        notificationsViewModel.getText().observe(getViewLifecycleOwner(), text -> {
            binding.resultTextView.setText(text);
        });

        binding.scanButton.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.CAMERA}, 101);
            } else {
                openCamera();
            }
        });

        return root;
    }

    // This method is called after onCreateView and ensures the view is laid out and measured.
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Perform the circular reveal animation after the view is fully laid out.
        // The post() method ensures the view's dimensions (width, height) are available.
        view.post(() -> {
            // Get the fragment's view's location on screen (top-left)
            int[] fragmentViewLocation = new int[2];
            view.getLocationOnScreen(fragmentViewLocation);

            // Adjust the FAB's coordinates to be relative to the fragment's view.
            // This is crucial for the reveal to accurately start from the FAB's original position
            // relative to the fragment's bounds.
            int relativeRevealCenterX = revealCenterX - fragmentViewLocation[0];
            int relativeRevealCenterY = revealCenterY - fragmentViewLocation[1];

            // Calculate the final radius for the reveal to cover the entire view.
            // Since the fragment's root view will likely match the parent (the screen),
            // this will cover the whole screen.
            int finalRadius = Math.max(view.getWidth(), view.getHeight());

            // Create the circular reveal animator
            Animator anim = ViewAnimationUtils.createCircularReveal(view, relativeRevealCenterX, relativeRevealCenterY, 0, finalRadius);
            anim.setDuration(500); // Set desired duration in milliseconds (e.g., 500 for half a second)

            // Optional: Add a listener for when the animation ends
            anim.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    // Animation finished, you can perform any follow-up actions here
                }
            });

            // Make the view visible just before starting the animation
            view.setVisibility(View.VISIBLE);
            // Start the animation
            anim.start();
        });
    }


    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            cameraLauncher.launch(cameraIntent);
        } else {
            Toast.makeText(getContext(), "Camera app not available", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadImageAndIdentify(Bitmap bitmap) {
        binding.resultTextView.setText("Identifying plant...");

        String fullUrl = apiUrl + "?api-key=" + apiKey;

        VolleyMultipartRequest request = new VolleyMultipartRequest(Request.Method.POST, fullUrl,
                response -> {
                    try {
                        JSONObject json = new JSONObject(new String(response.data));
                        parsePlantNetResponse(json);
                    } catch (JSONException e) {
                        binding.resultTextView.setText("Response error.");
                        Log.e("PlantNet Error", "JSON parsing error: " + e.getMessage());
                    }
                },
                error -> {
                    binding.resultTextView.setText("Identification failed.");
                    Log.e("PlantNet Error", "Volley error: " + error.toString());
                }) {

            @Override
            public Map<String, DataPart> getByteData() {
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                Map<String, DataPart> params = new HashMap<>();
                params.put("images", new DataPart("plant.jpg", stream.toByteArray(), "image/jpeg"));
                return params;
            }
        };

        Volley.newRequestQueue(requireContext()).add(request);
    }

    private void parsePlantNetResponse(JSONObject response) throws JSONException {
        StringBuilder result = new StringBuilder("Results:\n");

        if (response.has("results")) {
            JSONArray results = response.getJSONArray("results");
            if (results.length() > 0) {
                JSONObject topResult = results.getJSONObject(0);
                JSONObject species = topResult.getJSONObject("species");
                String scientificName = species.getString("scientificNameWithoutAuthor");
                double confidence = topResult.getDouble("score") * 100;

                result.append("Scientific Name: ").append(scientificName).append("\n");
                result.append("Confidence: ").append(String.format("%.2f", confidence)).append("%\n");

                if (species.has("commonNames")) {
                    JSONArray names = species.getJSONArray("commonNames");
                    result.append("Common Names: ");
                    for (int i = 0; i < names.length(); i++) {
                        result.append(names.getString(i));
                        if (i < names.length() - 1) result.append(", ");
                    }
                }
            } else {
                result.append("No matches found.");
            }
        } else {
            result.append("No 'results' array in response.");
        }

        binding.resultTextView.setText(result.toString());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}