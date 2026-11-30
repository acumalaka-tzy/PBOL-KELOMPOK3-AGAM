package com.cafe.view.component;

import com.cafe.view.component.base.BaseField;
import com.formdev.flatlaf.FlatClientProperties;

/**
 * Kolom pencarian reusable dengan placeholder teks via FlatLaf.
 */
public class SearchField extends BaseField {
    public SearchField(String placeholder) {
        this(placeholder, 20);
    }

    public SearchField(String placeholder, int columns) {
        super(columns);
        putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
    }
}
