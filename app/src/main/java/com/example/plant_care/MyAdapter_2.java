package com.example.plant_care;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_care.ui.des.description_main;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Callback;

import java.util.List;

public class MyAdapter_2 extends RecyclerView.Adapter<MyAdapter_2.ViewHolder2> {

    private static final String TAG = "MyAdapter_2_Debug"; // Tag for Logcat
    private List<ListItem_2> listItems2;
    private Context context;

    public MyAdapter_2(List<ListItem_2> listItems2, Context context) {
        this.listItems2 = listItems2;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder2 onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d(TAG, "onCreateViewHolder: Inflating list_item_2.xml");
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_2, parent, false);
        return new ViewHolder2(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder2 holder, int position) {
        Log.d(TAG, "onBindViewHolder: Binding position " + position + " out of " + getItemCount() + " items.");

        if (position < 0 || position >= listItems2.size()) {
            Log.e(TAG, "onBindViewHolder: Invalid position " + position + ". List size: " + listItems2.size() + ". Skipping bind for this item.");
            holder.textViewHead2.setText("Error");
            holder.imageView2.setImageResource(R.drawable.ic_launcher_background); // Use specific error image
            if (holder.desc_data_2 != null) holder.desc_data_2.setOnClickListener(null);
            return;
        }

        final ListItem_2 listItem2 = listItems2.get(position);

        if (listItem2 == null) {
            Log.e(TAG, "onBindViewHolder: ListItem_2 is null at position " + position + ". Setting default content.");
            holder.textViewHead2.setText("N/A");
            holder.imageView2.setImageResource(R.drawable.ic_launcher_background);
            if (holder.desc_data_2 != null) {
                holder.desc_data_2.setOnClickListener(null);
                holder.desc_data_2.setClickable(false);
            }
            return;
        }

        String commonName2 = listItem2.getcommon_name_2();
        if (commonName2 != null && !commonName2.isEmpty()) {
            holder.textViewHead2.setText(commonName2);
        } else {
            holder.textViewHead2.setText("Unknown");
            Log.w(TAG, "Common name is null or empty for item at position: " + position);
        }

        String imageUrl2 = listItem2.getImage_Url_2();
        if (imageUrl2 != null && !imageUrl2.isEmpty()) {
            Picasso.get()
                    .load(imageUrl2)
                    .placeholder(R.drawable.ic_launcher_background) // Use specific placeholder image
                    .error(R.drawable.ic_launcher_background) // Use specific error image
                    .into(holder.imageView2, new Callback() {
                        @Override
                        public void onSuccess() { /* Image loaded */ }

                        @Override
                        public void onError(Exception e) {
                            Log.e(TAG, "Picasso error loading image for: " + commonName2 + ", URL: " + imageUrl2 + ", Error: " + e.getMessage());
                            holder.imageView2.setImageResource(R.drawable.ic_launcher_background);
                        }
                    });
        } else {
            holder.imageView2.setImageResource(R.drawable.ic_launcher_background); // Use specific no image available drawable
            Log.w(TAG, "Image URL is null or empty for item: " + commonName2 + " at position: " + position);
        }

        if (holder.desc_data_2 != null) {
            holder.desc_data_2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(context, description_main.class);

                    intent.putExtra("PLANT_COMMON_NAME", listItem2.getcommon_name_2());
                    intent.putExtra("PLANT_IMAGE_URL", listItem2.getImage_Url_2());

                    // --- CRUCIAL: Correct mapping of data to Intent extras ---
                    intent.putExtra("PLANT_DESCRIPTION", listItem2.getDesc_2()); // This is the full description
                    intent.putExtra("PLANT_CATEGORY", listItem2.getCategory());
                    intent.putExtra("PLANT_SHORT_DESCRIPTION", listItem2.getShort_desc()); // This is the short description

                    // NEW: Pass the additional details
                    intent.putExtra("PLANT_SCIENCE_NAME", listItem2.getScience());
                    intent.putExtra("PLANT_WATER_CARE", listItem2.getWater());
                    intent.putExtra("PLANT_LIGHT_CARE", listItem2.getLight());
                    intent.putExtra("PLANT_HUMIDITY", listItem2.getHumid());
                    intent.putExtra("PLANT_HEIGHT", listItem2.getHeight());


                    if (!(context instanceof android.app.Activity)) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    }
                    context.startActivity(intent);
                }
            });
            holder.desc_data_2.setClickable(true);
            holder.desc_data_2.setFocusable(true);
        } else {
            Log.e(TAG, "desc_data_2 LinearLayout (ID: R.id.layout_flower) not found in list_item_2.xml for position: " + position + ". Click listener not set.");
        }
    }

    @Override
    public int getItemCount() {
        return listItems2.size();
    }

    public static class ViewHolder2 extends RecyclerView.ViewHolder {
        public TextView textViewHead2;
        public ImageView imageView2;
        public LinearLayout desc_data_2;

        public ViewHolder2(@NonNull View itemView) {
            super(itemView);
            textViewHead2 = itemView.findViewById(R.id.textViewHead_2);
            imageView2 = itemView.findViewById(R.id.imageView_2);
            desc_data_2 = itemView.findViewById(R.id.layout_flower);
        }
    }
}