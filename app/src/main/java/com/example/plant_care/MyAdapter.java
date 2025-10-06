package com.example.plant_care;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout; // Corrected: MyAdapter's ViewHolder should also use RelativeLayout
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_care.ui.des.description_main;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Callback;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects; // No longer needed if not used.

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.ViewHolder> {

    private static final String TAG = "MyAdapter";
    private List<ListItem> listItems;
    private Context context;
    private OnItemClickListener itemClickListener; // This interface might become redundant if you use the direct Intent approach.
    // I'll keep it for now but structure the direct Intent in onClick.


    // The onItemClick interface might be less useful if you directly handle Intent in adapter.
    // However, if you want to allow external handling of clicks, keep it.
    // For consistency with MyAdapter_2, we will move the Intent logic directly into the ViewHolder's onClick.
    public interface OnItemClickListener {
        void onItemClick(ListItem item); // This will still be called, but the Intent logic moves.
    }

    public MyAdapter(List<ListItem> listItems, Context context) {
        this.listItems = listItems;
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item, parent, false); // Inflates list_item.xml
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
            if (holder.textViewDesc != null) {
                holder.textViewDesc.setText("No data available.");
            }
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

        String description = listItem.getDescription(); // Assuming ListItem has getDescription()
        if (holder.textViewDesc != null) {
            if (description != null && !description.isEmpty()) {
                holder.textViewDesc.setText(description);
            } else {
                holder.textViewDesc.setText("No description available.");
                Log.w(TAG, "Description is null or empty for item at position: " + position);
            }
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

        // --- UPDATED: Click Listener to match MyAdapter_2's Intent passing ---
        if (holder.desc_data != null) {
            holder.desc_data.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    // Call the interface listener if it's set
                    if (itemClickListener != null) {
                        itemClickListener.onItemClick(listItem);
                    }

                    // Direct Intent to description_main, mirroring MyAdapter_2
                    Intent intent = new Intent(context, description_main.class);

                    intent.putExtra("PLANT_COMMON_NAME", listItem.getcommon_name());
                    intent.putExtra("PLANT_IMAGE_URL", listItem.getImage_Url());

                    // --- CRUCIAL: Pass ALL the data fields ---
                    intent.putExtra("PLANT_DESCRIPTION", listItem.getDescription());
                    intent.putExtra("PLANT_CATEGORY", listItem.getCategory());
                    intent.putExtra("PLANT_SHORT_DESCRIPTION", listItem.getShort_desc());

                    // Assuming ListItem has these methods:
                    intent.putExtra("PLANT_SCIENCE_NAME", listItem.getScience());
                    intent.putExtra("PLANT_WATER_CARE", listItem.getWater());
                    intent.putExtra("PLANT_LIGHT_CARE", listItem.getLight());
                    intent.putExtra("PLANT_HUMIDITY", listItem.getHumid());
                    intent.putExtra("PLANT_HEIGHT", listItem.getHeight());

                    // Add NEW_TASK flag if the context is not an Activity (e.g., from Application context)
                    if (!(context instanceof android.app.Activity)) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    }
                    context.startActivity(intent);
                }
            });
            holder.desc_data.setClickable(true);
            holder.desc_data.setFocusable(true);
        } else {
            Log.e(TAG, "desc_data RelativeLayout (ID: R.id.desc_data) not found in list_item.xml for position: " + position + ". Click listener not set.");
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
            textViewHead = itemView.findViewById(R.id.textViewHead);
            textViewDesc = itemView.findViewById(R.id.textViewDesc);
            imageView = itemView.findViewById(R.id.imageView_1);
            desc_data = itemView.findViewById(R.id.desc_data); // Ensure list_item.xml has this ID
        }
    }
}