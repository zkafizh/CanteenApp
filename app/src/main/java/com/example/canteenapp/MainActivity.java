package com.example.canteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends BaseActivity {

    public static final String EXTRA_FOOD_ID = "EXTRA_FOOD_ID";

    private RecyclerView recyclerView;
    private FoodAdapter adapter;
    private final List<Food> allFoods = new ArrayList<>();
    private final List<Food> foodList = new ArrayList<>();
    private DatabaseHelper db;
    private String userEmail, userName, userRole;
    private ChipGroup chipGroup;
    private TextView tvCartBadge;
    private String activeCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        readUserFromIntent();

        if (TextUtils.isEmpty(userEmail) || db.getUserId(userEmail) == -1) {
            goToLogin();
            return;
        }

        CartSession.setOwner(userEmail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.menu_title);
        }

        recyclerView = findViewById(R.id.recyclerFoods);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new FoodAdapter(this, foodList, foodId -> {
            Intent intent = new Intent(MainActivity.this, FoodDetailActivity.class);
            intent.putExtra(EXTRA_FOOD_ID, foodId);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        chipGroup = findViewById(R.id.chipGroup);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            activeCategory = categoryForChip(checkedIds.get(0));
            applyFilter();
        });

        FloatingActionButton fab = findViewById(R.id.fabCart);
        tvCartBadge = findViewById(R.id.tvCartBadge);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CartActivity.class);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
        });

        updateWelcome();
    }

    private void readUserFromIntent() {
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        userName = getIntent().getStringExtra("USER_NAME");
        userRole = getIntent().getStringExtra("USER_ROLE");

        if (!TextUtils.isEmpty(userEmail)) {
            if (TextUtils.isEmpty(userName)) userName = db.getUsername(userEmail);
            if (TextUtils.isEmpty(userRole)) userRole = db.getUserRole(userEmail);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        readUserFromIntent();
        if (TextUtils.isEmpty(userEmail) || db.getUserId(userEmail) == -1) {
            goToLogin();
            return;
        }
        CartSession.setOwner(userEmail);
        updateWelcome();
        refreshFoods();
    }

    private void updateWelcome() {
        TextView txtWelcome = findViewById(R.id.txtWelcome);
        String name = TextUtils.isEmpty(userName) ? userEmail : userName;
        String role = TextUtils.isEmpty(userRole) ? getString(R.string.role_student) : userRole;
        txtWelcome.setText(getString(R.string.welcome, name, role));
    }

    private void refreshFoods() {
        allFoods.clear();
        allFoods.addAll(db.getAllFoods());
        applyFilter();
    }

    private void applyFilter() {
        foodList.clear();
        for (Food food : allFoods) {
            if (activeCategory == null || activeCategory.equals(food.getCategory())) {
                foodList.add(food);
            }
        }
        adapter.notifyDataSetChanged();
        findViewById(R.id.tvEmptyMenu).setVisibility(
                foodList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private String categoryForChip(int chipId) {
        if (chipId == R.id.chipRice) return "Rice";
        if (chipId == R.id.chipNoodle) return "Noodle";
        if (chipId == R.id.chipSnack) return "Snack";
        if (chipId == R.id.chipDrink) return "Drink";
        return null;
    }

    private void updateCartBadge() {
        int count = CartSession.getItemCount();
        if (count == 0) {
            tvCartBadge.setVisibility(View.GONE);
        } else {
            tvCartBadge.setText(count > 99 ? getString(R.string.cart_badge_overflow)
                    : String.valueOf(count));
            tvCartBadge.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter == null) return;
        refreshFoods();
        updateCartBadge();
        if (!TextUtils.isEmpty(userEmail)) CartSession.setOwner(userEmail);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_orders) {
            Intent intent = new Intent(MainActivity.this, OrderHistoryActivity.class);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
            return true;
        }
        if (id == R.id.action_profile) {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
            return true;
        }
        if (id == R.id.action_logout) {
            confirmLogout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.btn_logout_confirm, (dialog, which) -> logout())
                .show();
    }

    private void logout() {
        new SessionManager(this).logout();
        CartSession.clear();
        CartSession.setOwner(null);
        goToLogin();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
