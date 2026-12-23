package bsu.rfe.java.gr7.kazushchyk.lab_Tres.varA8;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class GornerTableCellRenderer extends DefaultTableCellRenderer {
    private String needle = null;

    public void setNeedle(String needle) {
        this.needle = needle;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int col) {

        String text = GornerTableModel.formatValue((Double) value);
        super.getTableCellRendererComponent(table, text, isSelected, hasFocus, row, col);

        // Ищем совпадения только в столбце значений многочлена.
        if (table.convertColumnIndexToModel(col) == 1 && text.equals(needle)) {
            setBackground(new Color(255, 170, 170));
            setForeground(Color.BLACK);
        } else if (isSelected) {
            setBackground(table.getSelectionBackground());
            setForeground(table.getSelectionForeground());
        } else {
            setBackground(table.getBackground());
            setForeground(table.getForeground());
        }

        return this;
    }
}
