package bsu.rfe.java.gr7.kazushchyk.lab_Uno.varA10;

import bsu.rfe.java.gr7.kazushchyk.lab_Uno.varA10.Food;

public class Apple extends Food {
    private final String size;

    public Apple(String size) {
        super("Яблоко");
        this.size = size;
    }

    public String getSize() {
        return size;
    }

    @Override
    public void consume() {
        System.out.println(this + " съедено");
    }

    @Override
    public String toString() {
        return super.toString() + " размера '" + size.toUpperCase() + "'";
    }
}
