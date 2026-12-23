package bsu.rfe.java.gr7.kazushchyk.lab_Tres.varA8;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.BufferedWriter;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {
    private final Double[] coefficients;

    private final JTextField textFieldFrom = new JTextField("0.0", 8);
    private final JTextField textFieldTo = new JTextField("1.0", 8);
    private final JTextField textFieldStep = new JTextField("0.1", 8);

    private final JPanel resultPanel = new JPanel(new BorderLayout());
    private final GornerTableCellRenderer renderer = new GornerTableCellRenderer();

    private final JMenuItem saveToTextMenuItem = new JMenuItem("Сохранить в текстовый файл");
    private final JMenuItem saveToGraphicsMenuItem = new JMenuItem("Сохранить данные для построения графика");
    private final JMenuItem searchValueMenuItem = new JMenuItem("Найти значение многочлена");

    private JFileChooser fileChooser;
    private GornerTableModel data;
    private JTable table;

    public MainFrame(Double[] coefficients) {
        super("Табулирование многочлена — A8");
        this.coefficients = coefficients;
        setSize(700, 500);
        setLocationRelativeTo(null);

        createMenu();

        JPanel rangePanel = new JPanel(new FlowLayout());
        rangePanel.setBorder(BorderFactory.createTitledBorder("Интервал табулирования"));
        rangePanel.add(new JLabel("От:"));
        rangePanel.add(textFieldFrom);
        rangePanel.add(new JLabel("До:"));
        rangePanel.add(textFieldTo);
        rangePanel.add(new JLabel("Шаг:"));
        rangePanel.add(textFieldStep);

        JButton buttonCalc = new JButton("Вычислить");
        buttonCalc.addActionListener(event -> calculate());

        JButton buttonReset = new JButton("Очистить поля");
        buttonReset.addActionListener(event -> reset());

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(buttonCalc);
        buttons.add(buttonReset);

        getContentPane().add(rangePanel, BorderLayout.NORTH);
        getContentPane().add(resultPanel, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);

        setDataActionsEnabled(false);
    }

    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        JMenu fileMenu = new JMenu("Файл");
        fileMenu.add(saveToTextMenuItem);
        fileMenu.add(saveToGraphicsMenuItem);
        saveToTextMenuItem.addActionListener(event -> save(false));
        saveToGraphicsMenuItem.addActionListener(event -> save(true));

        JMenu tableMenu = new JMenu("Таблица");
        tableMenu.add(searchValueMenuItem);
        searchValueMenuItem.addActionListener(event -> search());

        JMenu helpMenu = new JMenu("Справка");
        JMenuItem about = new JMenuItem("О программе");
        about.addActionListener(event -> JOptionPane.showMessageDialog(this,
                "Лабораторная работа №3, вариант A8\nФИО: \nГруппа: 7",
                "О программе", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(about);

        menuBar.add(fileMenu);
        menuBar.add(tableMenu);
        menuBar.add(helpMenu);
    }

    private void setDataActionsEnabled(boolean enabled) {
        saveToTextMenuItem.setEnabled(enabled);
        saveToGraphicsMenuItem.setEnabled(enabled);
        searchValueMenuItem.setEnabled(enabled);
    }

    private void calculate() {
        try {
            double from = readNumber(textFieldFrom.getText());
            double to = readNumber(textFieldTo.getText());
            double step = readNumber(textFieldStep.getText());

            // Модель хранит результаты, JTable отвечает за их отображение.
            data = new GornerTableModel(from, to, step, coefficients);
            renderer.setNeedle(null);

            table = new JTable(data);
            table.setDefaultRenderer(Double.class, renderer);
            table.setRowHeight(26);

            resultPanel.removeAll();
            resultPanel.add(new JScrollPane(table), BorderLayout.CENTER);
            resultPanel.revalidate();
            resultPanel.repaint();

            setDataActionsEnabled(true);
        } catch (NumberFormatException ex) {
            showError("Неверный формат числа.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void reset() {
        textFieldFrom.setText("0.0");
        textFieldTo.setText("1.0");
        textFieldStep.setText("0.1");

        data = null;
        table = null;
        renderer.setNeedle(null);
        resultPanel.removeAll();
        resultPanel.revalidate();
        resultPanel.repaint();
        setDataActionsEnabled(false);
    }

    private void search() {
        String input = JOptionPane.showInputDialog(this, "Введите значение для поиска:");
        if (input == null) {
            return;
        }

        try {
            double value = readNumber(input);
            renderer.setNeedle(GornerTableModel.formatValue(value));
            table.repaint();
        } catch (NumberFormatException ex) {
            showError("Неверный формат искомого числа.");
        }
    }

    private void save(boolean graphics) {
        if (fileChooser == null) {
            fileChooser = new JFileChooser(new File("."));
        }
        if (fileChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = fileChooser.getSelectedFile();
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                "Файл уже существует. Перезаписать?", "Сохранение",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (graphics) {
                saveToGraphicsFile(file);
            } else {
                saveToTextFile(file);
            }
        } catch (IOException ex) {
            showError("Не удалось сохранить файл: " + ex.getMessage());
        }
    }

    // Двоичный формат: строго чередующиеся пары X, Y по 8 байт.
    protected void saveToGraphicsFile(File file) throws IOException {
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(file))) {
            for (int i = 0; i < data.getRowCount(); i++) {
                out.writeDouble((Double) data.getValueAt(i, 0));
                out.writeDouble((Double) data.getValueAt(i, 1));
            }
        }
    }

    protected void saveToTextFile(File file) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            out.write("Результаты табулирования многочлена по схеме Горнера");
            out.newLine();
            out.write("Многочлен: " + polynomialText());
            out.newLine();
            out.write("Интервал от " + data.getFrom() + " до " + data.getTo()
                    + " с шагом " + data.getStep());
            out.newLine();
            out.write("X\tY\tДробная часть нечётная");
            out.newLine();

            for (int i = 0; i < data.getRowCount(); i++) {
                out.write(data.getValueAt(i, 0) + "\t" + data.getValueAt(i, 1)
                        + "\t" + data.getValueAt(i, 2));
                out.newLine();
            }
        }
    }

    private String polynomialText() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < coefficients.length; i++) {
            if (i > 0) {
                text.append(coefficients[i] < 0 ? " - " : " + ");
            }
            double coefficient = i == 0 ? coefficients[i] : Math.abs(coefficients[i]);
            text.append(coefficient).append("*X^").append(coefficients.length - i - 1);
        }
        return text.toString();
    }

    private static double readNumber(String text) {
        double value = Double.parseDouble(text.trim().replace(',', '.'));
        if (!Double.isFinite(value)) {
            throw new NumberFormatException("Требуется конечное число");
        }
        return value;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Задайте коэффициенты многочлена в аргументах программы.");
            return;
        }

        Double[] coefficients = new Double[args.length];
        for (int i = 0; i < args.length; i++) {
            try {
                coefficients[i] = readNumber(args[i]);
            } catch (NumberFormatException ex) {
                System.out.println("Некорректный коэффициент: " + args[i]);
                return;
            }
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(coefficients);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
