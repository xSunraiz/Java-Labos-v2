package bsu.rfe.java.gr7.kazushchyk.lab_Uno.varA10;


public abstract class Food implements Consumable {
    private final String name;

    public Food(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    // В варианте A продукты сравниваем только по названию.
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Food)) {
            return false;
        }
        Food other = (Food) obj;
        return name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}