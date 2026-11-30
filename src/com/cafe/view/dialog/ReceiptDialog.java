package com.cafe.view.dialog;

import com.cafe.model.master.CafeSetting;
import com.cafe.model.transaction.Payment;
import com.cafe.model.transaction.Receipt;
import com.cafe.model.transaction.Sale;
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
        this(owner, new Receipt(setting, sale, payment));
    }

    public ReceiptDialog(Window owner, Receipt receipt) {
        super(owner, "Struk Pembayaran — " + receipt.getSaleNumber(), ModalityType.APPLICATION_MODAL);
        this.saleNumber = receipt.getSaleNumber();
        this.receiptText = receipt.formatForPrint();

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
