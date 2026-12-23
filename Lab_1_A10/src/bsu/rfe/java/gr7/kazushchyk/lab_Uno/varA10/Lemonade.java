package bsu.rfe.java.gr7.kazushchyk.lab_Uno.varA10;

import java.util.Locale;

public class Lemonade extends Food {
    private final String taste;

    public Lemonade(String taste) {
        super("Лимонад");
        taste = taste.toLowerCase(Locale.ROOT);

        if (!taste.equals("лимон") && !taste.equals("апельсин") && !taste.equals("клубника")) {
            throw new IllegalArgumentException("Неизвестный вкус лимонада: " + taste);
        }
        this.taste = taste;
    }

    public String getTaste() {
        return taste;
    }

    @Override
    public void consume() {
        System.out.println(this + " выпит");
    }

    @Override
    public String toString() {
        return super.toString() + " со вкусом '" + taste.toUpperCase() + "'";
    }
}
