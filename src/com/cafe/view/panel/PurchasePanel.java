package com.cafe.view.panel;

import com.cafe.model.master.Product;
import com.cafe.model.transaction.Purchase;
import com.cafe.model.transaction.PurchaseDetail;
import com.cafe.model.master.Supplier;
import com.cafe.view.AppContext;
import com.cafe.view.component.DangerButton;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.component.RupiahField;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.component.base.BasePanel;
import com.cafe.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman transaksi pembelian stok dari supplier (otomatis menambah stok dan mencatat mutasi).
 */
public class PurchasePanel extends BasePanel {
    private final AppContext appContext;

    private final JComboBox<SupplierItem> supplierCombo;
    private final JComboBox<ProductItem> productCombo;
    private final JSpinner qtySpinner;
    private final RupiahField priceField;

    private final DefaultTableModel draftModel;
    private final JTable draftTable;
    private final JLabel totalLabel;

    private final DefaultTableModel historyModel;
    private final List<PurchaseDetail> draftItems = new ArrayList<>();
    private List<Purchase> purchaseHistory = new ArrayList<>();

    public PurchasePanel(AppContext appContext) {
        this.appContext = appContext;

        add(createPageHeader("Pembelian Stok", "Catat pengadaan stok dari supplier dan perbarui persediaan.", null),
                BorderLayout.NORTH);

        // Kiri: Form pembelian baru
        JPanel formCard = createCardPanel(new BorderLayout(0, Theme.PADDING_SM));

        JPanel inputGrid = new JPanel(new GridBagLayout());
        inputGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        supplierCombo = new JComboBox<>();
        supplierCombo.setPreferredSize(new Dimension(220, Theme.CONTROL_HEIGHT));

        productCombo = new JComboBox<>();
        productCombo.setPreferredSize(new Dimension(220, Theme.CONTROL_HEIGHT));

        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
        qtySpinner.setPreferredSize(new Dimension(90, Theme.CONTROL_HEIGHT));

        priceField = new RupiahField(10);

        PrimaryButton addItemBtn = new PrimaryButton("+ Tambah Item");
        addItemBtn.addActionListener(e -> addDraftItem());

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.25;
        inputGrid.add(boldLabel("Supplier *"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.75;
        gbc.gridwidth = 3;
        inputGrid.add(supplierCombo, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        inputGrid.add(boldLabel("Produk *"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        inputGrid.add(productCombo, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 2;
        inputGrid.add(boldLabel("Qty"), gbc);
        gbc.gridx = 1;
        inputGrid.add(qtySpinner, gbc);
        gbc.gridx = 2;
        inputGrid.add(boldLabel("Harga Beli (Rp)"), gbc);
        gbc.gridx = 3;
        inputGrid.add(priceField, gbc);

        gbc.gridx = 3;
        gbc.gridy = 3;
        inputGrid.add(addItemBtn, gbc);

        formCard.add(inputGrid, BorderLayout.NORTH);

        draftModel = new DefaultTableModel(new String[]{"Produk", "Qty", "Harga Beli", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        draftTable = new JTable(draftModel);
        Theme.styleTable(draftTable);
        draftTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        formCard.add(new JScrollPane(draftTable), BorderLayout.CENTER);

        JPanel formFooter = new JPanel(new BorderLayout(Theme.PADDING_SM, 0));
        formFooter.setBackground(Theme.SECONDARY_BG);
        formFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        totalLabel = new JLabel("Total: Rp0");
        totalLabel.setFont(Theme.FONT_SUBTITLE);
        totalLabel.setForeground(Theme.PRIMARY);
        formFooter.add(totalLabel, BorderLayout.WEST);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.PADDING_XS, 0));
        actionBtns.setOpaque(false);
        DangerButton removeBtn = new DangerButton("Hapus Item");
        removeBtn.addActionListener(e -> removeDraftItem());
        SecondaryButton clearBtn = new SecondaryButton("Bersihkan");
        clearBtn.addActionListener(e -> {
            draftItems.clear();
            refreshDraftTable();
        });
        PrimaryButton savePurchaseBtn = new PrimaryButton("Simpan Pembelian");
        savePurchaseBtn.addActionListener(e -> savePurchase());
        actionBtns.add(removeBtn);
        actionBtns.add(clearBtn);
        actionBtns.add(savePurchaseBtn);
        formFooter.add(actionBtns, BorderLayout.EAST);

        formCard.add(formFooter, BorderLayout.SOUTH);

        // Kanan: Riwayat Pembelian
        JPanel historyCard = createCardPanel(new BorderLayout(0, Theme.PADDING_SM));
        JLabel histTitle = new JLabel("Riwayat Pembelian Stok");
        histTitle.setFont(Theme.FONT_SECTION);
        historyCard.add(histTitle, BorderLayout.NORTH);

        historyModel = new DefaultTableModel(new String[]{"No. Pembelian", "Supplier", "Admin", "Total", "Tanggal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable historyTable = new JTable(historyModel);
        Theme.styleTable(historyTable);
        Theme.enableHorizontalScroll(historyTable, 155, 175, 145, 115, 145);
        historyTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showSelectedPurchaseDetail(historyTable.getSelectedRow());
                }
            }
        });
        historyCard.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formCard, historyCard);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        add(splitPane, BorderLayout.CENTER);
    }

    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_BODY_BOLD);
        l.setForeground(Theme.FOREGROUND);
        return l;
    }

    private void addDraftItem() {
        ProductItem prod = (ProductItem) productCombo.getSelectedItem();
        if (prod == null) {
            Theme.showWarning(this, "Pilih produk terlebih dahulu.");
            return;
        }
        try {
            int qty = (Integer) qtySpinner.getValue();
            BigDecimal price = priceField.parseAmount("Harga beli");
            BigDecimal sub = price.multiply(BigDecimal.valueOf(qty));

            PurchaseDetail detail = new PurchaseDetail(prod.id, qty, price, sub);
            detail.setProductName(prod.name);
            draftItems.add(detail);

            qtySpinner.setValue(1);
            priceField.setText("");
            refreshDraftTable();
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void removeDraftItem() {
        int row = draftTable.getSelectedRow();
        if (row >= 0 && row < draftItems.size()) {
            draftItems.remove(row);
            refreshDraftTable();
        }
    }

    private void refreshDraftTable() {
        draftModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (PurchaseDetail d : draftItems) {
            total = total.add(d.getSubtotal());
            draftModel.addRow(new Object[]{
                    d.getProductName(),
                    d.getQuantity(),
                    Theme.formatRupiah(d.getPurchasePrice()),
                    Theme.formatRupiah(d.getSubtotal())
            });
        }
        totalLabel.setText("Total: " + Theme.formatRupiah(total));
    }

    private void savePurchase() {
        SupplierItem sup = (SupplierItem) supplierCombo.getSelectedItem();
        if (sup == null) {
            Theme.showWarning(this, "Pilih supplier terlebih dahulu.");
            return;
        }
        if (draftItems.isEmpty()) {
            Theme.showWarning(this, "Tambahkan minimal satu item pembelian.");
            return;
        }
        try {
            Purchase saved = appContext.createPurchase(sup.id, new ArrayList<>(draftItems));
            Theme.showSuccess(this, "Pembelian " + saved.getPurchaseNumber()
                    + " berhasil disimpan dan stok telah diperbarui.");
            draftItems.clear();
            refreshDraftTable();
            loadHistory();
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void loadDropdowns() {
        try {
            supplierCombo.removeAllItems();
            for (Supplier s : appContext.getSupplierService().getAllSuppliers()) {
                supplierCombo.addItem(new SupplierItem(s.getId(), s.getName()));
            }
            productCombo.removeAllItems();
            for (Product p : appContext.getProductService().getAllProducts()) {
                productCombo.addItem(new ProductItem(p.getId(), p.getName()));
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat data referensi: " + ex.getMessage());
        }
    }

    private void loadHistory() {
        try {
            historyModel.setRowCount(0);
            purchaseHistory = appContext.searchPurchases(null, null, null, null);
            for (Purchase p : purchaseHistory) {
                historyModel.addRow(new Object[]{
                        p.getPurchaseNumber(),
                        p.getSupplierName() != null ? p.getSupplierName() : "-",
                        p.getAdminName() != null ? p.getAdminName() : "-",
                        Theme.formatRupiah(p.getTotalAmount()),
                        Theme.formatDateTime(p.getPurchaseDate())
                });
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat riwayat pembelian: " + ex.getMessage());
        }
    }

    private void showSelectedPurchaseDetail(int row) {
        if (row < 0 || row >= purchaseHistory.size()) {
            return;
        }
        Purchase p = purchaseHistory.get(row);
        try {
            List<PurchaseDetail> details = appContext.getPurchaseDetails(p.getId());
            StringBuilder sb = new StringBuilder();
            sb.append("No. Pembelian : ").append(p.getPurchaseNumber()).append("\n")
              .append("Tanggal       : ").append(Theme.formatDateTime(p.getPurchaseDate())).append("\n")
              .append("Supplier      : ").append(p.getSupplierName() != null ? p.getSupplierName() : "-").append("\n")
              .append("Admin         : ").append(p.getAdminName() != null ? p.getAdminName() : "-").append("\n")
              .append("Total         : ").append(Theme.formatRupiah(p.getTotalAmount())).append("\n\n")
              .append("Rincian Item:\n");
            for (PurchaseDetail d : details) {
                sb.append("- ").append(d.getProductName() != null ? d.getProductName() : "Produk #" + d.getProductId())
                  .append(" | Qty: ").append(d.getQuantity())
                  .append(" x ").append(Theme.formatRupiah(d.getPurchasePrice()))
                  .append(" = ").append(Theme.formatRupiah(d.getSubtotal())).append("\n");
            }
            Theme.showDetailDialog(this, "Detail Pembelian " + p.getPurchaseNumber(), sb.toString());
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat detail pembelian: " + ex.getMessage());
        }
    }

    @Override
    public void refreshData() {
        loadDropdowns();
        loadHistory();
    }

    private static final class SupplierItem {
        final int id;
        final String name;

        SupplierItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static final class ProductItem {
        final int id;
        final String name;

        ProductItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
