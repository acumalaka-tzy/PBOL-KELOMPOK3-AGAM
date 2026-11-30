package com.cafe.view.dialog;

import com.cafe.model.CafeSetting;
import com.cafe.view.AppContext;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

/**
 * Dialog pengaturan identitas kafe dan footer struk transaksi (khusus Admin).
 */
public class CafeSettingDialog extends JDialog {
    private final AppContext appContext;
    private final JTextField cafeNameField;
    private final JTextField addressField;
    private final JTextField phoneField;
    private final JTextField footerField;

    public CafeSettingDialog(Window owner, AppContext appContext) {
        super(owner, "Pengaturan Kafe & Struk", ModalityType.APPLICATION_MODAL);
        this.appContext = appContext;

        setSize(460, 380);
        setMinimumSize(new Dimension(400, 340));
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, Theme.PADDING_SM));
        getContentPane().setBackground(Theme.BACKGROUND);

        CafeSetting current = appContext.getCafeSetting();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.SURFACE);
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        cafeNameField = createField(current.getCafeName());
        addressField = createField(current.getAddress());
        phoneField = createField(current.getPhone());
        footerField = createField(current.getReceiptFooter());

        int y = 0;
        y = addRow(form, gbc, y, "Nama Kafe *", cafeNameField);
        y = addRow(form, gbc, y, "Alamat *", addressField);
        y = addRow(form, gbc, y, "No. Telepon *", phoneField);
        addRow(form, gbc, y, "Catatan Footer Struk", footerField);

        add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.PADDING_XS, 10));
        footer.setBackground(Theme.SURFACE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        SecondaryButton cancelBtn = new SecondaryButton("Batal");
        cancelBtn.addActionListener(e -> dispose());
        PrimaryButton saveBtn = new PrimaryButton("Simpan Pengaturan");
        saveBtn.addActionListener(e -> saveSettings());

        footer.add(cancelBtn);
        footer.add(saveBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private JTextField createField(String text) {
        JTextField f = new JTextField(text != null ? text : "");
        f.setFont(Theme.FONT_BODY);
        f.setPreferredSize(new Dimension(240, Theme.CONTROL_HEIGHT));
        return f;
    }

    private int addRow(JPanel panel, GridBagConstraints gbc, int y, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_BODY_BOLD);
        label.setForeground(Theme.FOREGROUND);
        gbc.gridy = y++;
        gbc.insets = new Insets(2, 0, 4, 0);
        panel.add(label, gbc);

        gbc.gridy = y++;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(field, gbc);
        return y;
    }

    private void saveSettings() {
        try {
            appContext.saveCafeSetting(
                    cafeNameField.getText(),
                    addressField.getText(),
                    phoneField.getText(),
                    footerField.getText());
            Theme.showSuccess(this, "Pengaturan kafe & struk berhasil disimpan.");
            dispose();
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }
}
