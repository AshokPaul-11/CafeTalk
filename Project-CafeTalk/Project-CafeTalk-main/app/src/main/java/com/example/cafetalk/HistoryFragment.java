package com.example.cafetalk;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private HistoryAdapter adapter;
    private TextView totalCostText;
    private List<WeeklyHistory> weeklyHistoryList;
    private CartManager cartManager;

    public HistoryFragment() {
        // Required empty public constructor
    }

    public static HistoryFragment newInstance() {
        return new HistoryFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        // Initialize views
        recyclerView = view.findViewById(R.id.recyclerView_history);
        totalCostText = view.findViewById(R.id.text_total_cost);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize cart manager
        cartManager = CartManager.getInstance();

        // Initialize and set adapter with REAL data
        initializeRealData();
        adapter = new HistoryAdapter(weeklyHistoryList);
        recyclerView.setAdapter(adapter);

        // Calculate and display total cost
        updateTotalCost();

        return view;
    }

    private void initializeRealData() {
        weeklyHistoryList = new ArrayList<>();

        List<OrderHistory> orders = cartManager.getOrderHistory();

        if (orders.isEmpty()) {
            // Show empty state
            weeklyHistoryList.add(new WeeklyHistory(
                    "No Orders Yet",
                    "Start ordering from the menu",
                    "Your order history will appear here after you place orders",
                    0,
                    0.00,
                    "none"
            ));
        } else {
            // Convert real orders to weekly history format
            for (int i = 0; i < orders.size(); i++) {
                OrderHistory order = orders.get(i);
                weeklyHistoryList.add(new WeeklyHistory(
                        "Order #" + order.getOrderNumber() + " | Token: #" + order.getOrderId(), // Show both order number and token
                        order.getDate(),
                        getOrderSummary(order) + " | Status: " + getStatusText(order.getStatus()),
                        order.getTotalItems(),
                        order.getTotalAmount(),
                        order.getStatus()
                ));
            }
        }
    }

    private String getOrderSummary(OrderHistory order) {
        StringBuilder summary = new StringBuilder();
        List<FoodItem> items = order.getItems();

        if (items.isEmpty()) {
            return "No items";
        }

        for (int i = 0; i < Math.min(items.size(), 3); i++) { // Show max 3 items
            FoodItem item = items.get(i);
            if (i > 0) summary.append(", ");
            summary.append(item.getName()).append("(x").append(item.getQuantity()).append(")");
        }

        if (items.size() > 3) {
            summary.append(" and ").append(items.size() - 3).append(" more...");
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

    private void updateTotalCost() {
        double totalCost = cartManager.getTotalSpent();
        int totalOrders = cartManager.getTotalOrders();

        if (totalOrders > 0) {
            totalCostText.setText(String.format(Locale.getDefault(),
                    "Total Orders: %d | Total Spent: %.2f TK", totalOrders, totalCost));
        } else {
            totalCostText.setText("No orders yet - Start shopping from the Menu!");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when fragment becomes visible
        if (adapter != null) {
            initializeRealData();
            adapter.updateData(weeklyHistoryList);
            updateTotalCost();
        }
    }
}