package com.cafe.view.component;

import com.cafe.view.component.base.BaseButton;
import com.cafe.view.theme.Theme;

import java.awt.Color;

/**
 * Tombol aksi destruktif (Hapus / Batal) berwarna merah konsisten.
 */
public class DangerButton extends BaseButton {
    private static final Color HOVER_BG = new Color(0x96, 0x2E, 0x29);

    public DangerButton(String text) {
        super(text, Theme.ERROR, HOVER_BG, Color.WHITE);
    }
}
