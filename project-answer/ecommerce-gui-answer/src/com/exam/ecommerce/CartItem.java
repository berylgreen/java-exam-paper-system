package com.exam.ecommerce;

public class CartItem {
    private final String name;
    private final double price;

    public CartItem(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return String.format("%s - %.2f 元", name, price);
    }
}
