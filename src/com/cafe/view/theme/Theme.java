package com.cafe.view.theme;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Sistem desain visual Warkop Agam Medan (warna, tipografi, spacing, formatter, dan setup FlatLaf).
 * Mengacu pada palet brand website referensi: hangat, modern, minimalis, dan kontras jelas.
 */
public final class Theme {
    // Palet warna brand Warkop Agam
    public static final Color BACKGROUND = new Color(0xFA, 0xF7, 0xF2);        // #FAF7F2
    public static final Color SECONDARY_BG = new Color(0xF1, 0xEA, 0xE0);      // #F1EAE0
    public static final Color SURFACE = Color.WHITE;                           // #FFFFFF
    public static final Color FOREGROUND = new Color(0x1F, 0x18, 0x14);        // #1F1814
    public static final Color MUTED_FOREGROUND = new Color(0x68, 0x5B, 0x52);  // #685B52
    public static final Color BORDER = new Color(0xE2, 0xD9, 0xCD);            // #E2D9CD
    public static final Color PRIMARY = new Color(0xA6, 0x3E, 0x26);           // #A63E26
    public static final Color PRIMARY_HOVER = new Color(0x8B, 0x31, 0x1C);     // #8B311C
    public static final Color BRAND_DARK = new Color(0x1A, 0x12, 0x0E);        // #1A120E
    public static final Color BRAND_DARK_BORDER = new Color(0x3B, 0x2B, 0x23); // #3B2B23

    // Warna status konsisten
    public static final Color SUCCESS = new Color(0x2F, 0x6F, 0x49);           // #2F6F49
    public static final Color SUCCESS_BG = new Color(0xE8, 0xF4, 0xEC);
    public static final Color WARNING = new Color(0xB9, 0x7D, 0x29);           // #B97D29
    public static final Color WARNING_BG = new Color(0xFD, 0xF3, 0xE3);
    public static final Color ERROR = new Color(0xB6, 0x3A, 0x34);             // #B63A34
    public static final Color ERROR_BG = new Color(0xFB, 0xEB, 0xEA);

    // Tipografi (minimal 12 pt sesuai standar keterbacaan)
    public static final String FONT_FAMILY = "Segoe UI";
    public static final String MONO_FAMILY = "Consolas";

    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_MONO = new Font(MONO_FAMILY, Font.BOLD, 13);
    public static final Font FONT_METRIC = new Font(FONT_FAMILY, Font.BOLD, 24);

    // Spacing dan radius
    public static final int PADDING_XS = 6;
    public static final int PADDING_SM = 10;
    public static final int PADDING_MD = 16;
    public static final int PADDING_LG = 24;
    public static final int RADIUS_SM = 6;
    public static final int RADIUS_MD = 10;
    public static final int CONTROL_HEIGHT = 36;

    private static final Locale ID_LOCALE = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy", ID_LOCALE);
    private static final DateTimeFormatter DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", ID_LOCALE);

    private Theme() {
    }

    /**
     * Menginisialisasi FlatLaf Light dengan token warna dan ukuran komponen Warkop Agam.
     */
    public static void setup() {
        FlatLightLaf.setup();

        UIManager.put("defaultFont", FONT_BODY);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", FOREGROUND);

        UIManager.put("Component.arc", RADIUS_SM);
        UIManager.put("Button.arc", RADIUS_SM);
        UIManager.put("TextComponent.arc", RADIUS_SM);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusColor", PRIMARY);
        UIManager.put("Component.borderColor", BORDER);

        UIManager.put("Button.background", SECONDARY_BG);
        UIManager.put("Button.foreground", FOREGROUND);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("TextArea.background", SURFACE);

        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.foreground", FOREGROUND);
        UIManager.put("Table.alternateRowColor", new Color(0xFC, 0xFA, 0xF7));
        UIManager.put("Table.selectionBackground", new Color(0xF6, 0xE3, 0xDE));
        UIManager.put("Table.selectionForeground", FOREGROUND);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("TableHeader.background", SECONDARY_BG);
        UIManager.put("TableHeader.foreground", FOREGROUND);
        UIManager.put("TableHeader.font", FONT_BODY_BOLD);

        UIManager.put("TabbedPane.selectedBackground", SURFACE);
        UIManager.put("TabbedPane.underlineColor", PRIMARY);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
    }

    public static String formatRupiah(BigDecimal amount) {
        BigDecimal safe = amount != null ? amount : BigDecimal.ZERO;
        NumberFormat nf = NumberFormat.getIntegerInstance(ID_LOCALE);
        return "Rp" + nf.format(safe.longValue());
    }

    public static String formatRupiah(long amount) {
        return formatRupiah(BigDecimal.valueOf(amount));
    }

    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : "-";
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATETIME_FORMATTER) : "-";
    }

    /**
     * Menerapkan gaya tabel yang konsisten, rapi, dan mudah dibaca.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(34);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setFont(FONT_BODY_BOLD);
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
            header.setReorderingAllowed(false);
        }

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        table.setDefaultRenderer(Object.class, cellRenderer);
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        int result = JOptionPane.showConfirmDialog(
                parent, message, "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }
}
