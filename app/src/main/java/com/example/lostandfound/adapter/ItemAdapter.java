package com.example.lostandfound.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lostandfound.R;
import com.example.lostandfound.model.LostItem;

import java.io.File;
import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(LostItem item);
    }

    private final Context context;
    private List<LostItem> items;
    private final OnItemClickListener listener;

    public ItemAdapter(Context context, List<LostItem> items, OnItemClickListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    public void updateList(List<LostItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_lost_found, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        LostItem item = items.get(position);

        h.tvName.setText(item.getName());
        h.tvDescription.setText(item.getDescription());
        h.tvLocation.setText(item.getLocation());
        h.tvDateTime.setText(item.getDateTime());
        h.tvCategory.setText(item.getCategory());
        h.tvPostType.setText(item.getPostType());

        boolean isLost = "Lost".equals(item.getPostType());
        h.tvPostType.setBackgroundResource(isLost ? R.drawable.badge_lost : R.drawable.badge_found);

        if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            File f = new File(item.getImagePath());
            if (f.exists()) {
                Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
                h.ivImage.setImageBitmap(bmp);
            } else {
                h.ivImage.setImageResource(R.drawable.ic_image_placeholder);
            }
        } else {
            h.ivImage.setImageResource(R.drawable.ic_image_placeholder);
        }

        h.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDescription, tvLocation, tvDateTime, tvCategory, tvPostType;
        ImageView ivImage;

        ViewHolder(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvDescription = v.findViewById(R.id.tvDescription);
            tvLocation = v.findViewById(R.id.tvLocation);
            tvDateTime = v.findViewById(R.id.tvDateTime);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvPostType = v.findViewById(R.id.tvPostType);
            ivImage = v.findViewById(R.id.ivImage);
        }
    }
}
