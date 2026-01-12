package vista;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;

public class ButtonRenderer extends JButton implements TableCellRenderer {
    private final String textoBase; // guardar el texto original

    public ButtonRenderer(String texto, Color color) {
        this.textoBase = texto;
        setText(texto);
        setOpaque(true);
        setBackground(color);
        setForeground(Color.BLACK);
        setFont(new Font("Arial", Font.BOLD, 12));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        if (Boolean.TRUE.equals(value)) {
            setText(textoBase + " ✓");
        } else {
            setText(textoBase);
        }
        return this;
    }
}

