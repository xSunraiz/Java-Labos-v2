package bsu.rfe.java.gr7.kazushchyk.lab_Dos.varA10;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class MainApplication extends JFrame {
    private final JTextField textFieldX = new JTextField("0", 8);
    private final JTextField textFieldY = new JTextField("0", 8);
    private final JTextField textFieldZ = new JTextField("0", 8);
    private final JTextField textFieldResult = new JTextField("0", 26);

    private final ButtonGroup radioButtons = new ButtonGroup();
    private final Box hboxFormulaType = Box.createHorizontalBox();
    private int formulaId = 1;

    private Double sum = 0.0;
    private Double lastResult = null;

    // Формула №1, вариант A10 (страница 30).
    public static double calculate1(double x, double y, double z) {
        double underRoot = x * x + Math.sin(z) + Math.exp(Math.cos(z));

        if (y <= 0 || underRoot < 0) {
            throw new IllegalArgumentException("Для формулы 1 необходимо y > 0 и неотрицательное подкоренное выражение.");
        }

        return Math.sin(Math.log(y) + Math.sin(Math.PI * y * y))
                * Math.pow(underRoot, 0.25);
    }

    // Формула №2, вариант A10 (страница 31).
    public static double calculate2(double x, double y, double z) {
        double power = Math.pow(x, z);

        if (z + y <= 0 || power <= 0 || !Double.isFinite(power)) {
            throw new IllegalArgumentException("Для формулы 2 необходимо z + y > 0 и x^z > 0.");
        }

        double denominator = Math.sqrt(z + y) * Math.log(power);
        if (denominator == 0) {
            throw new IllegalArgumentException("Знаменатель формулы 2 равен нулю.");
        }

        return Math.exp(0.5 * x) / denominator;
    }

    private void addRadioButton(String name, int id) {
        JRadioButton button = new JRadioButton(name);
        button.addActionListener(event -> formulaId = id);
        radioButtons.add(button);
        hboxFormulaType.add(button);
        if (id == 1) {
            button.setSelected(true);
        }
    }

    public MainApplication() {
        super("Вычисление формул — A10");

        // Выбор одной из двух формул.
        hboxFormulaType.setBorder(BorderFactory.createTitledBorder("Выбор формулы"));
        hboxFormulaType.add(Box.createHorizontalGlue());
        addRadioButton("Формула sin(ln(y) + sin(πy²)) · (x² + sin(z) + e^cos(z))^(1/4)", 1);
        hboxFormulaType.add(Box.createHorizontalStrut(24));
        addRadioButton("Формула e^(0,5x) / (√(z + y) · ln(x^z))", 2);
        hboxFormulaType.add(Box.createHorizontalGlue());

        // Область ввода трёх переменных.
        Box hboxVariables = Box.createHorizontalBox();
        hboxVariables.setBorder(BorderFactory.createTitledBorder("Переменные"));
        hboxVariables.add(Box.createHorizontalGlue());

        addField(hboxVariables, "X:", textFieldX);
        hboxVariables.add(Box.createHorizontalStrut(12));
        addField(hboxVariables, "Y:", textFieldY);
        hboxVariables.add(Box.createHorizontalStrut(12));
        addField(hboxVariables, "Z:", textFieldZ);

        hboxVariables.add(Box.createHorizontalGlue());

        Box hboxResult = Box.createHorizontalBox();
        hboxResult.add(Box.createHorizontalGlue());
        textFieldResult.setEditable(false);
        addField(hboxResult, "Результат:", textFieldResult);
        hboxResult.add(Box.createHorizontalGlue());

        // Обработчики кнопок.
        JButton buttonCalc = new JButton("Вычислить");
        buttonCalc.addActionListener(event -> calculate());

        JButton buttonReset = new JButton("Очистить поля");
        buttonReset.addActionListener(event -> clearFields());

        JButton buttonMC = new JButton("MC");
        buttonMC.addActionListener(event -> {
            sum = 0.0;
            textFieldResult.setText(sum.toString());
        });

        JButton buttonMPlus = new JButton("M+");
        buttonMPlus.addActionListener(event -> addToMemory());

        Box hboxButtons = Box.createHorizontalBox();
        hboxButtons.add(Box.createHorizontalGlue());
        hboxButtons.add(buttonCalc);
        hboxButtons.add(Box.createHorizontalStrut(8));
        hboxButtons.add(buttonReset);
        hboxButtons.add(Box.createHorizontalStrut(8));
        hboxButtons.add(buttonMC);
        hboxButtons.add(Box.createHorizontalStrut(8));
        hboxButtons.add(buttonMPlus);
        hboxButtons.add(Box.createHorizontalGlue());

        // Собираем горизонтальные области в вертикальный контейнер.
        Box contentBox = Box.createVerticalBox();
        contentBox.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contentBox.add(hboxFormulaType);
        contentBox.add(Box.createVerticalStrut(8));
        contentBox.add(hboxVariables);
        contentBox.add(Box.createVerticalStrut(12));
        contentBox.add(hboxResult);
        contentBox.add(Box.createVerticalStrut(16));
        contentBox.add(hboxButtons);
        contentBox.add(Box.createVerticalGlue());

        getContentPane().add(contentBox, BorderLayout.CENTER);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void addField(Box box, String label, JTextField field) {
        box.add(new JLabel(label));
        box.add(Box.createHorizontalStrut(6));
        field.setMaximumSize(field.getPreferredSize());
        box.add(field);
    }

    private void calculate() {
        try {
            double x = Double.parseDouble(textFieldX.getText().trim().replace(',', '.'));
            double y = Double.parseDouble(textFieldY.getText().trim().replace(',', '.'));
            double z = Double.parseDouble(textFieldZ.getText().trim().replace(',', '.'));

            if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
                throw new IllegalArgumentException("Введите конечные числа.");
            }

            double result;
            if (formulaId == 1) {
                result = calculate1(x, y, z);
            } else {
                result = calculate2(x, y, z);
            }

            if (!Double.isFinite(result)) {
                throw new IllegalArgumentException("Результат вычисления не является конечным числом.");
            }

            lastResult = result;
            textFieldResult.setText(lastResult.toString());
        } catch (NumberFormatException ex) {
            lastResult = null;
            textFieldResult.setText("Ошибка");
            showError("Неверный формат числа.");
        } catch (IllegalArgumentException ex) {
            lastResult = null;
            textFieldResult.setText("Ошибка");
            showError(ex.getMessage());
        }
    }

    private void addToMemory() {
        if (lastResult == null) {
            showError("Сначала выполните вычисление.");
            return;
        }

        double newSum = sum + lastResult;
        if (!Double.isFinite(newSum)) {
            showError("Сумма вышла за допустимый диапазон.");
            return;
        }

        sum = newSum;
        textFieldResult.setText(sum.toString());
    }

    private void clearFields() {
        textFieldX.setText("0");
        textFieldY.setText("0");
        textFieldZ.setText("0");
        textFieldResult.setText("0");
        lastResult = null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainApplication frame = new MainApplication();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}

