package com.example.plant_care; // Consider moving this to com.example.plant_care.ui.diagnose

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity; // Correctly extends AppCompatActivity

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

// This class is now correctly an AppCompatActivity
public class diagnose extends AppCompatActivity {

    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private Bitmap selectedImageBitmap;

    // UI elements declared directly
    private ImageView plantImageView;
    private Button selectImageButton;
    private Button diagnoseButton;
    private TextView resultTextView;
    private ProgressBar progressBar;

    private final String GEMINI_API_KEY = "AIzaSyBHMgF1T4ZLazzb02C9CqFzRDbFE7FFVVY";

    // This is the correct lifecycle method for an Activity
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Set the layout for this Activity
        // Make sure R.layout.diagnose exists and defines your UI elements
        setContentView(R.layout.diagnose);

        // Initialize UI elements using findViewById directly on the Activity's view hierarchy
        plantImageView = findViewById(R.id.plantImageView);
        selectImageButton = findViewById(R.id.select_ImageButton);
        diagnoseButton = findViewById(R.id.diagnose_Button);
        resultTextView = findViewById(R.id.resultTextView);
        progressBar = findViewById(R.id.progress_Bar);

        // Initialize the ActivityResultLauncher for picking an image
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) { // Use RESULT_OK directly for Activity
                        Uri imageUri = result.getData().getData();
                        try {
                            selectedImageBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri); // Use this.getContentResolver()
                            plantImageView.setImageBitmap(selectedImageBitmap);
                            diagnoseButton.setEnabled(true);
                            resultTextView.setText("Image selected. Ready to diagnose.");
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show(); // Use this for context
                            diagnoseButton.setEnabled(false);
                            resultTextView.setText("Error: Could not load selected image.");
                        }
                    } else {
                        Toast.makeText(this, "Image selection cancelled.", Toast.LENGTH_SHORT).show(); // Use this for context
                        diagnoseButton.setEnabled(selectedImageBitmap != null);
                    }
                }
        );

        // Set click listener for the select image button
        selectImageButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        // Set click listener for the diagnose button
        diagnoseButton.setOnClickListener(v -> {
            if (selectedImageBitmap != null) {
                // Check if API key is set
                if (GEMINI_API_KEY.equals("YOUR_GEMINI_API_KEY_HERE") || GEMINI_API_KEY.isEmpty()) {
                    Toast.makeText(this, "Please replace 'YOUR_GEMINI_API_KEY_HERE' with your actual Gemini API Key.", Toast.LENGTH_LONG).show(); // Use this for context
                    resultTextView.setText("API Key not set. Please update the code.");
                    return;
                }
                diagnosePlant();
            } else {
                Toast.makeText(this, "Please select an image first", Toast.LENGTH_SHORT).show(); // Use this for context
                resultTextView.setText("No image selected to diagnose.");
            }
        });

        // Initially disable diagnose button until an image is selected
        diagnoseButton.setEnabled(false);
    }

    private void diagnosePlant() {
        setUiLoadingState(true);

        String base64Image = encodeBitmapToBase64(selectedImageBitmap);
        callGeminiApi(base64Image);
    }

    private String encodeBitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.NO_WRAP);
    }

    private void callGeminiApi(String base64Image) {
        // Use 'this' or getApplicationContext() for Volley in an Activity
        RequestQueue queue = Volley.newRequestQueue(this);
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent?key=" + GEMINI_API_KEY;

        JSONObject requestBody = new JSONObject();
        try {
            JSONArray contentsArray = new JSONArray();
            JSONObject contentObject = new JSONObject();
            JSONArray partsArray = new JSONArray();

            JSONObject textPart = new JSONObject();
            textPart.put("text", "You are a botanist and plant pathologist. Your role is to identify plant diseases from images and provide concise, actionable solutions. Analyze this image of a plant. Identify any diseases, pests, or nutritional deficiencies. " +
                    "If a problem is found, provide a clear diagnosis and suggest both organic and chemical treatment solutions. " +
                    "If the plant appears healthy, state that. Structure your response clearly with headings like 'Diagnosis:', 'Organic Solutions:', and 'Chemical Solutions:'. Focus on brevity, ideally limiting to the most critical 3-5 points per section.");
            partsArray.put(textPart);

            JSONObject inlineDataPart = new JSONObject();
            inlineDataPart.put("mime_type", "image/jpeg");
            inlineDataPart.put("data", base64Image);
            JSONObject imagePart = new JSONObject();
            imagePart.put("inline_data", inlineDataPart);
            partsArray.put(imagePart);

            contentObject.put("parts", partsArray);
            contentsArray.put(contentObject);

            requestBody.put("contents", contentsArray);
            requestBody.put("generationConfig", new JSONObject().put("maxOutputTokens", 200));

        } catch (JSONException e) {
            e.printStackTrace();
            setUiLoadingState(false);
            resultTextView.setText("Error: Failed to build request JSON for Gemini: " + e.getMessage());
            Toast.makeText(this, "Internal app error.", Toast.LENGTH_SHORT).show(); // Use this for context
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, requestBody,
                response -> {
                    setUiLoadingState(false);
                    try {
                        String diagnosisResult = response.getJSONArray("candidates")
                                .getJSONObject(0)
                                .getJSONObject("content")
                                .getJSONArray("parts")
                                .getJSONObject(0)
                                .getString("text");

//                        String[] lines = diagnosisResult.split("\n");
//                        StringBuilder limitedText = new StringBuilder();
//                        boolean truncated = false;
//                        for (int i = 0; i < Math.min(lines.length, 5); i++) {
//                            limitedText.append(lines[i]);
//                            if (i < Math.min(lines.length, 5) - 1) {
//                                limitedText.append("\n");
//                            }
//                        }
//                        if (lines.length > 5) {
//                            limitedText.append("\n...");
//                            truncated = true;
//                        }

                        resultTextView.setText(diagnosisResult.toString());
//                        if (truncated) {
//                            Toast.makeText(this, "Full diagnosis available in Logcat.", Toast.LENGTH_LONG).show(); // Use this for context
//                            android.util.Log.d("FullDiagnosis", diagnosisResult);
//                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        resultTextView.setText("Error: Failed to parse the Gemini response. " + e.getMessage());
                        Toast.makeText(this, "Error processing AI response.", Toast.LENGTH_SHORT).show(); // Use this for context
                    }
                },
                error -> {
                    setUiLoadingState(false);
                    String errorMessage = "An unknown API error occurred.";
                    String rawErrorBody = "";
                    if (error.networkResponse != null && error.networkResponse.data != null) {
                        try {
                            rawErrorBody = new String(error.networkResponse.data);
                            JSONObject errorJson = new JSONObject(rawErrorBody);
                            if (errorJson.has("error") && errorJson.getJSONObject("error").has("message")) {
                                errorMessage = errorJson.getJSONObject("error").getString("message");
                            } else {
                                errorMessage = "Unknown API error format.";
                            }
                        } catch (Exception e) {
                            errorMessage = "Error parsing API error response. " + e.getMessage();
                        }
                    }

                    if (error instanceof com.android.volley.NoConnectionError || error instanceof com.android.volley.TimeoutError) {
                        errorMessage = "No internet connection or request timed out. Please check your network.";
                    } else if (error instanceof com.android.volley.AuthFailureError) {
                        errorMessage = "Authentication failed. Check your API key.";
                    } else if (error instanceof com.android.volley.ServerError) {
                        errorMessage = "Server error from Gemini. Please try again later. (Code: " + (error.networkResponse != null ? error.networkResponse.statusCode : "N/A") + ")";
                    } else if (error instanceof com.android.volley.ParseError) {
                        errorMessage = "Received unreadable response from server.";
                    } else {
                        errorMessage = "General network error: " + error.getMessage();
                    }

                    resultTextView.setText("API Error: " + errorMessage);
                    Toast.makeText(this, "API Error: " + errorMessage, Toast.LENGTH_LONG).show(); // Use this for context
                    error.printStackTrace();
                    if (!rawErrorBody.isEmpty()) {
                        android.util.Log.e("API_Error_Raw", rawErrorBody);
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        jsonObjectRequest.setRetryPolicy(new com.android.volley.DefaultRetryPolicy(
                60000,
                com.android.volley.DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        queue.add(jsonObjectRequest);
    }

    private void setUiLoadingState(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            diagnoseButton.setEnabled(false);
            selectImageButton.setEnabled(false);
            resultTextView.setText("Diagnosing... This may take a moment.");
        } else {
            progressBar.setVisibility(View.GONE);
            diagnoseButton.setEnabled(true);
            selectImageButton.setEnabled(true);
        }
    }
}