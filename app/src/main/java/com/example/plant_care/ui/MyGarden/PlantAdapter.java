package com.example.plant_care.ui.MyGarden;

import android.graphics.RenderEffect; // Import RenderEffect
import android.graphics.Shader;       // Import Shader
import android.os.Build;              // Import Build for SDK version check
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.LinearLayout; // Import LinearLayout (or whatever ViewGroup you used)


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_care.R;
import com.squareup.picasso.Picasso;

import java.util.List;

public class PlantAdapter extends RecyclerView.Adapter<PlantAdapter.PlantViewHolder> {

    private List<Plant> plantList;
    private OnItemClickListener listener;
    private OnRemoveClickListener removeClickListener;

    private int visibleRemoveButtonPosition = RecyclerView.NO_POSITION; // Tracks which item's remove button is visible

    public interface OnItemClickListener {
        void onItemClick(Plant plant);
    }

    public interface OnRemoveClickListener {
        void onRemoveClick(Plant plant);
    }

    public PlantAdapter(List<Plant> plantList, OnItemClickListener listener, OnRemoveClickListener removeClickListener) {
        this.plantList = plantList;
        this.listener = listener;
        this.removeClickListener = removeClickListener;
    }

    public void setPlants(List<Plant> plants) {
        this.plantList = plants;
        this.visibleRemoveButtonPosition = RecyclerView.NO_POSITION; // Reset visibility state on data change
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PlantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_plant, parent, false);
        return new PlantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlantViewHolder holder, int position) {
        Plant plant = plantList.get(position);

        // Apply data
        holder.plantNameTextView.setText(plant.getCommonName());
        holder.plantDescTextView.setText(plant.getDescription());

        if (plant.getImageUrl() != null && !plant.getImageUrl().isEmpty()) {
            Picasso.get()
                    .load(plant.getImageUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(holder.plantImageView);
        } else {
            holder.plantImageView.setImageResource(R.drawable.ic_launcher_background);
        }

        // --- Manage Blur and Button Visibility ---
        if (position == visibleRemoveButtonPosition) {
            holder.removeButton.setVisibility(View.VISIBLE);
            holder.threeDotButton.setVisibility(View.GONE); // Hide three-dot when remove button is shown
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                holder.plantDetailsContainer.setRenderEffect(
                        RenderEffect.createBlurEffect(15f, 15f, Shader.TileMode.CLAMP)
                );
            }
        } else {
            holder.removeButton.setVisibility(View.GONE);
            holder.threeDotButton.setVisibility(View.VISIBLE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                holder.plantDetailsContainer.setRenderEffect(null);
            }
        }

        // --- Set Click Listeners ---
        // Click listener for the entire item (unless remove button is visible)
        holder.itemView.setOnClickListener(v -> {
            // If the remove button is visible for THIS item, clicking the item should hide it
            if (visibleRemoveButtonPosition == position) {
                int oldVisiblePosition = visibleRemoveButtonPosition;
                visibleRemoveButtonPosition = RecyclerView.NO_POSITION; // Hide it
                notifyItemChanged(oldVisiblePosition); // Rebind to remove blur/hide button
            } else {
                listener.onItemClick(plant); // Normal item click
            }
        });


        // Click listener for the three-dot button
        holder.threeDotButton.setOnClickListener(v -> {
            int oldVisiblePosition = visibleRemoveButtonPosition;

            if (visibleRemoveButtonPosition == position) {
                // If this item's button is already visible, hide it
                visibleRemoveButtonPosition = RecyclerView.NO_POSITION;
            } else {
                // Hide any previously visible button, then show this one
                visibleRemoveButtonPosition = position;
            }

            // Notify only affected items to trigger onBindViewHolder and update visibility/blur
            if (oldVisiblePosition != RecyclerView.NO_POSITION) {
                notifyItemChanged(oldVisiblePosition);
            }
            if (visibleRemoveButtonPosition != RecyclerView.NO_POSITION) {
                notifyItemChanged(visibleRemoveButtonPosition);
            }
        });

        // Click listener for the remove button
        holder.removeButton.setOnClickListener(v -> {
            // Reset the visible position when an item is removed
            visibleRemoveButtonPosition = RecyclerView.NO_POSITION;
            removeClickListener.onRemoveClick(plant);
        });
    }

    @Override
    public int getItemCount() {
        return plantList.size();
    }

    static class PlantViewHolder extends RecyclerView.ViewHolder {
        ImageView plantImageView;
        TextView plantNameTextView;
        TextView plantDescTextView;
        ImageButton threeDotButton;
        Button removeButton;
        LinearLayout plantDetailsContainer; // Reference to the container that gets blurred

        public PlantViewHolder(@NonNull View itemView) {
            super(itemView);
            plantImageView = itemView.findViewById(R.id.imageView_1);
            plantNameTextView = itemView.findViewById(R.id.textViewHead);
            plantDescTextView = itemView.findViewById(R.id.textViewDesc);
            threeDotButton = itemView.findViewById(R.id.three_dot_button);
            removeButton = itemView.findViewById(R.id.remove_button);
            plantDetailsContainer = itemView.findViewById(R.id.plant_details_container); // Initialize the container
        }
    }
}