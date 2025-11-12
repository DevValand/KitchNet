package com.example.kitchnet.models;

public class Category {
    private String name;
    private int itemCount;
    private int iconResId;

    public Category() {
        // Required empty constructor for Firebase
    }

    public Category(String name, int itemCount, int iconResId) {
        this.name = name;
        this.itemCount = itemCount;
        this.iconResId = iconResId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public int getIconResId() {
        return iconResId;
    }

    public void setIconResId(int iconResId) {
        this.iconResId = iconResId;
    }
}