package com.cafe.model.contract;

/**
 * Kontrak untuk objek yang dapat diformat menjadi dokumen teks siap cetak (misalnya struk transaksi).
 */
public interface Printable {
    String formatForPrint();
}
