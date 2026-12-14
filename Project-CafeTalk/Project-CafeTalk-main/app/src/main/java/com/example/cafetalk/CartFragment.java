package com.example.cafetalk;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class CartFragment extends Fragment implements CartManager.CartUpdateListener {

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private TextView totalItems, totalAmount;
    private MaterialButton btnCheckout;
    private View emptyCartLayout;
    private CartManager cartManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        // Initialize views
        recyclerView = view.findViewById(R.id.recyclerView_cart);
        totalItems = view.findViewById(R.id.text_total_items);
        totalAmount = view.findViewById(R.id.text_total_amount);
        btnCheckout = view.findViewById(R.id.btn_checkout);
        emptyCartLayout = view.findViewById(R.id.layout_empty_cart);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize cart manager
        cartManager = CartManager.getInstance();
        cartManager.setCartUpdateListener(this);

        // Setup adapter
        adapter = new CartAdapter(cartManager.getCartItems());
        recyclerView.setAdapter(adapter);

        // Setup checkout button
        btnCheckout.setOnClickListener(v -> proceedToCheckout());

        // Initial update
        onCartUpdated(cartManager.getCartItems(), cartManager.getTotalAmount(), cartManager.getTotalItems());

        return view;
    }

    @Override
    public void onCartUpdated(List<FoodItem> cartItems, double totalAmount, int totalItems) {
        // Update adapter
        adapter.updateData(cartItems);

        // Update summary
        this.totalItems.setText(String.valueOf(totalItems));
        this.totalAmount.setText(String.valueOf((int)totalAmount) + " TK");

        // Show/hide empty cart state
        if (cartItems.isEmpty()) {
            emptyCartLayout.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            btnCheckout.setEnabled(false);
            btnCheckout.setAlpha(0.5f);
        } else {
            emptyCartLayout.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            btnCheckout.setEnabled(true);
            btnCheckout.setAlpha(1f);
        }
    }

    private void proceedToCheckout() {
        if (cartManager.getTotalItems() > 0) {
            // Save current cart items to history BEFORE clearing
            List<FoodItem> currentCartItems = cartManager.getCartItems();
            double currentTotalAmount = cartManager.getTotalAmount();

            // Add to order history
            cartManager.addOrderToHistory(currentCartItems, currentTotalAmount);

            // Get the latest order for confirmation message
            List<OrderHistory> orderHistory = cartManager.getOrderHistory();
            String orderId = "Unknown";
            int orderNumber = 0;
            if (!orderHistory.isEmpty()) {
                OrderHistory latestOrder = orderHistory.get(0);
                orderId = latestOrder.getOrderId();
                orderNumber = latestOrder.getOrderNumber();
            }

            // Show order confirmation with order number and token
            Toast.makeText(getContext(),
                    "✅ Order placed successfully!\n" +
                            "Order #" + orderNumber + "\n" +
                            "Token: #" + orderId + "\n" +
                            "Total: " + (int)currentTotalAmount + " TK\n" +
                            "Status: Pending",
                    Toast.LENGTH_LONG).show();

            // Clear cart after successful order
            cartManager.clearCart();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh cart data when fragment becomes visible
        onCartUpdated(cartManager.getCartItems(), cartManager.getTotalAmount(), cartManager.getTotalItems());
    }
}