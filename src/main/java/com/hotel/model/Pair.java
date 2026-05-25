package com.hotel.model;

// Week 7: Generic class with two type parameters
public class Pair<T, U> {
    private T first;
    private U second;

    public Pair(T first, U second) {
        this.first = first;
        this.second = second;
    }

    public T getFirst() { return first; }
    public U getSecond() { return second; }

    // Week 7: Generic method
    public static <T> void display(T value) {
        System.out.println("Value: " + value);
    }

    // Week 7: Bounded type - only numbers allowed
    public static <T extends Number> double calculateTotal(T price, T nights) {
        return price.doubleValue() * nights.doubleValue();
    }

    @Override
    public String toString() {
        return "(" + first + ", " + second + ")";
    }
}