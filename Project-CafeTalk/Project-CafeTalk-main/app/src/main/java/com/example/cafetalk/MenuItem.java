package com.example.cafetalk;

public interface MenuItem {
    int TYPE_HEADER = 0;
    int TYPE_FOOD = 1;

    int getType();
}