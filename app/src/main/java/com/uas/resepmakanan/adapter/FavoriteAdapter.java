package com.uas.resepmakanan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.uas.resepmakanan.R;
import com.uas.resepmakanan.model.Meal;

import java.util.ArrayList;
import java.util.List;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder> {

    public interface OnFavoriteActionListener {
        void onItemClick(Meal meal);
        void onDeleteClick(Meal meal);
    }

    private List<Meal> mealList = new ArrayList<>();
    private final OnFavoriteActionListener listener;

    public FavoriteAdapter(OnFavoriteActionListener listener) {
        this.listener = listener;
    }

    public void setMealList(List<Meal> meals) {
        this.mealList = meals != null ? meals : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite, parent, false);
        return new FavoriteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        Meal meal = mealList.get(position);
        holder.tvName.setText(meal.getStrMeal());
        holder.tvCategory.setText(meal.getStrCategory() != null ? meal.getStrCategory() : "");

        Glide.with(holder.itemView.getContext())
                .load(meal.getStrMealThumb())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.ivThumb);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(meal);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(meal);
        });
    }

    @Override
    public int getItemCount() {
        return mealList.size();
    }

    static class FavoriteViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvName, tvCategory, btnDelete;

        FavoriteViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            tvName = itemView.findViewById(R.id.tvName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
