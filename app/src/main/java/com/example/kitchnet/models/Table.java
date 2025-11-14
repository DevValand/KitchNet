package com.example.kitchnet.models;

import java.io.Serializable;

public class Table implements Serializable {
    private String id;
    private String tableName;
    private String category;
    private int seatingCapacity;
    private String status; // Available, Occupied, Reserved

    public Table() {
        // Empty constructor needed for Firestore
    }

    public Table(String id, String tableName, String category, int seatingCapacity, String status) {
        this.id = id;
        this.tableName = tableName;
        this.category = category;
        this.seatingCapacity = seatingCapacity;
        this.status = status;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getSeatingCapacity() {
        return seatingCapacity;
    }

    public void setSeatingCapacity(int seatingCapacity) {
        this.seatingCapacity = seatingCapacity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}