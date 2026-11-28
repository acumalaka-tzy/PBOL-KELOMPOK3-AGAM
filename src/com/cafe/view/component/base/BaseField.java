package com.cafe.view.component.base;

import com.cafe.view.theme.Theme;

import javax.swing.JTextField;
import java.awt.Dimension;

/**
 * Abstract base class untuk komponen input teks reusable dengan tinggi dan tipografi seragam.
 */
public abstract class BaseField extends JTextField {
    protected BaseField(int columns) {
        super(columns);
        initStyle();
    }

    protected BaseField(String text, int columns) {
        super(text, columns);
        initStyle();
    }

    private void initStyle() {
        setFont(Theme.FONT_BODY);
        setForeground(Theme.FOREGROUND);
        setBackground(Theme.SURFACE);
        setPreferredSize(new Dimension(getPreferredSize().width, Theme.CONTROL_HEIGHT));
        setMinimumSize(new Dimension(120, Theme.CONTROL_HEIGHT));
    }

    /**
     * Mengembalikan teks yang sudah di-trim.
     */
    public String getTrimmedText() {
        String raw = getText();
        return raw != null ? raw.trim() : "";
    }
}
