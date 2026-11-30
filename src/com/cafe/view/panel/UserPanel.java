package com.cafe.view.panel;

import com.cafe.model.Role;
import com.cafe.model.User;
import com.cafe.view.AppContext;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.component.SearchField;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.component.StatusCellRenderer;
import com.cafe.view.component.base.BasePanel;
import com.cafe.view.theme.Theme;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman pengelolaan akun pengguna Admin dan Kasir (khusus Admin).
 */
public class UserPanel extends BasePanel {
    private final AppContext appContext;
    private final SearchField searchField;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField fullNameField;
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JComboBox<Role> roleCombo;
    private final JCheckBox activeCheck;

    private final PrimaryButton addButton;
    private final PrimaryButton updateButton;
    private final SecondaryButton resetPassButton;

    private List<User> currentList = new ArrayList<>();
    private Integer selectedId = null;

    public UserPanel(AppContext appContext) {
        this.appContext = appContext;

        searchField = new SearchField("Cari nama atau username...", 22);
        searchField.addActionListener(e -> loadTable(searchField.getTrimmedText()));

        PrimaryButton searchBtn = new PrimaryButton("Cari");
        searchBtn.addActionListener(e -> loadTable(searchField.getTrimmedText()));

        SecondaryButton resetBtn = new SecondaryButton("Reset");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadTable(null);
        });

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.PADDING_XS, 0));
        rightActions.setOpaque(false);
        rightActions.add(searchField);
        rightActions.add(searchBtn);
        rightActions.add(resetBtn);

        add(createPageHeader("Kelola Pengguna", "Manajemen akun Admin dan Kasir beserta hak aksesnya.", rightActions),
                BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Lengkap", "Username", "Role", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectFromTable();
            }
        });

        JPanel tableCard = createCardPanel(new BorderLayout());
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel formCard = createCardPanel(new BorderLayout(0, Theme.PADDING_SM));
        formCard.setPreferredSize(new Dimension(340, 0));

        JLabel formTitle = new JLabel("Form Pengguna");
        formTitle.setFont(Theme.FONT_SECTION);
        formTitle.setForeground(Theme.FOREGROUND);
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        fullNameField = new JTextField();
        fullNameField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        usernameField = new JTextField();
        usernameField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        roleCombo = new JComboBox<>(Role.values());
        roleCombo.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        activeCheck = new JCheckBox("Akun Aktif", true);
        activeCheck.setFont(Theme.FONT_BODY);
        activeCheck.setOpaque(false);

        int y = 0;
        y = addRow(fields, gbc, y, "Nama Lengkap *", fullNameField);
        y = addRow(fields, gbc, y, "Username *", usernameField);
        y = addRow(fields, gbc, y, "Password (untuk akun baru) *", passwordField);
        y = addRow(fields, gbc, y, "Role *", roleCombo);

        gbc.gridy = y++;
        gbc.insets = new Insets(4, 0, 8, 0);
        fields.add(activeCheck, gbc);

        gbc.gridy = y;
        gbc.weighty = 1.0;
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        fields.add(spacer, gbc);

        formCard.add(fields, BorderLayout.CENTER);

        JPanel btnGrid = new JPanel(new GridBagLayout());
        btnGrid.setOpaque(false);
        GridBagConstraints bg = new GridBagConstraints();
        bg.fill = GridBagConstraints.HORIZONTAL;
        bg.weightx = 1.0;
        bg.insets = new Insets(3, 3, 3, 3);

        addButton = new PrimaryButton("Tambah");
        addButton.addActionListener(e -> addUser());

        updateButton = new PrimaryButton("Simpan Ubah");
        updateButton.addActionListener(e -> updateUser());

        resetPassButton = new SecondaryButton("Ubah Password");
        resetPassButton.addActionListener(e -> resetPassword());

        SecondaryButton clearButton = new SecondaryButton("Bersihkan");
        clearButton.addActionListener(e -> clearForm());

        bg.gridx = 0;
        bg.gridy = 0;
        btnGrid.add(addButton, bg);
        bg.gridx = 1;
        btnGrid.add(updateButton, bg);
        bg.gridx = 0;
        bg.gridy = 1;
        btnGrid.add(resetPassButton, bg);
        bg.gridx = 1;
        btnGrid.add(clearButton, bg);

        formCard.add(btnGrid, BorderLayout.SOUTH);

        JPanel body = new JPanel(new BorderLayout(Theme.PADDING_MD, 0));
        body.setOpaque(false);
        body.add(tableCard, BorderLayout.CENTER);
        body.add(formCard, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);

        updateButtonState();
    }

    private int addRow(JPanel panel, GridBagConstraints gbc, int y, String text, java.awt.Component comp) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_BODY_BOLD);
        label.setForeground(Theme.FOREGROUND);
        gbc.gridy = y++;
        gbc.insets = new Insets(2, 0, 4, 0);
        panel.add(label, gbc);

        gbc.gridy = y++;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(comp, gbc);
        return y;
    }

    private void loadTable(String keyword) {
        try {
            currentList = appContext.getUserService().searchUsers(keyword);
            tableModel.setRowCount(0);
            for (User u : currentList) {
                tableModel.addRow(new Object[]{
                        u.getId(),
                        u.getFullName(),
                        u.getUsername(),
                        u.getRole().getDisplayName(),
                        u.isActive() ? "Aktif" : "Nonaktif"
                });
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat pengguna: " + ex.getMessage());
        }
    }

    private void selectFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < currentList.size()) {
            User u = currentList.get(row);
            selectedId = u.getId();
            fullNameField.setText(u.getFullName());
            usernameField.setText(u.getUsername());
            passwordField.setText("");
            roleCombo.setSelectedItem(u.getRole());
            activeCheck.setSelected(u.isActive());
            updateButtonState();
        }
    }

    private void addUser() {
        try {
            appContext.getUserService().createUser(
                    fullNameField.getText(),
                    usernameField.getText(),
                    new String(passwordField.getPassword()),
                    (Role) roleCombo.getSelectedItem());
            Theme.showSuccess(this, "Pengguna baru berhasil ditambahkan.");
            clearForm();
            loadTable(searchField.getTrimmedText());
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void updateUser() {
        if (selectedId == null) {
            return;
        }
        try {
            appContext.getUserService().updateUser(
                    selectedId,
                    fullNameField.getText(),
                    usernameField.getText(),
                    (Role) roleCombo.getSelectedItem(),
                    activeCheck.isSelected());
            Theme.showSuccess(this, "Data pengguna berhasil diperbarui.");
            clearForm();
            loadTable(searchField.getTrimmedText());
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void resetPassword() {
        if (selectedId == null) {
            return;
        }
        JPasswordField newPass = new JPasswordField();
        int ok = JOptionPane.showConfirmDialog(
                this, newPass, "Masukkan Password Baru (min. 6 karakter)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok == JOptionPane.OK_OPTION) {
            try {
                appContext.getUserService().changePassword(selectedId, new String(newPass.getPassword()));
                Theme.showSuccess(this, "Password berhasil diperbarui.");
            } catch (Exception ex) {
                Theme.showError(this, ex.getMessage());
            }
        }
    }

    private void clearForm() {
        selectedId = null;
        fullNameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        roleCombo.setSelectedIndex(0);
        activeCheck.setSelected(true);
        table.clearSelection();
        updateButtonState();
    }

    private void updateButtonState() {
        boolean hasSelection = selectedId != null;
        addButton.setEnabled(!hasSelection);
        passwordField.setEnabled(!hasSelection);
        updateButton.setEnabled(hasSelection);
        resetPassButton.setEnabled(hasSelection);
    }

    @Override
    public void refreshData() {
        loadTable(searchField.getTrimmedText());
    }
}
