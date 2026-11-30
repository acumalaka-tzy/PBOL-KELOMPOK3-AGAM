package com.cafe.view.panel;

import com.cafe.model.master.Product;
import com.cafe.model.transaction.StockMovement;
import com.cafe.view.AppContext;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.component.base.BasePanel;
import com.cafe.view.theme.Theme;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman Manajemen Stok untuk memantau stok minimum, melakukan penyesuaian stok,
 * dan melihat riwayat pergerakan stok (stock_movements).
 */
public class StockPanel extends BasePanel {
    private final AppContext appContext;

    private final DefaultTableModel stockModel;
    private final JTable stockTable;

    private final JLabel selectedProductLabel;
    private final JSpinner deltaSpinner;
    private final JTextField notesField;

    private final JComboBox<String> typeFilterCombo;
    private final DefaultTableModel movementModel;

    private List<Product> products = new ArrayList<>();
    private Integer selectedProductId = null;

    public StockPanel(AppContext appContext) {
        this.appContext = appContext;

        SecondaryButton refreshBtn = new SecondaryButton("Segarkan");
        refreshBtn.addActionListener(e -> refreshData());
        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightActions.setOpaque(false);
        rightActions.add(refreshBtn);

        add(createPageHeader("Manajemen & Riwayat Stok",
                "Pantau stok menipis, catat penyesuaian stok, dan lacak mutasi persediaan.", rightActions),
                BorderLayout.NORTH);

        // Atas: Daftar stok + form penyesuaian
        JPanel topPanel = new JPanel(new BorderLayout(Theme.PADDING_MD, 0));
        topPanel.setOpaque(false);

        JPanel stockCard = createCardPanel(new BorderLayout(0, Theme.PADDING_XS));
        JLabel stockTitle = new JLabel("Daftar Stok Produk");
        stockTitle.setFont(Theme.FONT_SECTION);
        stockCard.add(stockTitle, BorderLayout.NORTH);

        stockModel = new DefaultTableModel(new String[]{"ID", "Produk", "Kategori", "Stok", "Min Stok", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        stockTable = new JTable(stockModel);
        Theme.styleTable(stockTable);
        stockTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        stockTable.getColumnModel().getColumn(0).setMaxWidth(55);
        stockTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectProduct();
            }
        });
        stockCard.add(new JScrollPane(stockTable), BorderLayout.CENTER);
        topPanel.add(stockCard, BorderLayout.CENTER);

        JPanel adjustCard = createCardPanel(new BorderLayout(0, Theme.PADDING_SM));
        adjustCard.setPreferredSize(new Dimension(330, 0));
        JLabel adjTitle = new JLabel("Penyesuaian Stok");
        adjTitle.setFont(Theme.FONT_SECTION);
        adjustCard.add(adjTitle, BorderLayout.NORTH);

        JPanel adjForm = new JPanel(new GridBagLayout());
        adjForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        selectedProductLabel = new JLabel("Pilih produk dari tabel");
        selectedProductLabel.setFont(Theme.FONT_BODY_BOLD);
        selectedProductLabel.setForeground(Theme.PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(4, 0, 10, 0);
        adjForm.add(selectedProductLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 4, 0);
        adjForm.add(new JLabel("Perubahan (+/-)"), gbc);

        deltaSpinner = new JSpinner(new SpinnerNumberModel(0, -10000, 10000, 1));
        deltaSpinner.setPreferredSize(new Dimension(120, Theme.CONTROL_HEIGHT));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 10, 0);
        adjForm.add(deltaSpinner, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 4, 0);
        adjForm.add(new JLabel("Alasan Penyesuaian *"), gbc);

