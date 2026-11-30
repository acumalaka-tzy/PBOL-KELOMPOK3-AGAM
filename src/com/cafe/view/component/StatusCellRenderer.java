package com.cafe.view.component;

import com.cafe.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

/**
 * Renderer sel tabel reusable untuk menyorot status (Tersedia/Aktif/Aman, Menipis, Nonaktif).
 */
public class StatusCellRenderer extends DefaultTableCellRenderer {
    public StatusCellRenderer() {
        setHorizontalAlignment(SwingConstants.CENTER);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        setFont(Theme.FONT_BODY_BOLD);

        if (isSelected) {
            return c;
        }

        String text = value != null ? value.toString().trim().toUpperCase() : "";
        switch (text) {
            case "TERSEDIA", "AKTIF", "AMAN", "COMPLETED" -> {
                c.setForeground(Theme.SUCCESS);
                c.setBackground(Theme.SUCCESS_BG);
            }
            case "MENIPIS", "PENDING" -> {
                c.setForeground(Theme.WARNING);
                c.setBackground(Theme.WARNING_BG);
            }
            case "NONAKTIF", "HABIS", "CANCELLED" -> {
                c.setForeground(Theme.ERROR);
                c.setBackground(Theme.ERROR_BG);
            }
            default -> {
                c.setForeground(Theme.FOREGROUND);
                c.setBackground(table.getBackground());
            }
        }
        return c;
    }
}
