package com.example.canteenapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.FoodViewHolder> {

    private final Context context;
    private final List<Food> foodList;
    private final OnFoodClickListener listener;

    public interface OnFoodClickListener {
        void onFoodClick(int foodId);
    }

    public FoodAdapter(Context context, List<Food> foodList, OnFoodClickListener listener) {
        this.context = context;
        this.foodList = foodList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_food, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        Food food = foodList.get(position);
        holder.tvName.setText(food.getName());
        holder.tvPrice.setText(Money.rupiah(food.getPrice()));
        holder.tvCategory.setText(food.getCategory());
        holder.tvEmoji.setText(FoodVisuals.emoji(food.getCategory()));
        holder.foodVisual.setBackgroundColor(FoodVisuals.color(context, food.getCategory()));
        holder.itemView.setContentDescription(food.getName() + ", "
                + Money.rupiah(food.getPrice()) + ", " + food.getCategory());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onFoodClick(food.getId());
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public static class FoodViewHolder extends RecyclerView.ViewHolder {
        View foodVisual;
        TextView tvEmoji, tvName, tvPrice, tvCategory;

        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            foodVisual = itemView.findViewById(R.id.foodVisual);
            tvEmoji = itemView.findViewById(R.id.tvFoodEmoji);
            tvName = itemView.findViewById(R.id.tvFoodName);
            tvPrice = itemView.findViewById(R.id.tvFoodPrice);
            tvCategory = itemView.findViewById(R.id.tvFoodCategory);
        }
    }
}
