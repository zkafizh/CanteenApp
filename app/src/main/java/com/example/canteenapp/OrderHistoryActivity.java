package com.example.canteenapp;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends BaseActivity {

    private RecyclerView listOrders;
    private View emptyOrders;
    private OrderAdapter adapter;
    private final List<OrderRow> rows = new ArrayList<>();
    private DatabaseHelper db;
    private String userEmail;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.order_history_title);
        }

        db = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        userId = TextUtils.isEmpty(userEmail) ? -1 : db.getUserId(userEmail);

        if (userId == -1) {
            goToLogin();
            return;
        }

        listOrders = findViewById(R.id.listOrders);
        emptyOrders = findViewById(R.id.emptyOrders);
        listOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter();
        listOrders.setAdapter(adapter);

        Button btnBrowseOrders = findViewById(R.id.btnBrowseOrders);
        btnBrowseOrders.setOnClickListener(v -> goToMenu());

        loadOrders();
    }

    private void loadOrders() {
        rows.clear();
        for (Order order : db.getOrdersByUser(userId)) {
            rows.add(new OrderRow(order, db.getOrderItems(order.getId())));
        }
        boolean empty = rows.isEmpty();
        emptyOrders.setVisibility(empty ? View.VISIBLE : View.GONE);
        listOrders.setVisibility(empty ? View.GONE : View.VISIBLE);
        adapter.notifyDataSetChanged();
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
        goToMenu();
        return true;
    }

    private static class OrderRow {
        final Order order;
        final List<OrderItem> items;

        OrderRow(Order order, List<OrderItem> items) {
            this.order = order;
            this.items = items;
        }
    }

    private class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

        @NonNull
        @Override
        public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(OrderHistoryActivity.this)
                    .inflate(R.layout.item_order, parent, false);
            return new OrderViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
            OrderRow row = rows.get(position);
            Order order = row.order;

            holder.tvTitle.setText(getString(R.string.order_number, order.getId()));
            holder.tvDate.setText(order.getDate());
            holder.tvTotal.setText(Money.rupiah(order.getTotal()));

            if (TextUtils.isEmpty(order.getNotes())) {
                holder.tvNote.setVisibility(View.GONE);
            } else {
                holder.tvNote.setVisibility(View.VISIBLE);
                holder.tvNote.setText(order.getNotes());
            }

            boolean pending = DatabaseHelper.STATUS_PENDING.equalsIgnoreCase(order.getStatus());
            if (pending) {
                holder.tvStatus.setText(R.string.order_status_pending);
                stylePill(holder.tvStatus, 0xFFFFE0B2, 0xFFB45F06);
            } else {
                holder.tvStatus.setText(DatabaseHelper.STATUS_COMPLETED.equalsIgnoreCase(order.getStatus())
                        ? getString(R.string.order_status_completed)
                        : (order.getStatus() != null ? order.getStatus() : getString(R.string.not_available)));
                stylePill(holder.tvStatus, 0xFFC8E6C9, 0xFF1B5E20);
            }

            holder.btnMarkReceived.setVisibility(pending ? View.VISIBLE : View.GONE);
            holder.btnMarkReceived.setOnClickListener(v -> {
                if (db.updateOrderStatus(order.getId(), userId,
                        DatabaseHelper.STATUS_COMPLETED)) {
                    loadOrders();
                }
            });

            if (row.items.isEmpty()) {
                holder.tvItems.setText(R.string.order_items_empty);
            } else {
                StringBuilder sb = new StringBuilder();
                for (OrderItem item : row.items) {
                    if (sb.length() > 0) sb.append('\n');
                    String itemName = TextUtils.isEmpty(item.getName())
                            ? getString(R.string.order_item_unknown) : item.getName();
                    sb.append(item.getQuantity()).append("× ").append(itemName)
                            .append("  ·  ").append(Money.rupiah(item.getSubtotal()));
                }
                holder.tvItems.setText(sb.toString());
            }
        }

        private void stylePill(TextView view, int backgroundColor, int textColor) {
            GradientDrawable background = new GradientDrawable();
            background.setColor(backgroundColor);
            background.setCornerRadius(20 * getResources().getDisplayMetrics().density);
            view.setBackground(background);
            view.setTextColor(textColor);
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        class OrderViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvStatus, tvDate, tvItems, tvNote, tvTotal;
            MaterialButton btnMarkReceived;

            OrderViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvOrderTitle);
                tvStatus = itemView.findViewById(R.id.tvOrderStatus);
                tvDate = itemView.findViewById(R.id.tvOrderDate);
                tvItems = itemView.findViewById(R.id.tvOrderItems);
                tvNote = itemView.findViewById(R.id.tvOrderNote);
                tvTotal = itemView.findViewById(R.id.tvOrderTotal);
                btnMarkReceived = itemView.findViewById(R.id.btnMarkReceived);
            }
        }
    }
}
