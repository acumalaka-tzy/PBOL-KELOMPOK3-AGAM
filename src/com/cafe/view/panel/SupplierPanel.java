package com.cafe.view.panel;

import com.cafe.model.master.Supplier;
import com.cafe.view.AppContext;
import com.cafe.view.component.DangerButton;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.component.SearchField;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.component.base.BasePanel;
import com.cafe.view.theme.Theme;

import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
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
 * Halaman CRUD Data Master Supplier.
 */
public class SupplierPanel extends BasePanel {
    private final AppContext appContext;
    private final SearchField searchField;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField nameField;
    private final JTextField phoneField;
    private final JTextField addressField;
    private final PrimaryButton addButton;
    private final PrimaryButton updateButton;
    private final DangerButton deleteButton;

    private List<Supplier> currentList = new ArrayList<>();
    private Integer selectedId = null;

    public SupplierPanel(AppContext appContext) {
        this.appContext = appContext;

        searchField = new SearchField("Cari nama, telepon, atau alamat...", 22);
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

        add(createPageHeader("Kelola Supplier", "Data pemasok bahan dan stok produk Warkop Agam.", rightActions),
                BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Supplier", "No. Telepon", "Alamat"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(60);

        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem deleteItem = new JMenuItem("Hapus Supplier");
        deleteItem.addActionListener(e -> {
            selectFromTable();
            deleteSupplier();
        });
        popupMenu.add(deleteItem);
        table.setComponentPopupMenu(popupMenu);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectFromTable();
            }
        });

        JPanel tableCard = createCardPanel(new BorderLayout());
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel formCard = createCardPanel(new BorderLayout(0, Theme.PADDING_SM));
        formCard.setPreferredSize(new Dimension(330, 0));

        JLabel formTitle = new JLabel("Form Supplier");
        formTitle.setFont(Theme.FONT_SECTION);
        formTitle.setForeground(Theme.FOREGROUND);
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        nameField = new JTextField();
        nameField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        phoneField = new JTextField();
        phoneField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        addressField = new JTextField();
        addressField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));

        int y = 0;
        y = addRow(fields, gbc, y, "Nama Supplier *", nameField);
        y = addRow(fields, gbc, y, "No. Telepon *", phoneField);
        y = addRow(fields, gbc, y, "Alamat *", addressField);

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
        addButton.addActionListener(e -> addSupplier());

        updateButton = new PrimaryButton("Simpan Ubah");
        updateButton.addActionListener(e -> updateSupplier());

        deleteButton = new DangerButton("Hapus");
        deleteButton.addActionListener(e -> deleteSupplier());

        SecondaryButton clearButton = new SecondaryButton("Bersihkan");
        clearButton.addActionListener(e -> clearForm());

        bg.gridx = 0;
        bg.gridy = 0;
        btnGrid.add(addButton, bg);
        bg.gridx = 1;
        btnGrid.add(updateButton, bg);
        bg.gridx = 0;
        bg.gridy = 1;
        btnGrid.add(deleteButton, bg);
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

    private int addRow(JPanel panel, GridBagConstraints gbc, int y, String text, JTextField field) {
        JLabel label = new JLabel(text);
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

    private void loadTable(String keyword) {
        try {
            currentList = appContext.getSupplierService().searchSuppliers(keyword);
            tableModel.setRowCount(0);
            for (Supplier s : currentList) {
                tableModel.addRow(new Object[]{
                        s.getId(),
                        s.getName(),
                        s.getPhone(),
                        s.getAddress()
                });
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat supplier: " + ex.getMessage());
        }
    }

    private void selectFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < currentList.size()) {
            Supplier s = currentList.get(row);
            selectedId = s.getId();
            nameField.setText(s.getName());
            phoneField.setText(s.getPhone());
            addressField.setText(s.getAddress());
            updateButtonState();
        }
    }

    private void addSupplier() {
        try {
            appContext.getSupplierService().createSupplier(
                    nameField.getText(), phoneField.getText(), addressField.getText());
            Theme.showSuccess(this, "Supplier berhasil ditambahkan.");
            clearForm();
            loadTable(searchField.getTrimmedText());
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void updateSupplier() {
        if (selectedId == null) {
            return;
        }
        try {
            appContext.getSupplierService().updateSupplier(
                    selectedId, nameField.getText(), phoneField.getText(), addressField.getText());
            Theme.showSuccess(this, "Supplier berhasil diperbarui.");
            clearForm();
            loadTable(searchField.getTrimmedText());
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void deleteSupplier() {
        if (selectedId == null) {
            return;
        }
        if (!Theme.confirm(this, "Hapus supplier '" + nameField.getText().trim() + "'?")) {
            return;
        }
        try {
            appContext.getSupplierService().deleteSupplier(selectedId);
            Theme.showSuccess(this, "Supplier berhasil dihapus.");
            clearForm();
            loadTable(searchField.getTrimmedText());
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void clearForm() {
        selectedId = null;
        nameField.setText("");
        phoneField.setText("");
        addressField.setText("");
        table.clearSelection();
        updateButtonState();
    }

    private void updateButtonState() {
        boolean hasSelection = selectedId != null;
        addButton.setEnabled(!hasSelection);
        updateButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
    }

    @Override
    public void refreshData() {
        loadTable(searchField.getTrimmedText());
    }
}
