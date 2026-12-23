package bsu.rfe.java.gr7.kazushchyk.lab_Uno.varA10;

public class Cheese extends Food {
    public Cheese() {
        super("Сыр");
    }

    @Override
    public void consume() {
        System.out.println(this + " съеден");
    }
}
