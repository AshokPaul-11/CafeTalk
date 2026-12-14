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

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartItemViewHolder> {

    private List<FoodItem> cartItems;
    private CartManager cartManager;

    public CartAdapter(List<FoodItem> cartItems) {
        this.cartItems = cartItems;
        this.cartManager = CartManager.getInstance();
    }

    @NonNull
    @Override
    public CartItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartItemViewHolder holder, int position) {
        FoodItem cartItem = cartItems.get(position);
        holder.bind(cartItem);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public void updateData(List<FoodItem> newCartItems) {
        this.cartItems = newCartItems;
        notifyDataSetChanged();
    }

    // Cart Item ViewHolder
    public class CartItemViewHolder extends RecyclerView.ViewHolder {
        private TextView itemName, itemDescription, unitPrice, itemTotal, quantityText;
        private MaterialButton btnDecrease, btnIncrease, btnRemove;
        private FoodItem currentCartItem;

        public CartItemViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize views
            itemName = itemView.findViewById(R.id.text_cart_item_name);
            itemDescription = itemView.findViewById(R.id.text_cart_item_description);
            unitPrice = itemView.findViewById(R.id.text_cart_unit_price);
            itemTotal = itemView.findViewById(R.id.text_cart_item_total);
            quantityText = itemView.findViewById(R.id.text_cart_quantity);
            btnDecrease = itemView.findViewById(R.id.btn_cart_decrease);
            btnIncrease = itemView.findViewById(R.id.btn_cart_increase);
            btnRemove = itemView.findViewById(R.id.btn_remove_item);

            // Setup click listeners
            setupClickListeners();
        }

        private void setupClickListeners() {
            // Increase button click listener
            btnIncrease.setOnClickListener(v -> {
                if (currentCartItem != null) {
                    int newQuantity = currentCartItem.getQuantity() + 1;
                    cartManager.updateQuantity(currentCartItem, newQuantity);
                    updateItemDisplay();
                }
            });

            // Decrease button click listener
            btnDecrease.setOnClickListener(v -> {
                if (currentCartItem != null) {
                    int newQuantity = currentCartItem.getQuantity() - 1;
                    cartManager.updateQuantity(currentCartItem, newQuantity);
                    updateItemDisplay();
                }
            });

            // Remove button click listener
            btnRemove.setOnClickListener(v -> {
                if (currentCartItem != null) {
                    cartManager.removeFromCart(currentCartItem);
                    Toast.makeText(itemView.getContext(),
                            currentCartItem.getName() + " removed from cart",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }

        public void bind(FoodItem cartItem) {
            this.currentCartItem = cartItem;
            updateItemDisplay();
        }

        private void updateItemDisplay() {
            if (currentCartItem != null) {
                itemName.setText(currentCartItem.getName());
                itemDescription.setText(currentCartItem.getDescription());
                unitPrice.setText("Unit Price: " + (int)currentCartItem.getPrice() + " TK");
                quantityText.setText(String.valueOf(currentCartItem.getQuantity()));
                itemTotal.setText((int)currentCartItem.getTotalPrice() + " TK");
            }
        }
    }
}