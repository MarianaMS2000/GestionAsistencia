package vista;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// vista/ButtonEditor.java
public class ButtonEditor extends DefaultCellEditor {

    private final JButton button;
    private final JTable table;
    private final String texto;
    private int row;
    private int col;

    public ButtonEditor(JTable table, String texto, Color color) {
        super(new JCheckBox());
        this.table = table;
        this.texto = texto;
        button = new JButton(texto);
        button.setOpaque(true);
        button.setBackground(color);
        button.setFont(new Font("Arial", Font.BOLD, 12));

        button.addActionListener(e -> {
            stopCellEditing();
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            if (model.getColumnCount() < 6) {
                return;
            }

            for (int c = 2; c <= 4; c++) {
                model.setValueAt(c == col, row, c);
            }
            model.setValueAt(texto, row, 5); 
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        this.row = row;
        this.col = column;
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        return Boolean.TRUE;
    }
}
