package com.example.plant_care.ui.home;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.example.plant_care.ListItem;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

public class DataFetcher {

    public interface DataFetchListener {
        void onDataFetched(List<ListItem> plants);
        void onError(String message);
    }

    public static void fetchPlants(Context context, String githubUrl, DataFetchListener listener) {
        RequestQueue queue = Volley.newRequestQueue(context);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, githubUrl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Parse the JSON response
                        Gson gson = new Gson();
                        Type plantListType = new TypeToken<List<ListItem>>(){}.getType();
                        List<ListItem> plants = gson.fromJson(response, plantListType);
                        listener.onDataFetched(plants);
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                listener.onError("Error fetching data: " + error.getMessage());
            }
        });

        queue.add(stringRequest);
    }
}
