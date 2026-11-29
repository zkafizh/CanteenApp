package com.example.canteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

public class FoodDetailActivity extends BaseActivity {

    private TextView tvName, tvDesc, tvPrice, tvCategory, tvQty, tvSubtotal;
    private TextView tvFoodEmoji;
    private Button btnMinus, btnPlus, btnAddToCart;
    private FrameLayout foodVisual;
    private DatabaseHelper db;
    private Food food;
    private String userEmail;
    private int quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.food_detail_title);
        }

        db = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        if (TextUtils.isEmpty(userEmail)) userEmail = CartSession.getOwner();
        if (!TextUtils.isEmpty(userEmail)) CartSession.setOwner(userEmail);

        tvName = findViewById(R.id.tvName);
        tvDesc = findViewById(R.id.tvDesc);
        tvPrice = findViewById(R.id.tvPrice);
        tvCategory = findViewById(R.id.tvCategory);
        tvQty = findViewById(R.id.tvQty);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvFoodEmoji = findViewById(R.id.tvFoodEmoji);
        foodVisual = findViewById(R.id.foodVisual);
        btnMinus = findViewById(R.id.btnMinus);
        btnPlus = findViewById(R.id.btnPlus);
        btnAddToCart = findViewById(R.id.btnAddToCart);

        int foodId = getIntent().getIntExtra(MainActivity.EXTRA_FOOD_ID, -1);
        if (foodId != -1) {
            food = db.getFoodById(foodId);
        }

        if (food == null) {
            Toast.makeText(this, R.string.food_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvName.setText(food.getName());
        tvDesc.setText(food.getDescription());
        tvPrice.setText(Money.rupiah(food.getPrice()));
        tvCategory.setText(food.getCategory());
        tvFoodEmoji.setText(FoodVisuals.emoji(food.getCategory()));
        foodVisual.setBackgroundColor(FoodVisuals.color(this, food.getCategory()));

        updateQuantityUi();

        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                updateQuantityUi();
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (quantity < CartSession.MAX_QUANTITY) {
                quantity++;
                updateQuantityUi();
            }
        });

        btnAddToCart.setOnClickListener(v -> {
            CartSession.addItem(food.getId(), food.getName(), food.getPrice(), quantity);
            Toast.makeText(this,
                    getString(R.string.added_to_cart, quantity, food.getName()),
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(FoodDetailActivity.this, CartActivity.class);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });
    }

    private void updateQuantityUi() {
        tvQty.setText(String.valueOf(quantity));
        btnMinus.setEnabled(quantity > 1);
        btnMinus.setAlpha(quantity > 1 ? 1f : 0.4f);
        btnPlus.setEnabled(quantity < CartSession.MAX_QUANTITY);
        btnPlus.setAlpha(quantity < CartSession.MAX_QUANTITY ? 1f : 0.4f);
        tvSubtotal.setText(getString(R.string.subtotal_value,
                Money.rupiah(food.getPrice() * quantity)));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
