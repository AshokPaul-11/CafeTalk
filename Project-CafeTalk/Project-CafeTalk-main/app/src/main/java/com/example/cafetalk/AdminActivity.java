package com.example.cafetalk;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private RecyclerView ordersRecyclerView, menuRecyclerView;
    private AdminOrdersAdapter ordersAdapter;
    private AdminMenuAdapter menuAdapter;
    private CartManager cartManager;
    private LinearLayout addItemLayout, manageMenuLayout;
    private EditText itemName, itemDescription, itemPrice;
    private RadioGroup categoryGroup;
    private MaterialButton btnAddItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        initializeViews();
        setupRecyclerViews();
        setupButtonListeners();

        // Start with orders view
        switchToOrdersView();
    }

    private void initializeViews() {
        ordersRecyclerView = findViewById(R.id.recyclerView_admin_orders);
        menuRecyclerView = findViewById(R.id.recyclerView_admin_menu);
        addItemLayout = findViewById(R.id.layout_add_item);
        manageMenuLayout = findViewById(R.id.layout_manage_menu);
        itemName = findViewById(R.id.edit_item_name);
        itemDescription = findViewById(R.id.edit_item_description);
        itemPrice = findViewById(R.id.edit_item_price);
        categoryGroup = findViewById(R.id.radio_category);
        btnAddItem = findViewById(R.id.btn_add_item);

        cartManager = CartManager.getInstance();
    }

    private void setupRecyclerViews() {
        // Orders RecyclerView
        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        ordersAdapter = new AdminOrdersAdapter(cartManager.getOrderHistory(), this);
        ordersRecyclerView.setAdapter(ordersAdapter);

        // Menu RecyclerView
        menuRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        menuAdapter = new AdminMenuAdapter(cartManager.getMenuItems(), this);
        menuRecyclerView.setAdapter(menuAdapter);
    }

    private void setupButtonListeners() {
        btnAddItem.setOnClickListener(v -> addNewFoodItem());

        MaterialButton btnViewOrders = findViewById(R.id.btn_view_orders);
        MaterialButton btnAddItems = findViewById(R.id.btn_add_items);
        MaterialButton btnManageMenu = findViewById(R.id.btn_manage_menu);

        btnViewOrders.setOnClickListener(v -> switchToOrdersView());
        btnAddItems.setOnClickListener(v -> switchToAddItemsView());
        btnManageMenu.setOnClickListener(v -> switchToManageMenuView());
    }

    private void switchToOrdersView() {
        ordersRecyclerView.setVisibility(View.VISIBLE);
        addItemLayout.setVisibility(View.GONE);
        manageMenuLayout.setVisibility(View.GONE);
        ordersAdapter.updateData(cartManager.getOrderHistory());

        // Update button appearances
        updateButtonAppearance(R.id.btn_view_orders);
    }

    private void switchToAddItemsView() {
        ordersRecyclerView.setVisibility(View.GONE);
        addItemLayout.setVisibility(View.VISIBLE);
        manageMenuLayout.setVisibility(View.GONE);

        // Update button appearances
        updateButtonAppearance(R.id.btn_add_items);
    }

    private void switchToManageMenuView() {
        ordersRecyclerView.setVisibility(View.GONE);
        addItemLayout.setVisibility(View.GONE);
        manageMenuLayout.setVisibility(View.VISIBLE);
        menuAdapter.updateData(cartManager.getMenuItems());

        // Update button appearances
        updateButtonAppearance(R.id.btn_manage_menu);
    }

    private void updateButtonAppearance(int selectedButtonId) {
        MaterialButton btnViewOrders = findViewById(R.id.btn_view_orders);
        MaterialButton btnAddItems = findViewById(R.id.btn_add_items);
        MaterialButton btnManageMenu = findViewById(R.id.btn_manage_menu);

        // Reset all buttons to default colors (gray)
        btnViewOrders.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.darker_gray)));
        btnAddItems.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.darker_gray)));
        btnManageMenu.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.darker_gray)));

        // Set selected button with vibrant color
        if (selectedButtonId == R.id.btn_view_orders) {
            btnViewOrders.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.holo_blue_dark)));
        } else if (selectedButtonId == R.id.btn_add_items) {
            btnAddItems.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.holo_green_dark)));
        } else if (selectedButtonId == R.id.btn_manage_menu) {
            btnManageMenu.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(android.R.color.holo_orange_dark)));
        }
    }

    private void addNewFoodItem() {
        String name = itemName.getText().toString().trim();
        String description = itemDescription.getText().toString().trim();
        String priceStr = itemPrice.getText().toString().trim();
        String category = getSelectedCategory();

        if (name.isEmpty() || description.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            FoodItem newItem = new FoodItem(name, description, category, price);
            cartManager.addMenuItem(newItem);

            // Clear form
            itemName.setText("");
            itemDescription.setText("");
            itemPrice.setText("");

            Toast.makeText(this, "Item added: " + name, Toast.LENGTH_SHORT).show();

            // Refresh menu list
            menuAdapter.updateData(cartManager.getMenuItems());

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid price", Toast.LENGTH_SHORT).show();
        }
    }

    private String getSelectedCategory() {
        int selectedId = categoryGroup.getCheckedRadioButtonId();
        if (selectedId == R.id.radio_breakfast) {
            return "Breakfast";
        } else if (selectedId == R.id.radio_lunch) {
            return "Lunch";
        }
        return "Breakfast";
    }

    // Method to update order status (called from adapter)
    public void updateOrderStatus(int orderNumber, String status) {
        cartManager.updateOrderStatus(orderNumber, status);
        ordersAdapter.updateData(cartManager.getOrderHistory());
        Toast.makeText(this, "Order #" + orderNumber + " status updated to " + status, Toast.LENGTH_SHORT).show();
    }

    // Method to delete menu item (called from adapter)
    public void deleteMenuItem(int position) {
        cartManager.deleteMenuItem(position);
        menuAdapter.updateData(cartManager.getMenuItems());
        Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
    }

    // Method to toggle item availability (called from adapter)
    public void toggleItemAvailability(int position) {
        cartManager.toggleItemAvailability(position);
        menuAdapter.updateData(cartManager.getMenuItems());

        List<FoodItem> items = cartManager.getMenuItems();
        if (position >= 0 && position < items.size()) {
            FoodItem item = items.get(position);
            String status = item.isAvailable() ? "available" : "unavailable";
            Toast.makeText(this, item.getName() + " is now " + status, Toast.LENGTH_SHORT).show();
        }
    }

    // Method for back button click
    public void onBackPressed(View view) {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    @Override
    public void onBackPressed() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}