package bsu.rfe.java.gr7.kazushchyk.lab_Uno.varA10;

public class MainApplication {
    public static void main(String[] args) {
        Food[] breakfast = new Food[20];
        int itemsSoFar = 0;

        // Создаём продукты из аргументов командной строки.
        for (String arg : args) {
            if (itemsSoFar == breakfast.length) {
                System.out.println("В завтрак можно включить не более 20 продуктов.");
                break;
            }

            try {
                Food food = createFood(arg);
                breakfast[itemsSoFar] = food;
                itemsSoFar++;
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }

        // Для подсчёта важен только тип продукта, а не его параметры.
        System.out.println("Количество сыра: " + countFood(breakfast, new Cheese()));
        System.out.println("Количество яблок: " + countFood(breakfast, new Apple("малое")));
        System.out.println("Количество лимонада: " + countFood(breakfast, new Lemonade("лимон")));
        System.out.println();

        // Полиморфизм: у каждого продукта своя реализация consume().
        for (int i = 0; i < itemsSoFar; i++) {
            breakfast[i].consume();
        }
        System.out.println("Всего хорошего!");
    }

    private static Food createFood(String arg) {
        String[] parts = arg.split("/", -1);

        if (parts[0].equals("Cheese") && parts.length == 1) {
            return new Cheese();
        }
        if (parts[0].equals("Apple") && parts.length == 2 && !parts[1].isEmpty()) {
            return new Apple(parts[1]);
        }
        if (parts[0].equals("Lemonade") && parts.length == 2) {
            return new Lemonade(parts[1]);
        }
        throw new IllegalArgumentException("Продукт не добавлен: " + arg);
    }

    // Используем только equals() из базового класса Food.
    public static int countFood(Food[] breakfast, Food sample) {
        int count = 0;
        for (Food item : breakfast) {
            if (sample.equals(item)) {
                count++;
            }
        }
        return count;
    }
}