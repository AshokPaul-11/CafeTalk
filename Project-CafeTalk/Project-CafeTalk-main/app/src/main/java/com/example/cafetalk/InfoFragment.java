package com.example.cafetalk;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

public class InfoFragment extends Fragment {

    private Button btnAdmin;

    public InfoFragment() {
        // Required empty public constructor
    }

    public static InfoFragment newInstance() {
        return new InfoFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_info, container, false);

        // Initialize admin button
        btnAdmin = view.findViewById(R.id.btn_admin);

        // Set up admin button click listener
        btnAdmin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAdminPanel();
            }
        });

        // Optional: You can hide the admin button for regular users
        // and show it only for admin users. For now, we'll keep it visible for testing.
        // btnAdmin.setVisibility(View.VISIBLE);

        return view;
    }

    private void openAdminPanel() {
        try {
            // Start AdminActivity
            Intent intent = new Intent(getActivity(), AdminActivity.class);
            startActivity(intent);

            // Optional: Show a message
            Toast.makeText(getActivity(), "Opening Admin Panel...", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            // Handle case where AdminActivity might not be available
            Toast.makeText(getActivity(), "Admin panel not available", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // You can add any refresh logic here if needed
    }
}