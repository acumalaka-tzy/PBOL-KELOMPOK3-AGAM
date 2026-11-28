package com.cafe.view.component;

import com.cafe.exception.ValidationException;
import com.cafe.view.component.base.BaseField;
import com.cafe.view.theme.Theme;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.SwingConstants;
import java.math.BigDecimal;

/**
 * Input nominal uang Rupiah dengan validasi angka non-negatif dan perataan kanan.
 */
public class RupiahField extends BaseField {
    public RupiahField() {
        this(12);
    }

    public RupiahField(int columns) {
        super(columns);
        setFont(Theme.FONT_MONO);
        setHorizontalAlignment(SwingConstants.RIGHT);
        putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "0");
    }

    public void setAmount(BigDecimal amount) {
        if (amount == null) {
            setText("");
        } else {
            setText(String.valueOf(amount.longValue()));
        }
    }

    /**
     * Mengurai input nominal Rupiah (mengabaikan titik/koma pemisah ribuan atau awalan Rp).
     */
    public BigDecimal parseAmount(String fieldName) throws ValidationException {
        String raw = getTrimmedText()
                .replace("Rp", "")
                .replace("rp", "")
                .replace(".", "")
                .replace(",", "")
                .replace(" ", "");
        if (raw.isEmpty()) {
            throw new ValidationException(fieldName + " wajib diisi.");
        }
        try {
            BigDecimal value = new BigDecimal(raw);
            if (value.compareTo(BigDecimal.ZERO) < 0) {
                throw new ValidationException(fieldName + " tidak boleh negatif.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName + " harus berupa angka yang valid.");
        }
    }

    public BigDecimal parseAmountOrZero() {
        try {
            return parseAmount("Nominal");
        } catch (ValidationException e) {
            return BigDecimal.ZERO;
        }
    }
}
