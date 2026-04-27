package com.example.dz_9_andr.data;

public class Product {
    private int id;
    private String name;
    private double count;
    private int listId;
    private boolean checked;
    private int countType;

    public Product(int id, String name, double count, int listId, boolean checked, int countType) {
        this.id = id;
        this.name = name;
        this.count = count;
        this.listId = listId;
        this.checked = checked;
        this.countType = countType;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getCount() { return count; }
    public int getListId() { return listId; }
    public boolean isChecked() { return checked; }
    public int getCountType() { return countType; }

    public void setChecked(boolean checked) { this.checked = checked; }
}
