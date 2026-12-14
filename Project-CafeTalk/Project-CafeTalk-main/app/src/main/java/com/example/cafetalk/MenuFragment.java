package com.example.cafetalk;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MenuFragment extends Fragment implements SimpleMenuAdapter.OnOrderButtonClickListener {

    private RecyclerView recyclerView;
    private SimpleMenuAdapter adapter;
    private Button btnBreakfast, btnLunch;
    private CartManager cartManager;
    private String currentTab = "Breakfast";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_menu, container, false);

        initializeViews(view);
        setupRecyclerView();
        setupButtonListeners();
        loadBreakfastItems();

        return view;
    }

    private void initializeViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView_menu);
        btnBreakfast = view.findViewById(R.id.btn_breakfast);
        btnLunch = view.findViewById(R.id.btn_lunch);
        cartManager = CartManager.getInstance();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void setupButtonListeners() {
        btnBreakfast.setOnClickListener(v -> switchToBreakfast());
        btnLunch.setOnClickListener(v -> switchToLunch());
    }

    private void loadBreakfastItems() {
        List<FoodItem> breakfastItems = cartManager.getBreakfastItems();
        adapter = new SimpleMenuAdapter(breakfastItems, this);
        recyclerView.setAdapter(adapter);
        updateButtonAppearance();
    }

    private void loadLunchItems() {
        List<FoodItem> lunchItems = cartManager.getLunchItems();
        adapter.updateData(lunchItems);
        updateButtonAppearance();
    }

    private void switchToBreakfast() {
        if (!currentTab.equals("Breakfast")) {
            currentTab = "Breakfast";
            loadBreakfastItems();
        }
    }

    private void switchToLunch() {
        if (!currentTab.equals("Lunch")) {
            currentTab = "Lunch";
            loadLunchItems();
        }
    }

    private void updateButtonAppearance() {
        if (currentTab.equals("Breakfast")) {
            btnBreakfast.setBackgroundResource(R.drawable.tab_button_selected);
            btnBreakfast.setTextColor(getResources().getColor(android.R.color.white));
            btnLunch.setBackgroundResource(R.drawable.tab_button_unselected);
            btnLunch.setTextColor(getResources().getColor(android.R.color.darker_gray));
        } else {
            btnLunch.setBackgroundResource(R.drawable.tab_button_selected);
            btnLunch.setTextColor(getResources().getColor(android.R.color.white));
            btnBreakfast.setBackgroundResource(R.drawable.tab_button_unselected);
            btnBreakfast.setTextColor(getResources().getColor(android.R.color.darker_gray));
        }
    }

    @Override
    public void onOrderButtonClick(FoodItem foodItem, int quantity) {
        cartManager.addToCart(foodItem, quantity);
        Toast.makeText(getContext(),
                "✓ " + foodItem.getName() + " (x" + quantity + ") added to cart!",
                Toast.LENGTH_LONG).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh menu when returning to fragment
        if (currentTab.equals("Breakfast")) {
            loadBreakfastItems();
        } else {
            loadLunchItems();
        }
    }
}