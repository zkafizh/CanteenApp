package com.example.canteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends BaseActivity {

    private RecyclerView listCart;
    private CartAdapter adapter;
    private TextView tvTotal, tvCartSummary;
    private Button btnCheckout;
    private View emptyCart, bottomBar;
    private DatabaseHelper db;
    private String userEmail;
    private int userId;
    private final List<CartItem> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.cart_title);
        }

        db = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        userId = TextUtils.isEmpty(userEmail) ? -1 : db.getUserId(userEmail);

        if (userId == -1) {
            goToLogin();
            return;
        }

        listCart = findViewById(R.id.listCart);
        tvTotal = findViewById(R.id.tvTotal);
        tvCartSummary = findViewById(R.id.tvCartSummary);
        btnCheckout = findViewById(R.id.btnCheckout);
        emptyCart = findViewById(R.id.emptyCart);
        bottomBar = findViewById(R.id.bottomBar);

        listCart.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter();
        listCart.setAdapter(adapter);

        btnCheckout.setOnClickListener(v -> showCheckoutDialog());
        Button btnBrowseMenu = findViewById(R.id.btnBrowseMenu);
        btnBrowseMenu.setOnClickListener(v -> goToMenu());

        loadCart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) loadCart();
    }

    private void loadCart() {
        items.clear();
        items.addAll(db.getCartItems(userId));
        adapter.notifyDataSetChanged();
        updateUi();
    }

    private int itemCount() {
        int count = 0;
        for (CartItem item : items) count += item.getQuantity();
        return count;
    }

    private double total() {
        double total = 0;
        for (CartItem item : items) total += item.getSubtotal();
        return total;
    }

    private void updateUi() {
        boolean empty = items.isEmpty();
        int count = itemCount();

        if (count == 0) {
            tvCartSummary.setVisibility(View.GONE);
        } else {
            tvCartSummary.setVisibility(View.VISIBLE);
            tvCartSummary.setText(getResources().getQuantityString(
                    R.plurals.cart_summary, count, count));
        }

        tvTotal.setText(Money.rupiah(total()));
        listCart.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyCart.setVisibility(empty ? View.VISIBLE : View.GONE);
        bottomBar.setVisibility(empty ? View.GONE : View.VISIBLE);
        btnCheckout.setEnabled(!empty);
        btnCheckout.setAlpha(empty ? 0.5f : 1f);
    }

    private void showCheckoutDialog() {
        if (items.isEmpty()) return;

        double total = total();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.checkout_confirm_title)
                .setMessage(getString(R.string.checkout_confirm_message, Money.rupiah(total)))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.btn_place_order, (dialog, which) -> placeOrder())
                .show();
    }

    private void placeOrder() {
        if (items.isEmpty() || userId == -1) return;

        double total = total();
        String spiceNote = getString(R.string.order_spice_note, db.getSpiceLevel(userEmail));
        long orderId = db.placeOrderFromCart(userId, DatabaseHelper.STATUS_PENDING,
                DatabaseHelper.currentDateTime(), spiceNote);

        if (orderId == -1) {
            Toast.makeText(this, R.string.msg_order_failed, Toast.LENGTH_SHORT).show();
            loadCart();
            return;
        }

        loadCart();
        Toast.makeText(this, getString(R.string.msg_order_success, Money.rupiah(total)),
                Toast.LENGTH_LONG).show();

        Intent intent = new Intent(CartActivity.this, OrderHistoryActivity.class);
        intent.putExtra("USER_EMAIL", userEmail);
        startActivity(intent);
        finish();
    }

    private void goToMenu() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("USER_EMAIL", userEmail);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

        @NonNull
        @Override
        public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(CartActivity.this)
                    .inflate(R.layout.item_cart, parent, false);
            return new CartViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
            CartItem item = items.get(position);

            holder.tvName.setText(item.getName());
            holder.tvUnitPrice.setText(getString(R.string.each_price,
                    Money.rupiah(item.getPrice())));
            holder.tvSubtotal.setText(Money.rupiah(item.getSubtotal()));
            holder.tvQty.setText(String.valueOf(item.getQuantity()));
            holder.btnMinus.setEnabled(item.getQuantity() > 1);
            holder.btnMinus.setAlpha(item.getQuantity() > 1 ? 1f : 0.4f);
            holder.btnPlus.setEnabled(item.getQuantity() < CartItem.MAX_QUANTITY);
            holder.btnPlus.setAlpha(item.getQuantity() < CartItem.MAX_QUANTITY ? 1f : 0.4f);
            holder.btnMinus.setOnClickListener(v -> changeQuantity(item, -1));
            holder.btnPlus.setOnClickListener(v -> changeQuantity(item, 1));
            holder.btnRemove.setContentDescription(
                    getString(R.string.remove_from_cart, item.getName()));
            holder.btnRemove.setOnClickListener(v -> {
                db.removeCartItem(userId, item.getFoodId());
                loadCart();
            });
        }

        private void changeQuantity(CartItem item, int delta) {
            db.updateCartQuantity(userId, item.getFoodId(),
                    item.getQuantity() + delta);
            loadCart();
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class CartViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvUnitPrice, tvSubtotal, tvQty, btnRemove;
            Button btnMinus, btnPlus;

            CartViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvCartName);
                tvUnitPrice = itemView.findViewById(R.id.tvCartUnitPrice);
                tvSubtotal = itemView.findViewById(R.id.tvCartSubtotal);
                tvQty = itemView.findViewById(R.id.tvCartQty);
                btnMinus = itemView.findViewById(R.id.btnCartMinus);
                btnPlus = itemView.findViewById(R.id.btnCartPlus);
                btnRemove = itemView.findViewById(R.id.btnCartRemove);
            }
        }
    }
}
