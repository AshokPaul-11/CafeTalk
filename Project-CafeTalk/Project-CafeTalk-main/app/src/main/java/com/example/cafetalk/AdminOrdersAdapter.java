package com.example.cafetalk;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;
import java.util.Locale;

public class AdminOrdersAdapter extends RecyclerView.Adapter<AdminOrdersAdapter.AdminOrderViewHolder> {

    private List<OrderHistory> orderHistory;
    private AdminActivity adminActivity;

    public AdminOrdersAdapter(List<OrderHistory> orderHistory, AdminActivity adminActivity) {
        this.orderHistory = orderHistory;
        this.adminActivity = adminActivity;
    }

    @NonNull
    @Override
    public AdminOrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_order, parent, false);
        return new AdminOrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminOrderViewHolder holder, int position) {
        OrderHistory order = orderHistory.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orderHistory.size();
    }

    public void updateData(List<OrderHistory> newOrderHistory) {
        this.orderHistory = newOrderHistory;
        notifyDataSetChanged();
    }

    class AdminOrderViewHolder extends RecyclerView.ViewHolder {
        private TextView orderNumber, orderDate, orderItems, orderTotal, orderStatus;
        private MaterialButton btnPending, btnPreparing, btnCompleted;

        public AdminOrderViewHolder(@NonNull View itemView) {
            super(itemView);
            orderNumber = itemView.findViewById(R.id.text_admin_order_number);
            orderDate = itemView.findViewById(R.id.text_admin_order_date);
            orderItems = itemView.findViewById(R.id.text_admin_order_items);
            orderTotal = itemView.findViewById(R.id.text_admin_order_total);
            orderStatus = itemView.findViewById(R.id.text_admin_order_status);
            btnPending = itemView.findViewById(R.id.btn_status_pending);
            btnPreparing = itemView.findViewById(R.id.btn_status_preparing);
            btnCompleted = itemView.findViewById(R.id.btn_status_completed);
        }

        public void bind(OrderHistory order) {
            orderNumber.setText("Order #" + order.getOrderNumber());
            orderDate.setText(order.getDate());
            orderItems.setText(getOrderSummary(order));
            orderTotal.setText(String.format(Locale.getDefault(), "%.2f TK", order.getTotalAmount()));
            orderStatus.setText("Status: " + getStatusText(order.getStatus()));

            // Set status color
            switch (order.getStatus()) {
                case "pending":
                    orderStatus.setTextColor(itemView.getResources().getColor(android.R.color.holo_orange_dark));
                    break;
                case "preparing":
                    orderStatus.setTextColor(itemView.getResources().getColor(android.R.color.holo_blue_dark));
                    break;
                case "completed":
                    orderStatus.setTextColor(itemView.getResources().getColor(android.R.color.holo_green_dark));
                    break;
            }

            // Status button clicks
            btnPending.setOnClickListener(v -> {
                adminActivity.updateOrderStatus(order.getOrderNumber(), "pending");
            });

            btnPreparing.setOnClickListener(v -> {
                adminActivity.updateOrderStatus(order.getOrderNumber(), "preparing");
            });

            btnCompleted.setOnClickListener(v -> {
                adminActivity.updateOrderStatus(order.getOrderNumber(), "completed");
            });
        }

        private String getOrderSummary(OrderHistory order) {
            StringBuilder summary = new StringBuilder();
            List<FoodItem> items = order.getItems();

            for (int i = 0; i < Math.min(items.size(), 3); i++) {
                FoodItem item = items.get(i);
                if (i > 0) summary.append(", ");
                summary.append(item.getName()).append("(x").append(item.getQuantity()).append(")");
            }

            if (items.size() > 3) {
                summary.append(" and ").append(items.size() - 3).append(" more");
            }

            return summary.toString();
        }

        private String getStatusText(String status) {
            switch (status) {
                case "pending": return "⏳ Pending";
                case "preparing": return "👨‍🍳 Preparing";
                case "completed": return "✅ Completed";
                default: return "⏳ Pending";
            }
        }
    }
}