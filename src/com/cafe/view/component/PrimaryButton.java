package com.cafe.view.component;

import com.cafe.view.component.base.BaseButton;
import com.cafe.view.theme.Theme;

import java.awt.Color;

/**
 * Tombol aksi utama dengan warna brand terakota Warkop Agam.
 */
public class PrimaryButton extends BaseButton {
    public PrimaryButton(String text) {
        super(text, Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.WHITE);
    }
}
