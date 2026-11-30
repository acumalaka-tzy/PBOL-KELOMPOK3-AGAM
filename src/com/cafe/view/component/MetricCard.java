package com.cafe.view.component;

import com.cafe.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;

/**
 * Kartu ringkasan angka operasional yang minimalis untuk Dashboard.
 */
public class MetricCard extends JPanel {
    private final JLabel titleLabel;
    private final JLabel valueLabel;
    private final JLabel hintLabel;

    public MetricCard(String title, String initialValue, String hint, Color accentColor) {
        setLayout(new BorderLayout(0, Theme.PADDING_XS));
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 4, 1, 1, accentColor != null ? accentColor : Theme.PRIMARY),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.FONT_SMALL);
        titleLabel.setForeground(Theme.MUTED_FOREGROUND);

        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(Theme.FONT_METRIC);
        valueLabel.setForeground(Theme.FOREGROUND);

        hintLabel = new JLabel(hint != null ? hint : "");
        hintLabel.setFont(Theme.FONT_SMALL);
        hintLabel.setForeground(Theme.MUTED_FOREGROUND);

        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(hintLabel, BorderLayout.SOUTH);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setHint(String hint) {
        hintLabel.setText(hint != null ? hint : "");
    }
}
