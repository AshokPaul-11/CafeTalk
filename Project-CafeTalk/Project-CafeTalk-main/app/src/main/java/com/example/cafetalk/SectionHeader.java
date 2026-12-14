package com.example.cafetalk;

public class SectionHeader implements MenuItem {
    private String headerTitle;

    public SectionHeader(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    @Override
    public int getType() {
        return TYPE_HEADER;
    }
}