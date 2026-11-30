package com.cafe.view.panel;

import com.cafe.model.master.Category;
import com.cafe.model.user.Feature;
import com.cafe.model.transaction.Payment;
import com.cafe.model.master.Product;
import com.cafe.model.report.PurchaseReportRow;
import com.cafe.model.transaction.Sale;
import com.cafe.model.transaction.SaleDetail;
import com.cafe.model.report.SalesReportRow;
import com.cafe.model.report.TopProductReportRow;
import com.cafe.view.AppContext;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.component.SearchField;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.component.base.BasePanel;
import com.cafe.view.dialog.ReceiptDialog;
import com.cafe.view.theme.Theme;

import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman Riwayat Transaksi dan Laporan Operasional beserta ekspor CSV/TXT.
 */
public class ReportPanel extends BasePanel {
    private final AppContext appContext;
    private final boolean canExportReports;

    private final JTextField startDateField;
    private final JTextField endDateField;
    private final JComboBox<CategoryItem> categoryFilter;
    private final SearchField keywordField;
    private final JTabbedPane tabs;

    private final DefaultTableModel salesHistoryModel;
    private final JTable salesHistoryTable;
    private final DefaultTableModel dailyReportModel;
    private final JTable dailyReportTable;
    private final DefaultTableModel topProductModel;
    private final JTable topProductTable;
    private final DefaultTableModel purchaseReportModel;
    private final JTable purchaseReportTable;
    private final DefaultTableModel lowStockModel;
    private final JTable lowStockTable;

    private List<Sale> currentSales = new ArrayList<>();

