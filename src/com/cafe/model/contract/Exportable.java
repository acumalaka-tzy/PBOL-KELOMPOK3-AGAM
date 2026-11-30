package com.cafe.model.contract;

/**
 * Kontrak untuk dokumen laporan yang dapat diekspor ke format CSV maupun teks biasa (TXT).
 */
public interface Exportable {
    String toCsv();

    String toPlainText();
}
