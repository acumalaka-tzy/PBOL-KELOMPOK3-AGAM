package com.cafe.view.panel;

import com.cafe.model.master.Category;
import com.cafe.view.AppContext;
import com.cafe.view.component.DangerButton;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.component.SearchField;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.component.base.BasePanel;
import com.cafe.view.theme.Theme;

import javax.swing.BorderFactory;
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
 * Halaman CRUD Data Master Kategori Produk.
 */
public class CategoryPanel extends BasePanel {
    private final AppContext appContext;
    private final SearchField searchField;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField nameField;
    private final JTextField descField;
    private final PrimaryButton addButton;
    private final PrimaryButton updateButton;
    private final DangerButton deleteButton;

    private List<Category> currentList = new ArrayList<>();
    private Integer selectedId = null;

    public CategoryPanel(AppContext appContext) {
        this.appContext = appContext;

        // Header + Search
        searchField = new SearchField("Cari nama atau deskripsi kategori...", 22);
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

        add(createPageHeader("Kelola Kategori Menu", "Tambah, ubah, cari, dan hapus kategori produk.", rightActions),
                BorderLayout.NORTH);

        // Tabel utama
        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Kategori", "Deskripsi", "Dibuat"}, 0) {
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
        JMenuItem editItem = new JMenuItem("Pilih untuk Ubah");
        editItem.addActionListener(e -> selectFromTable());
        JMenuItem deleteItem = new JMenuItem("Hapus Kategori");
        deleteItem.addActionListener(e -> {
            selectFromTable();
            deleteCategory();
        });
        popupMenu.add(editItem);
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

        // Form input kanan
        JPanel formCard = createCardPanel(new BorderLayout(0, Theme.PADDING_SM));
        formCard.setPreferredSize(new Dimension(330, 0));

        JLabel formTitle = new JLabel("Form Kategori");
        formTitle.setFont(Theme.FONT_SECTION);
        formTitle.setForeground(Theme.FOREGROUND);
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridy = 0;
        gbc.insets = new Insets(4, 0, 4, 0);
        fields.add(createFieldLabel("Nama Kategori *"), gbc);

        nameField = new JTextField();
        nameField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        fields.add(nameField, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        fields.add(createFieldLabel("Deskripsi"), gbc);

        descField = new JTextField();
        descField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        fields.add(descField, gbc);

        gbc.gridy = 4;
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
        addButton.addActionListener(e -> addCategory());

        updateButton = new PrimaryButton("Simpan Ubah");
        updateButton.addActionListener(e -> updateCategory());

        deleteButton = new DangerButton("Hapus");
        deleteButton.addActionListener(e -> deleteCategory());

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

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT_BODY_BOLD);
        label.setForeground(Theme.FOREGROUND);
        label.setBorder(BorderFactory.createEmptyBorder());
        return label;
    }

    private void loadTable(String keyword) {
        try {
            currentList = appContext.getCategoryService().searchCategories(keyword);
            tableModel.setRowCount(0);
            for (Category c : currentList) {
                tableModel.addRow(new Object[]{
                        c.getId(),
                        c.getName(),
                        c.getDescription() != null ? c.getDescription() : "",
                        Theme.formatDateTime(c.getCreatedAt())
                });
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat kategori: " + ex.getMessage());
        }
    }

    private void selectFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < currentList.size()) {
            Category c = currentList.get(row);
            selectedId = c.getId();
            nameField.setText(c.getName());
            descField.setText(c.getDescription() != null ? c.getDescription() : "");
            updateButtonState();
        }
    }

    private void addCategory() {
        try {
            appContext.getCategoryService().createCategory(nameField.getText(), descField.getText());
            Theme.showSuccess(this, "Kategori berhasil ditambahkan.");
            clearForm();
            loadTable(searchField.getTrimmedText());
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void updateCategory() {
        if (selectedId == null) {
            return;
        }
        try {
            appContext.getCategoryService().updateCategory(selectedId, nameField.getText(), descField.getText());
            Theme.showSuccess(this, "Kategori berhasil diperbarui.");
            clearForm();
            loadTable(searchField.getTrimmedText());
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void deleteCategory() {
        if (selectedId == null) {
            return;
        }
        if (!Theme.confirm(this, "Hapus kategori '" + nameField.getText().trim() + "'?")) {
            return;
        }
        try {
            appContext.getCategoryService().deleteCategory(selectedId);
            Theme.showSuccess(this, "Kategori berhasil dihapus.");
            clearForm();
            loadTable(searchField.getTrimmedText());
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void clearForm() {
        selectedId = null;
        nameField.setText("");
        descField.setText("");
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
