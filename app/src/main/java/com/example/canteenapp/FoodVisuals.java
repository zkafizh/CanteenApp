package com.example.canteenapp;

import android.content.Context;

import androidx.core.content.ContextCompat;

public final class FoodVisuals {

    private FoodVisuals() {
    }

    public static int colorRes(String category) {
        if (category == null) return R.color.food_default;
        switch (category) {
            case "Rice": return R.color.food_rice;
            case "Noodle": return R.color.food_noodle;
            case "Drink": return R.color.food_drink;
            case "Snack": return R.color.food_snack;
            default: return R.color.food_default;
        }
    }

    public static int color(Context context, String category) {
        return ContextCompat.getColor(context, colorRes(category));
    }

    public static String emoji(String category) {
        if (category == null) return "\uD83C\uDF7D";
        switch (category) {
            case "Rice": return "\uD83C\uDF5B";
            case "Noodle": return "\uD83C\uDF5C";
            case "Drink": return "\uD83E\uDD64";
            case "Snack": return "\uD83E\uDD5F";
            default: return "\uD83C\uDF7D";
        }
    }
}
