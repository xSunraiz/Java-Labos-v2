package bsu.rfe.java.gr7.kazushchyk.lab_Tres.varA8;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.swing.table.AbstractTableModel;

public class GornerTableModel extends AbstractTableModel {
    private final double from;
    private final double to;
    private final double step;

    private final double[] xValues;
    private final double[] yValues;

    // Показываем до пяти знаков после точки, как в методичке.
    private static final DecimalFormat FORMAT = new DecimalFormat(
            "0.#####", DecimalFormatSymbols.getInstance(Locale.US));

    public GornerTableModel(double from, double to, double step, Double[] coefficients) {
        if (!Double.isFinite(from) || !Double.isFinite(to) || !Double.isFinite(step)
                || from > to || step <= 0) {
            throw new IllegalArgumentException("Укажите начало ≤ конца и положительный шаг.");
        }

        double numberOfSteps = (to - from) / step;
        if (!Double.isFinite(numberOfSteps) || numberOfSteps >= 100000) {
            throw new IllegalArgumentException("Слишком много точек. Увеличьте шаг.");
        }

        this.from = from;
        this.to = to;
        this.step = step;

        // Не выходим за правую границу отрезка.
        // Малый допуск компенсирует погрешность деления Double.
        int rows = (int) Math.floor(numberOfSteps + 1e-9) + 1;
        xValues = new double[rows];
        yValues = new double[rows];

        for (int i = 0; i < rows; i++) {
            double x = Math.min(to, from + step * i);
            double y = calculatePolynomial(x, coefficients);

            if (!Double.isFinite(y)) {
                throw new IllegalArgumentException("Значение многочлена вышло за допустимый диапазон.");
            }

            xValues[i] = x;
            yValues[i] = y;
        }
    }

    // Схема Горнера: коэффициенты передаются от старшей степени к младшей.
    public static double calculatePolynomial(double x, Double[] coefficients) {
        double result = 0;
        for (double coefficient : coefficients) {
            result = result * x + coefficient;
        }
        return result;
    }

    public static String formatValue(double value) {
        return FORMAT.format(value);
    }

    // Вариант A8: дробную часть рассматриваем как запись целого числа.
    // Достаточно проверить её последнюю цифру (например, 12.35 -> 35).
    public static boolean isFractionOdd(double value) {
        String text = formatValue(value);
        int dot = text.indexOf('.');

        if (dot < 0) {
            return false; // Дробная часть равна нулю.
        }

        int lastDigit = text.charAt(text.length() - 1) - '0';
        return lastDigit % 2 != 0;
    }

    public double getFrom() {
        return from;
    }

    public double getTo() {
        return to;
    }

    public double getStep() {
        return step;
    }

    @Override
    public int getRowCount() {
        return xValues.length;
    }

    @Override
    public int getColumnCount() {
        return 3;
    }

    @Override
    public String getColumnName(int col) {
        switch (col) {
            case 0: return "Значение X";
            case 1: return "Значение многочлена";
            default: return "Дробная часть нечётная";
        }
    }

    @Override
    public Class<?> getColumnClass(int col) {
        if (col == 2) {
            return Boolean.class; // JTable отобразит значение в виде флажка.
        }
        return Double.class;
    }

    @Override
    public Object getValueAt(int row, int col) {
        switch (col) {
            case 0: return xValues[row];
            case 1: return yValues[row];
            default: return isFractionOdd(yValues[row]);
        }
    }
}