    public ReportPanel(AppContext appContext) {
        this.appContext = appContext;
        this.canExportReports = appContext.getAuthService().hasAccess(Feature.REPORT_EXPORT);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.PADDING_XS, 0));
        rightActions.setOpaque(false);
        if (canExportReports) {
            SecondaryButton exportCsvBtn = new SecondaryButton("Ekspor .CSV");
            exportCsvBtn.addActionListener(e -> exportActiveTab(true));
            SecondaryButton exportTxtBtn = new SecondaryButton("Ekspor .TXT");
            exportTxtBtn.addActionListener(e -> exportActiveTab(false));
            rightActions.add(exportCsvBtn);
            rightActions.add(exportTxtBtn);
        }

        add(createPageHeader("Laporan & Riwayat Transaksi",
                "Filter berdasarkan rentang tanggal dan kategori; klik dua kali transaksi untuk lihat struk.",
                rightActions), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, Theme.PADDING_SM));
        body.setOpaque(false);

        // Filter bar responsif 2 baris agar tidak terpotong pada lebar minimum
        JPanel filterCard = createCardPanel(new java.awt.GridLayout(2, 1, 0, Theme.PADDING_XS));
        startDateField = new JTextField(LocalDate.now().minusDays(30).toString(), 10);
        startDateField.setPreferredSize(new Dimension(115, Theme.CONTROL_HEIGHT));
        endDateField = new JTextField(LocalDate.now().toString(), 10);
        endDateField.setPreferredSize(new Dimension(115, Theme.CONTROL_HEIGHT));

        categoryFilter = new JComboBox<>();
        categoryFilter.setPreferredSize(new Dimension(175, Theme.CONTROL_HEIGHT));

        keywordField = new SearchField("Cari no. struk / kasir...", 18);
        keywordField.addActionListener(e -> loadAllData());

        PrimaryButton applyBtn = new PrimaryButton("Terapkan");
        applyBtn.addActionListener(e -> loadAllData());

        JPanel filterRow1 = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.PADDING_SM, 2));
        filterRow1.setOpaque(false);
        filterRow1.add(new JLabel("Dari:"));
        filterRow1.add(startDateField);
        filterRow1.add(new JLabel("Sampai:"));
        filterRow1.add(endDateField);
        filterRow1.add(new JLabel("Kategori:"));
        filterRow1.add(categoryFilter);

        JPanel filterRow2 = new JPanel(new BorderLayout(Theme.PADDING_SM, 0));
        filterRow2.setOpaque(false);
        filterRow2.add(keywordField, BorderLayout.CENTER);
        filterRow2.add(applyBtn, BorderLayout.EAST);

        filterCard.add(filterRow1);
        filterCard.add(filterRow2);
        body.add(filterCard, BorderLayout.NORTH);

        // Tabs
        tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BODY_BOLD);

        salesHistoryModel = createModel(new String[]{"No. Struk", "Tanggal", "Kasir", "Layanan", "Meja", "Total", "Status"});
        salesHistoryTable = createStyledTable(salesHistoryModel);
        salesHistoryTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelectedSaleReceipt();
                }
            }
        });
        JPanel salesTab = createCardPanel(new BorderLayout(0, Theme.PADDING_XS));
        salesTab.add(new JScrollPane(salesHistoryTable), BorderLayout.CENTER);
        JPanel salesFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        salesFooter.setOpaque(false);
        SecondaryButton viewReceiptBtn = new SecondaryButton("Lihat & Cetak Struk");
        viewReceiptBtn.addActionListener(e -> openSelectedSaleReceipt());
        salesFooter.add(viewReceiptBtn);
        salesTab.add(salesFooter, BorderLayout.SOUTH);
        tabs.addTab("Riwayat Penjualan", salesTab);

        dailyReportModel = createModel(new String[]{"Tanggal / Periode", "Jumlah Transaksi", "Total Omzet"});
        dailyReportTable = createStyledTable(dailyReportModel);
        topProductModel = createModel(new String[]{"Produk", "Kategori", "Qty Terjual", "Total Omzet"});
        topProductTable = createStyledTable(topProductModel);
        purchaseReportModel = createModel(new String[]{"No. Pembelian", "Tanggal", "Supplier", "Admin", "Item", "Total"});
        purchaseReportTable = createStyledTable(purchaseReportModel);
        lowStockModel = createModel(new String[]{"Produk", "Kategori", "Stok Saat Ini", "Stok Minimum", "Harga"});
        lowStockTable = createStyledTable(lowStockModel);

        if (canExportReports) {
            tabs.addTab("Omzet Harian", wrapTable(dailyReportTable));
            tabs.addTab("Produk Terlaris", wrapTable(topProductTable));
            tabs.addTab("Rekap Pembelian", wrapTable(purchaseReportTable));
            tabs.addTab("Stok Menipis", wrapTable(lowStockTable));
        }

        body.add(tabs, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private DefaultTableModel createModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        Theme.styleTable(t);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return t;
    }

    private JPanel wrapTable(JTable table) {
        JPanel card = createCardPanel(new BorderLayout());
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private LocalDate parseDate(String text, String fieldName) {
        try {
            return LocalDate.parse(text.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(fieldName + " harus berformat YYYY-MM-DD (contoh: 2026-11-28).");
        }
    }

    private void loadCategories() {
        try {
            categoryFilter.removeAllItems();
            categoryFilter.addItem(new CategoryItem(null, "Semua Kategori"));
            for (Category c : appContext.getCategoryService().getAllCategories()) {
                categoryFilter.addItem(new CategoryItem(c.getId(), c.getName()));
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat kategori: " + ex.getMessage());
        }
    }

    private void loadAllData() {
        try {
            LocalDate start = parseDate(startDateField.getText(), "Tanggal mulai");
            LocalDate end = parseDate(endDateField.getText(), "Tanggal akhir");
            if (end.isBefore(start)) {
                Theme.showWarning(this, "Tanggal akhir tidak boleh lebih awal dari tanggal mulai.");
                return;
            }
            CategoryItem cat = (CategoryItem) categoryFilter.getSelectedItem();
            Integer catId = cat != null ? cat.id : null;

            currentSales = appContext.searchSales(start, end, null, null, keywordField.getTrimmedText());
            salesHistoryModel.setRowCount(0);
            for (Sale s : currentSales) {
                salesHistoryModel.addRow(new Object[]{
                        s.getSaleNumber(),
                        Theme.formatDateTime(s.getSaleDate()),
                        s.getCashierName() != null ? s.getCashierName() : "-",
                        s.getServiceType().getDisplayName(),
                        s.getTableNumber() != null ? s.getTableNumber() : "-",
                        Theme.formatRupiah(s.getTotalAmount()),
                        s.getStatus()
                });
            }

            if (canExportReports) {
                dailyReportModel.setRowCount(0);
                for (SalesReportRow r : appContext.getDailySalesReport(start, end, catId)) {
                    dailyReportModel.addRow(new Object[]{
                            r.getPeriodLabel(),
                            r.getTransactionCount(),
                            Theme.formatRupiah(r.getTotalRevenue())
                    });
                }

                topProductModel.setRowCount(0);
                for (TopProductReportRow r : appContext.getTopSellingProducts(start, end, catId, 20)) {
                    topProductModel.addRow(new Object[]{
                            r.getProductName(),
                            r.getCategoryName() != null ? r.getCategoryName() : "-",
                            r.getTotalQuantitySold(),
                            Theme.formatRupiah(r.getTotalRevenue())
                    });
                }

                purchaseReportModel.setRowCount(0);
                for (PurchaseReportRow r : appContext.getPurchaseReport(start, end, null)) {
                    purchaseReportModel.addRow(new Object[]{
                            r.getPurchaseNumber(),
                            Theme.formatDateTime(r.getPurchaseDate()),
                            r.getSupplierName(),
                            r.getAdminName(),
                            r.getTotalItems(),
                            Theme.formatRupiah(r.getTotalAmount())
                    });
                }

                lowStockModel.setRowCount(0);
                for (Product p : appContext.getLowStockReport()) {
                    lowStockModel.addRow(new Object[]{
                            p.getName(),
                            p.getCategoryName() != null ? p.getCategoryName() : "-",
                            p.getStock(),
                            p.getMinStock(),
                            Theme.formatRupiah(p.getPrice())
                    });
                }
            }
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private void openSelectedSaleReceipt() {
        int row = salesHistoryTable.getSelectedRow();
        if (row < 0 || row >= currentSales.size()) {
            Theme.showWarning(this, "Pilih transaksi penjualan terlebih dahulu.");
            return;
        }
        Sale selected = currentSales.get(row);
        try {
            List<SaleDetail> details = appContext.getSaleDetails(selected.getId());
            selected.setDetails(details);
            Payment payment = appContext.getPaymentBySaleId(selected.getId()).orElse(null);
            new ReceiptDialog(
                    SwingUtilities.getWindowAncestor(this),
                    appContext.getCafeSetting(),
                    selected,
                    payment).setVisible(true);
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat detail struk: " + ex.getMessage());
        }
    }

    private void exportActiveTab(boolean csv) {
        JTable activeTable = switch (tabs.getSelectedIndex()) {
            case 1 -> dailyReportTable;
            case 2 -> topProductTable;
            case 3 -> purchaseReportTable;
            case 4 -> lowStockTable;
            default -> salesHistoryTable;
        };

        String ext = csv ? ".csv" : ".txt";
        String sep = csv ? "," : "\t";

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan-warkop-agam" + ext));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            StringBuilder sb = new StringBuilder();
            DefaultTableModel model = (DefaultTableModel) activeTable.getModel();
            for (int c = 0; c < model.getColumnCount(); c++) {
                if (c > 0) {
                    sb.append(sep);
                }
                sb.append(escapeCell(model.getColumnName(c), csv));
            }
            sb.append("\n");

            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    if (c > 0) {
                        sb.append(sep);
                    }
                    Object val = model.getValueAt(r, c);
                    sb.append(escapeCell(val != null ? val.toString() : "", csv));
                }
                sb.append("\n");
            }

            Files.writeString(chooser.getSelectedFile().toPath(), sb.toString(), StandardCharsets.UTF_8);
            Theme.showSuccess(this, "Laporan berhasil diekspor ke " + chooser.getSelectedFile().getName());
        } catch (Exception ex) {
            Theme.showError(this, "Gagal mengekspor laporan: " + ex.getMessage());
        }
    }

    private String escapeCell(String value, boolean csv) {
        if (!csv) {
            return value;
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }

    @Override
    public void refreshData() {
        loadCategories();
        loadAllData();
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
