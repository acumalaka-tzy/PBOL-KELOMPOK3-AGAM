package com.cafe.view.component;

import com.cafe.view.component.base.BaseButton;
import com.cafe.view.theme.Theme;

import javax.swing.BorderFactory;
import java.awt.Color;

/**
 * Tombol aksi sekunder dengan latar netral hangat dan border halus.
 */
public class SecondaryButton extends BaseButton {
    private static final Color HOVER_BG = new Color(0xE6, 0xDC, 0xCE);

    public SecondaryButton(String text) {
        super(text, Theme.SECONDARY_BG, HOVER_BG, Theme.FOREGROUND);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(7, 15, 7, 15)));
    }
}
