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

public class AdminMenuAdapter extends RecyclerView.Adapter<AdminMenuAdapter.MenuItemViewHolder> {

    private List<FoodItem> menuItems;
    private AdminActivity adminActivity;

    public AdminMenuAdapter(List<FoodItem> menuItems, AdminActivity adminActivity) {
        this.menuItems = menuItems;
        this.adminActivity = adminActivity;
    }

    @NonNull
    @Override
    public MenuItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_menu, parent, false);
        return new MenuItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuItemViewHolder holder, int position) {
        FoodItem item = menuItems.get(position);
        holder.bind(item, position);
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    public void updateData(List<FoodItem> newMenuItems) {
        this.menuItems = newMenuItems;
        notifyDataSetChanged();
    }

    class MenuItemViewHolder extends RecyclerView.ViewHolder {
        private TextView itemName, itemDescription, itemPrice, itemCategory, itemStatus;
        private MaterialButton btnDelete, btnToggleAvailability;

        public MenuItemViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.text_menu_item_name);
            itemDescription = itemView.findViewById(R.id.text_menu_item_description);
            itemPrice = itemView.findViewById(R.id.text_menu_item_price);
            itemCategory = itemView.findViewById(R.id.text_menu_item_category);
            itemStatus = itemView.findViewById(R.id.text_menu_item_status);
            btnDelete = itemView.findViewById(R.id.btn_delete_item);
            btnToggleAvailability = itemView.findViewById(R.id.btn_toggle_availability);
        }

        public void bind(FoodItem item, int position) {
            itemName.setText(item.getName());
            itemDescription.setText(item.getDescription());
            itemPrice.setText(String.format(Locale.getDefault(), "%.2f TK", item.getPrice()));
            itemCategory.setText("Category: " + item.getCategory());

            // Set status and color
            if (item.isAvailable()) {
                itemStatus.setText("✅ Available");
                itemStatus.setTextColor(itemView.getResources().getColor(android.R.color.holo_green_dark));
            } else {
                itemStatus.setText("❌ Unavailable");
                itemStatus.setTextColor(itemView.getResources().getColor(android.R.color.holo_red_dark));
            }

            // Set button text based on availability
            if (item.isAvailable()) {
                btnToggleAvailability.setText("Mark Unavailable");
                btnToggleAvailability.setBackgroundColor(itemView.getResources().getColor(android.R.color.holo_orange_dark));
            } else {
                btnToggleAvailability.setText("Mark Available");
                btnToggleAvailability.setBackgroundColor(itemView.getResources().getColor(android.R.color.holo_green_dark));
            }

            // Delete button click
            btnDelete.setOnClickListener(v -> {
                adminActivity.deleteMenuItem(position);
            });

            // Toggle availability button click
            btnToggleAvailability.setOnClickListener(v -> {
                adminActivity.toggleItemAvailability(position);
            });
        }
    }
}