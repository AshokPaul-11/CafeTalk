package com.example.cafetalk;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static CartManager instance;
    private List<FoodItem> cartItems;
    private List<OrderHistory> orderHistory;
    private List<FoodItem> menuItems;
    private CartUpdateListener cartUpdateListener;
    private int orderCounter = 1;

    public interface CartUpdateListener {
        void onCartUpdated(List<FoodItem> cartItems, double totalAmount, int totalItems);
    }

    private CartManager() {
        cartItems = new ArrayList<>();
        orderHistory = new ArrayList<>();
        menuItems = new ArrayList<>();
        initializeDefaultMenu();
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    // Cart Management Methods
    public void addToCart(FoodItem foodItem, int quantity) {
        boolean itemExists = false;
        for (FoodItem cartItem : cartItems) {
            if (cartItem.getName().equals(foodItem.getName())) {
                cartItem.setQuantity(cartItem.getQuantity() + quantity);
                itemExists = true;
                break;
            }
        }

        if (!itemExists) {
            FoodItem cartItem = new FoodItem(
                    foodItem.getName(),
                    foodItem.getDescription(),
                    foodItem.getCategory(),
                    foodItem.getPrice()
            );
            cartItem.setQuantity(quantity);
            cartItems.add(cartItem);
        }
        notifyCartUpdated();
    }

    public void removeFromCart(FoodItem foodItem) {
        cartItems.removeIf(item -> item.getName().equals(foodItem.getName()));
        notifyCartUpdated();
    }

    public void updateQuantity(FoodItem foodItem, int newQuantity) {
        for (FoodItem cartItem : cartItems) {
            if (cartItem.getName().equals(foodItem.getName())) {
                if (newQuantity <= 0) {
                    cartItems.remove(cartItem);
                } else {
                    cartItem.setQuantity(newQuantity);
                }
                break;
            }
        }
        notifyCartUpdated();
    }

    public void clearCart() {
        cartItems.clear();
        notifyCartUpdated();
    }

    public List<FoodItem> getCartItems() {
        return new ArrayList<>(cartItems);
    }

    public double getTotalAmount() {
        double total = 0;
        for (FoodItem item : cartItems) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public int getTotalItems() {
        int total = 0;
        for (FoodItem item : cartItems) {
            total += item.getQuantity();
        }
        return total;
    }

    // Order History Methods
    public void addOrderToHistory(List<FoodItem> items, double totalAmount) {
        List<FoodItem> orderItems = new ArrayList<>();
        for (FoodItem item : items) {
            FoodItem copyItem = new FoodItem(
                    item.getName(),
                    item.getDescription(),
                    item.getCategory(),
                    item.getPrice()
            );
            copyItem.setQuantity(item.getQuantity());
            orderItems.add(copyItem);
        }

        OrderHistory order = new OrderHistory(orderItems, totalAmount, orderCounter);
        orderHistory.add(0, order);
        orderCounter++;
    }

    public void updateOrderStatus(int orderNumber, String status) {
        for (OrderHistory order : orderHistory) {
            if (order.getOrderNumber() == orderNumber) {
                order.setStatus(status);
                break;
            }
        }
    }

    public OrderHistory getOrderByNumber(int orderNumber) {
        for (OrderHistory order : orderHistory) {
            if (order.getOrderNumber() == orderNumber) {
                return order;
            }
        }
        return null;
    }

    public List<OrderHistory> getOrderHistory() {
        return new ArrayList<>(orderHistory);
    }

    public double getTotalSpent() {
        double total = 0;
        for (OrderHistory order : orderHistory) {
            total += order.getTotalAmount();
        }
        return total;
    }

    public int getTotalOrders() {
        return orderHistory.size();
    }

    // Menu Item Management Methods
    public void addMenuItem(FoodItem foodItem) {
        menuItems.add(foodItem);
    }

    public void updateMenuItem(int position, FoodItem foodItem) {
        if (position >= 0 && position < menuItems.size()) {
            menuItems.set(position, foodItem);
        }
    }

    public void deleteMenuItem(int position) {
        if (position >= 0 && position < menuItems.size()) {
            menuItems.remove(position);
        }
    }

    public void toggleItemAvailability(int position) {
        if (position >= 0 && position < menuItems.size()) {
            FoodItem item = menuItems.get(position);
            item.setAvailable(!item.isAvailable());
        }
    }

    public List<FoodItem> getMenuItems() {
        return new ArrayList<>(menuItems);
    }

    public List<FoodItem> getBreakfastItems() {
        List<FoodItem> breakfast = new ArrayList<>();
        for (FoodItem item : menuItems) {
            if ("Breakfast".equals(item.getCategory()) && item.isAvailable()) {
                breakfast.add(item);
            }
        }
        return breakfast;
    }

    public List<FoodItem> getLunchItems() {
        List<FoodItem> lunch = new ArrayList<>();
        for (FoodItem item : menuItems) {
            if ("Lunch".equals(item.getCategory()) && item.isAvailable()) {
                lunch.add(item);
            }
        }
        return lunch;
    }

    public void initializeDefaultMenu() {
        if (menuItems.isEmpty()) {
            // Breakfast Items
            menuItems.add(new FoodItem("Samosa", "Crispy and spicy", "Breakfast", 10));
            menuItems.add(new FoodItem("Parata", "Flaky and soft", "Breakfast", 12));
            menuItems.add(new FoodItem("Tea", "Hot and refreshing", "Breakfast", 15));
            menuItems.add(new FoodItem("Egg Toast", "With butter", "Breakfast", 25));
            menuItems.add(new FoodItem("Porota", "With vegetables", "Breakfast", 18));

            // Lunch Items
            menuItems.add(new FoodItem("Chicken Curry", "Spicy with rice", "Lunch", 80));
            menuItems.add(new FoodItem("Rui Curry", "Fish curry", "Lunch", 90));
            menuItems.add(new FoodItem("Egg Curry", "With boiled eggs", "Lunch", 20));
            menuItems.add(new FoodItem("Beef Curry", "Special recipe", "Lunch", 120));
            menuItems.add(new FoodItem("Dal Curry", "Lentil soup", "Lunch", 15));
        }
    }

    public void setCartUpdateListener(CartUpdateListener listener) {
        this.cartUpdateListener = listener;
    }

    private void notifyCartUpdated() {
        if (cartUpdateListener != null) {
            cartUpdateListener.onCartUpdated(getCartItems(), getTotalAmount(), getTotalItems());
        }
    }
}