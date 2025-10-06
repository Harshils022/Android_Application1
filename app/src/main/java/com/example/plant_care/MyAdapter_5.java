package com.example.plant_care;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout; // Correctly using RelativeLayout
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_care.ui.des.description_main;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Callback;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Corrected: MyAdapter_5 should extend RecyclerView.Adapter with its own ViewHolder
public class MyAdapter_5 extends RecyclerView.Adapter<MyAdapter_5.ViewHolder> {

    private static final String TAG = "MyAdapter_5"; // Changed TAG for clarity
    private List<ListItem> listItems;
    private Context context;
    private OnItemClickListener itemClickListener;

    // Define the interface for item clicks
    public interface OnItemClickListener {
        void onItemClick(ListItem item);
    }

    // Constructor should match the class name
    public MyAdapter_5(List<ListItem> listItems, Context context) {
        this.listItems = listItems;
        this.context = context;
    }

    // Method to set the listener from the outside (e.g., from HomeFragment)
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_22, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Log.d(TAG, "onBindViewHolder: Binding position " + position + " out of " + getItemCount() + " items.");

        if (position < 0 || position >= listItems.size()) {
            Log.e(TAG, "onBindViewHolder: Invalid position " + position + ". List size: " + listItems.size() + ". Skipping bind.");
            return;
        }

        final ListItem listItem = listItems.get(position);

        if (listItem == null) {
            Log.e(TAG, "onBindViewHolder: ListItem is null at position " + position + ". Setting default content.");
            holder.textViewHead.setText("N/A");
            holder.textViewDesc.setText("No data available."); // Assuming textViewDesc is always intended to be used
            holder.imageView.setImageResource(R.drawable.ic_launcher_background);
            if (holder.desc_data != null) {
                holder.desc_data.setOnClickListener(null);
                holder.desc_data.setClickable(false);
            }
            return;
        }

        String commonName = listItem.getcommon_name();
        if (commonName != null && !commonName.isEmpty()) {
            holder.textViewHead.setText(commonName);
        } else {
            holder.textViewHead.setText("Unknown Plant");
            Log.w(TAG, "Common name is null or empty for item at position: " + position);
        }

        String description = listItem.getDescription(); // Assuming getDescription() exists in ListItem
        if (description != null && !description.isEmpty()) {
            holder.textViewDesc.setText(description);
        } else {
            holder.textViewDesc.setText("No description available.");
            Log.w(TAG, "Description is null or empty for item at position: " + position);
        }


        String imageUrl = listItem.getImage_Url();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Picasso.get()
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(holder.imageView, new Callback() {
                        @Override
                        public void onSuccess() {
                            Log.d(TAG, "Image loaded successfully for: " + commonName);
                        }

                        @Override
                        public void onError(Exception e) {
                            Log.e(TAG, "Picasso error loading image for: " + commonName + ", URL: " + imageUrl + ", Error: " + e.getMessage());
                            holder.imageView.setImageResource(R.drawable.ic_launcher_background);
                        }
                    });
        } else {
            holder.imageView.setImageResource(R.drawable.ic_launcher_background);
            Log.w(TAG, "Image URL is null or empty for item: " + commonName + " at position: " + position);
        }

        if (holder.desc_data != null) {
            holder.desc_data.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (itemClickListener != null) {
                        itemClickListener.onItemClick(listItem);
                    }
                }
            });
            holder.desc_data.setClickable(true);
            holder.desc_data.setFocusable(true);
        } else {
            Log.e(TAG, "desc_data RelativeLayout (ID: R.id.desc_data) not found in list_item_22.xml for position: " + position + ". Click listener not set.");
        }
    }

    @Override
    public int getItemCount() {
        return listItems.size();
    }

    public void setListItems(List<ListItem> newItems) {
        this.listItems = newItems;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView textViewHead;
        public TextView textViewDesc;
        public ImageView imageView;
        public RelativeLayout desc_data;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // *** IMPORTANT: Updated these IDs to match list_item_22.xml ***
            textViewHead = itemView.findViewById(R.id.textViewHead_1000);
            textViewDesc = itemView.findViewById(R.id.textViewDesc_1000);
            imageView = itemView.findViewById(R.id.imageView_1000);
            desc_data = itemView.findViewById(R.id.desc_data);
        }
    }
}