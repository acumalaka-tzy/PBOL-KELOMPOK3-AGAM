package com.cafe.view.panel;

import com.cafe.model.Category;
import com.cafe.model.Product;
import com.cafe.view.AppContext;
import com.cafe.view.component.DangerButton;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.component.RupiahField;
import com.cafe.view.component.SearchField;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.component.StatusCellRenderer;
import com.cafe.view.component.base.BasePanel;
import com.cafe.view.theme.Theme;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman CRUD Data Master Produk dan Katalog Menu Warkop Agam.
 */
public class ProductPanel extends BasePanel {
    private final AppContext appContext;

    private final SearchField searchField;
    private final JComboBox<CategoryItem> filterCategoryCombo;
    private final JComboBox<String> filterAvailCombo;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JComboBox<CategoryItem> categoryCombo;
    private final JTextField nameField;
    private final JTextField descField;
    private final RupiahField priceField;
    private final JSpinner stockSpinner;
    private final JSpinner minStockSpinner;
    private final JCheckBox availableCheck;

    private final PrimaryButton addButton;
    private final PrimaryButton updateButton;
    private final DangerButton deleteButton;

    private List<Product> currentList = new ArrayList<>();
    private Integer selectedId = null;

    public ProductPanel(AppContext appContext) {
        this.appContext = appContext;

        searchField = new SearchField("Cari nama menu...", 16);
        searchField.addActionListener(e -> loadProducts());

        filterCategoryCombo = new JComboBox<>();
        filterCategoryCombo.setPreferredSize(new Dimension(170, Theme.CONTROL_HEIGHT));
        filterCategoryCombo.addActionListener(e -> loadProducts());

        filterAvailCombo = new JComboBox<>(new String[]{"Semua Status", "Tersedia", "Tidak Tersedia"});
        filterAvailCombo.setPreferredSize(new Dimension(135, Theme.CONTROL_HEIGHT));
        filterAvailCombo.addActionListener(e -> loadProducts());

        PrimaryButton searchBtn = new PrimaryButton("Cari");
        searchBtn.addActionListener(e -> loadProducts());

        SecondaryButton resetBtn = new SecondaryButton("Reset");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            if (filterCategoryCombo.getItemCount() > 0) {
                filterCategoryCombo.setSelectedIndex(0);
            }
            filterAvailCombo.setSelectedIndex(0);
            loadProducts();
        });

        JPanel filterBar = createCardPanel(new FlowLayout(FlowLayout.LEFT, Theme.PADDING_XS, 2));
        filterBar.add(searchField);
        filterBar.add(filterCategoryCombo);
        filterBar.add(filterAvailCombo);
        filterBar.add(searchBtn);
        filterBar.add(resetBtn);

        add(createPageHeader("Kelola Produk & Menu", "Manajemen harga, stok awal, dan ketersediaan menu.", null),
                BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Nama Menu", "Kategori", "Harga", "Stok", "Min", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(4).setMaxWidth(70);
        table.getColumnModel().getColumn(5).setMaxWidth(60);
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());

        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem toggleItem = new JMenuItem("Ubah Status Ketersediaan");
        toggleItem.addActionListener(e -> toggleAvailability());
        JMenuItem deleteItem = new JMenuItem("Hapus Produk");
        deleteItem.addActionListener(e -> {
            selectFromTable();
            deleteProduct();
        });
        popupMenu.add(toggleItem);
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

        // Form produk kanan
        JPanel formCard = createCardPanel(new BorderLayout(0, Theme.PADDING_SM));
        formCard.setPreferredSize(new Dimension(350, 0));

        JLabel formTitle = new JLabel("Form Produk");
        formTitle.setFont(Theme.FONT_SECTION);
        formTitle.setForeground(Theme.FOREGROUND);
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        categoryCombo = new JComboBox<>();
        categoryCombo.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        nameField = new JTextField();
        nameField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        descField = new JTextField();
        descField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        priceField = new RupiahField();
        stockSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
        stockSpinner.setPreferredSize(new Dimension(100, Theme.CONTROL_HEIGHT));
        minStockSpinner = new JSpinner(new SpinnerNumberModel(5, 0, 10000, 1));
        minStockSpinner.setPreferredSize(new Dimension(100, Theme.CONTROL_HEIGHT));
        availableCheck = new JCheckBox("Tersedia untuk dijual", true);
        availableCheck.setFont(Theme.FONT_BODY);
        availableCheck.setOpaque(false);

        int y = 0;
        y = addFormRow(fields, gbc, y, "Kategori *", categoryCombo);
        y = addFormRow(fields, gbc, y, "Nama Produk *", nameField);
        y = addFormRow(fields, gbc, y, "Harga Jual (Rp) *", priceField);

        // Stok dan Min Stok sejajar
        JPanel stockRow = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.PADDING_SM, 0));
        stockRow.setOpaque(false);
        stockRow.add(createSmallGroup("Stok", stockSpinner));
        stockRow.add(createSmallGroup("Min Stok", minStockSpinner));
        gbc.gridy = y++;
        gbc.insets = new Insets(2, 0, 10, 0);
        fields.add(stockRow, gbc);

        y = addFormRow(fields, gbc, y, "Deskripsi", descField);

        gbc.gridy = y++;
        gbc.insets = new Insets(4, 0, 8, 0);
        fields.add(availableCheck, gbc);

        gbc.gridy = y;
        gbc.weighty = 1.0;
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        fields.add(spacer, gbc);

        formCard.add(new JScrollPane(fields), BorderLayout.CENTER);

        JPanel btnGrid = new JPanel(new GridBagLayout());
        btnGrid.setOpaque(false);
        GridBagConstraints bg = new GridBagConstraints();
        bg.fill = GridBagConstraints.HORIZONTAL;
        bg.weightx = 1.0;
        bg.insets = new Insets(3, 3, 3, 3);

        addButton = new PrimaryButton("Tambah");
        addButton.addActionListener(e -> addProduct());

        updateButton = new PrimaryButton("Simpan Ubah");
        updateButton.addActionListener(e -> updateProduct());

        deleteButton = new DangerButton("Hapus");
        deleteButton.addActionListener(e -> deleteProduct());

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

        JPanel centerArea = new JPanel(new BorderLayout(0, Theme.PADDING_SM));
        centerArea.setOpaque(false);
        centerArea.add(filterBar, BorderLayout.NORTH);

        JPanel splitBody = new JPanel(new BorderLayout(Theme.PADDING_MD, 0));
        splitBody.setOpaque(false);
        splitBody.add(tableCard, BorderLayout.CENTER);
        splitBody.add(formCard, BorderLayout.EAST);
        centerArea.add(splitBody, BorderLayout.CENTER);
        add(centerArea, BorderLayout.CENTER);

        updateButtonState();
    }

    private int addFormRow(JPanel panel, GridBagConstraints gbc, int y, String labelText, java.awt.Component comp) {
        JLabel label = new JLabel(labelText);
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

    private JPanel createSmallGroup(String labelText, java.awt.Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(Theme.FONT_BODY_BOLD);
        lbl.setForeground(Theme.FOREGROUND);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void loadCategories() {
        try {
            List<Category> categories = appContext.getCategoryService().getAllCategories();
            filterCategoryCombo.removeAllItems();
            filterCategoryCombo.addItem(new CategoryItem(null, "Semua Kategori"));

            categoryCombo.removeAllItems();
            for (Category c : categories) {
                CategoryItem item = new CategoryItem(c.getId(), c.getName());
                filterCategoryCombo.addItem(item);
                categoryCombo.addItem(item);
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat daftar kategori: " + ex.getMessage());
        }
    }

    private void loadProducts() {
        try {
            String keyword = searchField.getTrimmedText();
            CategoryItem selectedCat = (CategoryItem) filterCategoryCombo.getSelectedItem();
            Integer catId = selectedCat != null ? selectedCat.id : null;

            Boolean onlyAvail = null;
            int availIdx = filterAvailCombo.getSelectedIndex();
            if (availIdx == 1) {
                onlyAvail = Boolean.TRUE;
            } else if (availIdx == 2) {
                onlyAvail = Boolean.FALSE;
            }

            currentList = appContext.getProductService().searchProducts(keyword, catId, onlyAvail);
            tableModel.setRowCount(0);
            for (Product p : currentList) {
                String status = !p.isAvailable()
                        ? "Nonaktif"
                        : (p.isLowStock() ? "Menipis" : "Tersedia");
                tableModel.addRow(new Object[]{
                        p.getId(),
                        p.getName(),
                        p.getCategoryName() != null ? p.getCategoryName() : "-",
                        Theme.formatRupiah(p.getPrice()),
                        p.getStock(),
                        p.getMinStock(),
                        status
                });
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat produk: " + ex.getMessage());
        }
    }

    private void selectFromTable() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < currentList.size()) {
            Product p = currentList.get(row);
            selectedId = p.getId();
            for (int i = 0; i < categoryCombo.getItemCount(); i++) {
                CategoryItem item = categoryCombo.getItemAt(i);
                if (item.id != null && item.id == p.getCategoryId()) {
                    categoryCombo.setSelectedIndex(i);
                    break;
                }
            }
            nameField.setText(p.getName());
            descField.setText(p.getDescription() != null ? p.getDescription() : "");
            priceField.setAmount(p.getPrice());
            stockSpinner.setValue(p.getStock());
            minStockSpinner.setValue(p.getMinStock());
            availableCheck.setSelected(p.isAvailable());
            updateButtonState();
        }
    }

    private void addProduct() {
        CategoryItem cat = (CategoryItem) categoryCombo.getSelectedItem();
        if (cat == null || cat.id == null) {
            Theme.showWarning(this, "Pilih kategori produk terlebih dahulu.");
            return;
        }
        try {
            BigDecimal price = priceField.parseAmount("Harga jual");
            int stock = (Integer) stockSpinner.getValue();
            int minStock = (Integer) minStockSpinner.getValue();
            appContext.getProductService().createProduct(
                    cat.id, nameField.getText(), descField.getText(), price,
                    stock, minStock, availableCheck.isSelected());
            Theme.showSuccess(this, "Produk berhasil ditambahkan.");
            clearForm();
            loadProducts();
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void updateProduct() {
        if (selectedId == null) {
            return;
        }
        CategoryItem cat = (CategoryItem) categoryCombo.getSelectedItem();
        if (cat == null || cat.id == null) {
            Theme.showWarning(this, "Pilih kategori produk terlebih dahulu.");
            return;
        }
        try {
            BigDecimal price = priceField.parseAmount("Harga jual");
            int stock = (Integer) stockSpinner.getValue();
            int minStock = (Integer) minStockSpinner.getValue();
            appContext.getProductService().updateProduct(
                    selectedId, cat.id, nameField.getText(), descField.getText(), price,
                    stock, minStock, availableCheck.isSelected());
            Theme.showSuccess(this, "Produk berhasil diperbarui.");
            clearForm();
            loadProducts();
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void deleteProduct() {
        if (selectedId == null) {
            return;
        }
        if (!Theme.confirm(this, "Hapus produk '" + nameField.getText().trim() + "'?")) {
            return;
        }
        try {
            appContext.getProductService().deleteProduct(selectedId);
            Theme.showSuccess(this, "Produk berhasil dihapus.");
            clearForm();
            loadProducts();
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void toggleAvailability() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            return;
        }
        Product p = currentList.get(row);
        try {
            appContext.getProductService().setProductAvailability(p.getId(), !p.isAvailable());
            loadProducts();
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void clearForm() {
        selectedId = null;
        nameField.setText("");
        descField.setText("");
        priceField.setText("");
        stockSpinner.setValue(0);
        minStockSpinner.setValue(5);
        availableCheck.setSelected(true);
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
        loadCategories();
        loadProducts();
    }

    private static final class CategoryItem {
        final Integer id;
        final String name;

        CategoryItem(Integer id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
