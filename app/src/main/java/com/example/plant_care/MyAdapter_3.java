package com.example.plant_care;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.plant_care.ui.des.description_main; // This import is actually not needed if intent is started in Activity
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

import java.util.List;
import java.util.ArrayList; // Added for ArrayList type if Category/Short_desc are lists

public class MyAdapter_3 extends RecyclerView.Adapter<MyAdapter_3.ViewHolder2> {

    private List<ListItem_2> listItems2;
    private Context context;
    private OnItemClickListener listener; // Declare the listener

    // 1. Interface for click events
    public interface OnItemClickListener {
        void onItemClick(ListItem_2 item);
    }

    // 2. Method to set the listener from the Activity/Fragment
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public MyAdapter_3(List<ListItem_2> listItems2, Context context) {
        this.listItems2 = listItems2;
        this.context = context;
    }

    // 4. Method to update the data in the adapter (Crucial for search filtering)
    public void setListItems(List<ListItem_2> newList) {
        this.listItems2.clear();
        this.listItems2.addAll(newList);
        notifyDataSetChanged(); // Notify RecyclerView that data has changed
    }


    @NonNull
    @Override
    public ViewHolder2 onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.inout_list, parent, false);
        return new ViewHolder2(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder2 holder, int position) {
        ListItem_2 listItem2 = listItems2.get(position);

        holder.textViewHead2.setText(listItem2.getcommon_name_2());

        String imageUrl = listItem2.getImage_Url_2();

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Picasso.get()
                    .load(imageUrl)
                    .placeholder(R.drawable.back_rect) // Ensure back_rect exists or use another drawable
                    .error(R.drawable.back_rect) // Ensure back_rect exists or use another drawable
                    .into(holder.imageView2, new Callback() {
                        @Override
                        public void onSuccess() {
                            // Image loaded successfully
                        }

                        @Override
                        public void onError(Exception e) {
                            e.printStackTrace(); // Log the error for debugging
                            // Picasso automatically sets the error drawable, no need to set here again.
                        }
                    });
        } else {
            holder.imageView2.setImageResource(R.drawable.ic_launcher_background); // Use a default image if URL is null/empty
        }

        // 3. Delegate click handling to the listener
        holder.packed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (listener != null) {
                    listener.onItemClick(listItem2); // Pass the clicked ListItem_2 object
                }
            }
        });
        holder.packed.setClickable(true); // Ensure it's clickable
        holder.packed.setFocusable(true); // Ensure it's focusable (good for accessibility)
    }

    @Override
    public int getItemCount() {
        return listItems2.size();
    }

    public static class ViewHolder2 extends RecyclerView.ViewHolder {
        public TextView textViewHead2;
        public ImageView imageView2;
        public LinearLayout packed; // The clickable area

        public ViewHolder2(@NonNull View itemView) {
            super(itemView);
            textViewHead2 = itemView.findViewById(R.id.textViewCommonName); // Ensure this ID is correct in inout_list.xml
            imageView2 = itemView.findViewById(R.id.imageViewListItem); // Ensure this ID is correct in inout_list.xml
            packed = itemView.findViewById(R.id.packed); // Ensure this ID is correct in inout_list.xml (the root LinearLayout probably)
        }
    }
}