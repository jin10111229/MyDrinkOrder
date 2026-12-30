package com.mycompany.mydrinkorder;

public class Drink {
    private int id;
    private String name;
    private String imageFile;
    private int price;
    private String description;

    public Drink(int id, String name, String imageFile, int price, String description) {
        this.id = id;
        this.name = name;
        this.imageFile = imageFile;
        this.price = price;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getImageFile() {
        return imageFile;
    }

    public int getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }
}