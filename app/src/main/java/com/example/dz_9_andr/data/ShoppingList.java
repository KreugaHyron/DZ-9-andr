package com.example.dz_9_andr.data;

public class ShoppingList {
    private int id;
    private String name;
    private long date;
    private String description;
    private int totalItems;
    private int boughtItems;

    public ShoppingList(int id, String name, long date, String description) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.description = description;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public long getDate() { return date; }
    public String getDescription() { return description; }
    public int getTotalItems() { return totalItems; }
    public void setTotalItems(int totalItems) { this.totalItems = totalItems; }
    public int getBoughtItems() { return boughtItems; }
    public void setBoughtItems(int boughtItems) { this.boughtItems = boughtItems; }
}
