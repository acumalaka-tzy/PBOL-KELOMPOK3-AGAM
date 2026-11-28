package com.cafe.view.component.base;

import com.cafe.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Abstract base class untuk tombol reusable dengan gaya, ukuran, dan efek hover konsisten.
 */
public abstract class BaseButton extends JButton {
    private final Color normalBg;
    private final Color hoverBg;
    private final Color textColor;

    protected BaseButton(String text, Color normalBg, Color hoverBg, Color textColor) {
        super(text);
        this.normalBg = normalBg;
        this.hoverBg = hoverBg;
        this.textColor = textColor;
        initStyle();
    }

    private void initStyle() {
        setFont(Theme.FONT_BODY_BOLD);
        setForeground(textColor);
        setBackground(normalBg);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        setMinimumSize(new Dimension(88, Theme.CONTROL_HEIGHT));
        setPreferredSize(new Dimension(Math.max(104, getPreferredSize().width + 12), Theme.CONTROL_HEIGHT));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(normalBg);
            }
        });
    }
}