        notesField = new JTextField();
        notesField.setPreferredSize(new Dimension(200, Theme.CONTROL_HEIGHT));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 12, 0);
        adjForm.add(notesField, gbc);

        PrimaryButton applyBtn = new PrimaryButton("Simpan Penyesuaian");
        applyBtn.addActionListener(e -> applyAdjustment());
        gbc.gridy = 5;
        adjForm.add(applyBtn, gbc);

        adjustCard.add(adjForm, BorderLayout.CENTER);
        topPanel.add(adjustCard, BorderLayout.EAST);

        // Bawah: Riwayat pergerakan stok
        JPanel bottomCard = createCardPanel(new BorderLayout(0, Theme.PADDING_XS));
        JPanel movHeader = new JPanel(new BorderLayout());
        movHeader.setOpaque(false);
        JLabel movTitle = new JLabel("Riwayat Pergerakan Stok");
        movTitle.setFont(Theme.FONT_SECTION);
        movHeader.add(movTitle, BorderLayout.WEST);

        typeFilterCombo = new JComboBox<>(new String[]{"Semua Tipe", "IN", "OUT", "ADJUSTMENT"});
        typeFilterCombo.setPreferredSize(new Dimension(150, Theme.CONTROL_HEIGHT));
        typeFilterCombo.addActionListener(e -> loadMovements());
        movHeader.add(typeFilterCombo, BorderLayout.EAST);
        bottomCard.add(movHeader, BorderLayout.NORTH);

        movementModel = new DefaultTableModel(
                new String[]{"Waktu", "Produk", "Tipe", "Qty", "Referensi", "Petugas", "Catatan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable movementTable = new JTable(movementModel);
        Theme.styleTable(movementTable);
        Theme.enableHorizontalScroll(movementTable, 140, 170, 90, 55, 100, 145, 340);
        movementTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = movementTable.getSelectedRow();
                    if (row >= 0) {
                        String detail = "Waktu     : " + movementModel.getValueAt(row, 0) + "\n"
                                + "Produk    : " + movementModel.getValueAt(row, 1) + "\n"
                                + "Tipe      : " + movementModel.getValueAt(row, 2) + "\n"
                                + "Qty       : " + movementModel.getValueAt(row, 3) + "\n"
                                + "Referensi : " + movementModel.getValueAt(row, 4) + "\n"
                                + "Petugas   : " + movementModel.getValueAt(row, 5) + "\n\n"
                                + "Catatan:\n" + movementModel.getValueAt(row, 6);
                        Theme.showDetailDialog(StockPanel.this, "Detail Pergerakan Stok", detail);
                    }
                }
            }
        });
        bottomCard.add(new JScrollPane(movementTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topPanel, bottomCard);
        split.setResizeWeight(0.52);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
    }

    private void selectProduct() {
        int row = stockTable.getSelectedRow();
        if (row >= 0 && row < products.size()) {
            Product p = products.get(row);
            selectedProductId = p.getId();
            selectedProductLabel.setText(p.getName() + " (Stok: " + p.getStock() + ")");
        }
    }

    private void applyAdjustment() {
        if (selectedProductId == null) {
            Theme.showWarning(this, "Pilih produk terlebih dahulu.");
            return;
        }
        try {
            int delta = (Integer) deltaSpinner.getValue();
            appContext.adjustStock(selectedProductId, delta, notesField.getText());
            Theme.showSuccess(this, "Penyesuaian stok berhasil dicatat.");
            deltaSpinner.setValue(0);
            notesField.setText("");
            refreshData();
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void loadProducts() {
        try {
            products = appContext.getProductService().getAllProducts();
            stockModel.setRowCount(0);
            for (Product p : products) {
                stockModel.addRow(new Object[]{
                        p.getId(),
                        p.getName(),
                        p.getCategoryName() != null ? p.getCategoryName() : "-",
                        p.getStock(),
                        p.getMinStock(),
                        p.isLowStock() ? "MENIPIS" : "AMAN"
                });
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat stok produk: " + ex.getMessage());
        }
    }

    private void loadMovements() {
        try {
            String type = typeFilterCombo.getSelectedIndex() == 0
                    ? null : (String) typeFilterCombo.getSelectedItem();
            List<StockMovement> list = appContext.searchStockMovements(null, null, null, type);
            movementModel.setRowCount(0);
            for (StockMovement m : list) {
                movementModel.addRow(new Object[]{
                        Theme.formatDateTime(m.getCreatedAt()),
                        m.getProductName() != null ? m.getProductName() : "-",
                        m.getMovementType(),
                        m.getQuantity(),
                        m.getReferenceType(),
                        m.getUserName() != null ? m.getUserName() : "-",
                        m.getNotes()
                });
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat riwayat stok: " + ex.getMessage());
        }
    }

    @Override
    public void refreshData() {
        loadProducts();
        loadMovements();
    }
}
