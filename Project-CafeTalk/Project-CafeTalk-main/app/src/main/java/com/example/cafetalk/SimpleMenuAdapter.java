package com.example.cafetalk;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class SimpleMenuAdapter extends RecyclerView.Adapter<SimpleMenuAdapter.FoodItemViewHolder> {

    private List<FoodItem> foodItems;
    private OnOrderButtonClickListener orderButtonClickListener;

    public interface OnOrderButtonClickListener {
        void onOrderButtonClick(FoodItem foodItem, int quantity);
    }

    public SimpleMenuAdapter(List<FoodItem> foodItems, OnOrderButtonClickListener listener) {
        this.foodItems = foodItems;
        this.orderButtonClickListener = listener;
    }

    @NonNull
    @Override
    public FoodItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food_card, parent, false);
        return new FoodItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodItemViewHolder holder, int position) {
        FoodItem foodItem = foodItems.get(position);
        holder.bind(foodItem);
    }

    @Override
    public int getItemCount() {
        return foodItems.size();
    }

    public void updateData(List<FoodItem> newFoodItems) {
        this.foodItems = newFoodItems;
        notifyDataSetChanged();
    }

    // Food Item ViewHolder
    public class FoodItemViewHolder extends RecyclerView.ViewHolder {
        private TextView foodName, foodPrice, foodDescription, quantityText;
        private MaterialButton btnDecrease, btnIncrease, btnOrder;
        private FoodItem currentFoodItem;

        public FoodItemViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize views
            foodName = itemView.findViewById(R.id.text_food_name);
            foodPrice = itemView.findViewById(R.id.text_food_price);
            foodDescription = itemView.findViewById(R.id.text_food_description);
            quantityText = itemView.findViewById(R.id.text_quantity);
            btnDecrease = itemView.findViewById(R.id.btn_decrease);
            btnIncrease = itemView.findViewById(R.id.btn_increase);
            btnOrder = itemView.findViewById(R.id.btn_order);

            // Setup click listeners
            setupClickListeners();
        }

        private void setupClickListeners() {
            // Increase button click listener
            btnIncrease.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (currentFoodItem != null) {
                        int newQuantity = currentFoodItem.getQuantity() + 1;
                        currentFoodItem.setQuantity(newQuantity);
                        quantityText.setText(String.valueOf(newQuantity));
                        updateButtonStates();
                        showOrderButton();
                    }
                }
            });

            // Decrease button click listener
            btnDecrease.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (currentFoodItem != null) {
                        int currentQuantity = currentFoodItem.getQuantity();
                        if (currentQuantity > 0) {
                            int newQuantity = currentQuantity - 1;
                            currentFoodItem.setQuantity(newQuantity);
                            quantityText.setText(String.valueOf(newQuantity));
                            updateButtonStates();
                            showOrderButton();
                        }
                    }
                }
            });

            // Order button click listener
            btnOrder.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (currentFoodItem != null && currentFoodItem.getQuantity() > 0) {
                        // Show confirmation
                        Toast.makeText(itemView.getContext(),
                                "Added to cart: " + currentFoodItem.getName() + " x" + currentFoodItem.getQuantity(),
                                Toast.LENGTH_SHORT).show();

                        // Notify the listener
                        if (orderButtonClickListener != null) {
                            orderButtonClickListener.onOrderButtonClick(currentFoodItem, currentFoodItem.getQuantity());
                        }

                        // Reset quantity and hide order button
                        currentFoodItem.setQuantity(0);
                        quantityText.setText("0");
                        updateButtonStates();
                        hideOrderButton();

                        // Mark as in cart
                        currentFoodItem.setInCart(true);
                    }
                }
            });
        }

        public void bind(FoodItem foodItem) {
            this.currentFoodItem = foodItem;

            // Set the data to views
            foodName.setText(foodItem.getName());
            foodPrice.setText(String.valueOf((int)foodItem.getPrice()) + " TK");
            foodDescription.setText(foodItem.getDescription());
            quantityText.setText(String.valueOf(foodItem.getQuantity()));

            // Update button states based on quantity
            updateButtonStates();

            // Show/hide order button
            if (foodItem.getQuantity() > 0) {
                showOrderButton();
            } else {
                hideOrderButton();
            }
        }

        private void updateButtonStates() {
            if (currentFoodItem != null) {
                boolean hasItems = currentFoodItem.getQuantity() > 0;

                // Enable/disable decrease button based on quantity
                btnDecrease.setEnabled(hasItems);

                // Change button appearance based on state
                if (hasItems) {
                    btnDecrease.setBackgroundColor(itemView.getResources().getColor(R.color.colorPrimary));
                    btnDecrease.setIconTintResource(android.R.color.white);
                } else {
                    btnDecrease.setBackgroundColor(itemView.getResources().getColor(R.color.colorDisabled));
                    btnDecrease.setIconTintResource(android.R.color.darker_gray);
                }

                // Always enable increase button
                btnIncrease.setBackgroundColor(itemView.getResources().getColor(R.color.colorPrimary));
                btnIncrease.setIconTintResource(android.R.color.white);
            }
        }

        private void showOrderButton() {
            if (currentFoodItem != null && currentFoodItem.getQuantity() > 0) {
                btnOrder.setVisibility(View.VISIBLE);
                btnOrder.setText("Add " + currentFoodItem.getQuantity() + " to Cart");
            }
        }

        private void hideOrderButton() {
            btnOrder.setVisibility(View.GONE);
        }
    }
}