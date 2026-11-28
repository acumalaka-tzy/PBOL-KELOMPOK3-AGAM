package com.cafe.view.dialog;

import com.cafe.model.CafeSetting;
import com.cafe.model.Payment;
import com.cafe.model.Sale;
import com.cafe.model.SaleDetail;
import com.cafe.model.SaleDetailOption;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Dialog pratinjau struk pembayaran tunai dengan fitur cetak dan simpan ke file .txt.
 */
public class ReceiptDialog extends JDialog {
    private final JTextArea receiptArea;
    private final String receiptText;
    private final String saleNumber;

    public ReceiptDialog(Window owner, CafeSetting setting, Sale sale, Payment payment) {
        super(owner, "Struk Pembayaran — " + sale.getSaleNumber(), ModalityType.APPLICATION_MODAL);
        this.saleNumber = sale.getSaleNumber();
        this.receiptText = buildReceiptText(setting, sale, payment);

        setSize(420, 560);
        setMinimumSize(new Dimension(360, 420));
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, Theme.PADDING_SM));
        getContentPane().setBackground(Theme.BACKGROUND);

        receiptArea = new JTextArea(receiptText);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font(Theme.MONO_FAMILY, Font.PLAIN, 13));
        receiptArea.setBackground(Theme.SURFACE);
        receiptArea.setForeground(Theme.FOREGROUND);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JScrollPane scroll = new JScrollPane(receiptArea);
        scroll.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.PADDING_XS, 10));
        footer.setBackground(Theme.SURFACE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        SecondaryButton saveTxtBtn = new SecondaryButton("Simpan .TXT");
        saveTxtBtn.addActionListener(e -> saveAsText());

        PrimaryButton printBtn = new PrimaryButton("Cetak Struk");
        printBtn.addActionListener(e -> printReceipt());

        SecondaryButton closeBtn = new SecondaryButton("Tutup");
        closeBtn.addActionListener(e -> dispose());

        footer.add(saveTxtBtn);
        footer.add(printBtn);
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private String buildReceiptText(CafeSetting setting, Sale sale, Payment payment) {
        StringBuilder sb = new StringBuilder();
        String line = "========================================\n";
        sb.append(line);
        sb.append("         ").append(setting.getCafeName()).append("\n");
        if (setting.getAddress() != null && !setting.getAddress().isBlank()) {
            sb.append("  ").append(setting.getAddress()).append("\n");
        }
        if (setting.getPhone() != null && !setting.getPhone().isBlank()) {
            sb.append("  Telp: ").append(setting.getPhone()).append("\n");
        }
        sb.append(line);
        sb.append("No. Struk : ").append(sale.getSaleNumber()).append("\n");
        sb.append("Tanggal   : ").append(Theme.formatDateTime(sale.getSaleDate())).append("\n");
        sb.append("Kasir     : ").append(sale.getCashierName() != null ? sale.getCashierName() : "-").append("\n");
        sb.append("Layanan   : ").append(sale.getServiceType().getDisplayName());
        if (sale.getTableNumber() != null && !sale.getTableNumber().isBlank()) {
            sb.append(" (Meja ").append(sale.getTableNumber()).append(")");
        }
        sb.append("\n");
        sb.append("----------------------------------------\n");

        for (SaleDetail d : sale.getDetails()) {
            sb.append(d.getProductNameSnapshot()).append("\n");
            if (d.getSelectedOptions() != null && !d.getSelectedOptions().isEmpty()) {
                StringBuilder opts = new StringBuilder("  + ");
                for (int i = 0; i < d.getSelectedOptions().size(); i++) {
                    SaleDetailOption opt = d.getSelectedOptions().get(i);
                    if (i > 0) {
                        opts.append(", ");
                    }
                    opts.append(opt.getOptionNameSnapshot());
                }
                sb.append(opts).append("\n");
            }
            sb.append(String.format("  %dx %s = %s%n",
                    d.getQuantity(),
                    Theme.formatRupiah(d.getUnitPriceSnapshot()),
                    Theme.formatRupiah(d.getSubtotal())));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("TOTAL     : %s%n", Theme.formatRupiah(sale.getTotalAmount())));
        if (payment != null) {
            sb.append(String.format("TUNAI     : %s%n", Theme.formatRupiah(payment.getAmountPaid())));
            sb.append(String.format("KEMBALIAN : %s%n", Theme.formatRupiah(payment.getChangeAmount())));
        }
        sb.append(line);
        if (setting.getReceiptFooter() != null && !setting.getReceiptFooter().isBlank()) {
            sb.append(setting.getReceiptFooter()).append("\n");
        }
        return sb.toString();
    }

    private void printReceipt() {
        try {
            receiptArea.print();
        } catch (Exception ex) {
            Theme.showError(this, "Gagal mencetak struk: " + ex.getMessage());
        }
    }

    private void saveAsText() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("struk-" + saleNumber + ".txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Files.writeString(chooser.getSelectedFile().toPath(), receiptText, StandardCharsets.UTF_8);
                Theme.showSuccess(this, "Struk berhasil disimpan.");
            } catch (Exception ex) {
                Theme.showError(this, "Gagal menyimpan struk: " + ex.getMessage());
            }
        }
    }
}
