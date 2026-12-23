package bsu.rfe.java.gr7.kazushchyk.lab_Cuatro.varA8;

import java.awt.BorderLayout;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {
    private final GraphicsDisplay display = new GraphicsDisplay();
    private JFileChooser fileChooser;

    private final JCheckBoxMenuItem showAxisMenuItem =
            new JCheckBoxMenuItem("Показывать оси координат", true);
    private final JCheckBoxMenuItem showMarkersMenuItem =
            new JCheckBoxMenuItem("Показывать маркеры точек", true);

    public MainFrame() {
        super("Отображение графика — A8");
        setSize(800, 600);
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem open = new JMenuItem("Открыть файл с графиком");
        open.addActionListener(event -> chooseFile());
        fileMenu.add(open);
        menuBar.add(fileMenu);

        JMenu graphicsMenu = new JMenu("График");
        graphicsMenu.add(showAxisMenuItem);
        graphicsMenu.add(showMarkersMenuItem);
        menuBar.add(graphicsMenu);

        showAxisMenuItem.addActionListener(event ->
                display.setShowAxis(showAxisMenuItem.isSelected()));
        showMarkersMenuItem.addActionListener(event ->
                display.setShowMarkers(showMarkersMenuItem.isSelected()));

        // Пока график не загружен, управлять его отображением нельзя.
        showAxisMenuItem.setEnabled(false);
        showMarkersMenuItem.setEnabled(false);

        getContentPane().add(display, BorderLayout.CENTER);
    }

    private void chooseFile() {
        if (fileChooser == null) {
            fileChooser = new JFileChooser(new File("."));
        }

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            openGraphics(fileChooser.getSelectedFile());
        }
    }

    protected void openGraphics(File file) {
        try {
            Double[][] graphicsData = readGraphicsFile(file);
            display.showGraphics(graphicsData);

            showAxisMenuItem.setEnabled(true);
            showMarkersMenuItem.setEnabled(true);
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Ошибка загрузки данных", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Формат файла из лабораторной №3: X, Y, X, Y ... (double, по 8 байт).
    public static Double[][] readGraphicsFile(File file) throws IOException {
        long size = file.length();
        if (size == 0 || size % 16 != 0) {
            throw new IOException("Файл должен содержать пары чисел Double.");
        }
        if (size / 16 > 1000000) {
            throw new IOException("Слишком много точек в файле.");
        }

        Double[][] data = new Double[(int) (size / 16)][2];

        try (DataInputStream in = new DataInputStream(new FileInputStream(file))) {
            for (int i = 0; i < data.length; i++) {
                double x = in.readDouble();
                double y = in.readDouble();

                if (!Double.isFinite(x) || !Double.isFinite(y)) {
                    throw new IOException("Координаты должны быть конечными числами.");
                }

                data[i][0] = x;
                data[i][1] = y;
            }
        }

        return data;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
