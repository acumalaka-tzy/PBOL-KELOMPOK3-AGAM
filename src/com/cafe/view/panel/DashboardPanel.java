package com.cafe.view.panel;

import com.cafe.model.report.DashboardSummary;
import com.cafe.model.master.Product;
import com.cafe.model.transaction.Sale;
import com.cafe.view.AppContext;
import com.cafe.view.component.MetricCard;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.component.base.BasePanel;
import com.cafe.view.theme.Theme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;

/**
 * Halaman Dashboard menampilkan ringkasan metrik operasional real-time dari database.
 */
public class DashboardPanel extends BasePanel {
    private final AppContext appContext;

    private final MetricCard revenueCard;
    private final MetricCard transactionCard;
    private final MetricCard productCard;
    private final MetricCard lowStockCard;

    private final DefaultTableModel lowStockModel;
    private final DefaultTableModel recentSalesModel;

    public DashboardPanel(AppContext appContext) {
        this.appContext = appContext;

        SecondaryButton refreshBtn = new SecondaryButton("Segarkan");
        refreshBtn.addActionListener(e -> refreshData());
        JPanel rightActions = new JPanel(new BorderLayout());
        rightActions.setOpaque(false);
        rightActions.add(refreshBtn, BorderLayout.CENTER);

        add(createPageHeader(
                "Dashboard Operasional",
                "Ringkasan data real-time Warkop Agam Medan — " + Theme.formatDate(LocalDate.now()),
                rightActions), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, Theme.PADDING_MD));
        body.setOpaque(false);

        JPanel metricsGrid = new JPanel(new GridLayout(1, 4, Theme.PADDING_MD, Theme.PADDING_MD));
        metricsGrid.setOpaque(false);

        revenueCard = new MetricCard("Omzet Hari Ini", "Rp0", "Total penjualan selesai", Theme.PRIMARY);
        transactionCard = new MetricCard("Transaksi Hari Ini", "0", "Jumlah struk tercatat", Theme.SUCCESS);
        productCard = new MetricCard("Total Produk", "0", "Menu terdaftar di katalog", Theme.BRAND_DARK);
        lowStockCard = new MetricCard("Stok Menipis", "0", "Perlu restok segera", Theme.WARNING);

        metricsGrid.add(revenueCard);
        metricsGrid.add(transactionCard);
        metricsGrid.add(productCard);
        metricsGrid.add(lowStockCard);
        body.add(metricsGrid, BorderLayout.NORTH);

        JPanel tablesGrid = new JPanel(new GridLayout(1, 2, Theme.PADDING_MD, Theme.PADDING_MD));
        tablesGrid.setOpaque(false);

        lowStockModel = createReadOnlyModel(new String[]{"Produk", "Kategori", "Stok", "Min"});
        JTable lowStockTable = new JTable(lowStockModel);
        Theme.styleTable(lowStockTable);
        lowStockTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablesGrid.add(wrapTableCard("Peringatan Stok Menipis", lowStockTable));

        recentSalesModel = createReadOnlyModel(new String[]{"No. Struk", "Layanan", "Kasir", "Total", "Waktu"});
        JTable recentSalesTable = new JTable(recentSalesModel);
        Theme.styleTable(recentSalesTable);
        recentSalesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        recentSalesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = recentSalesTable.getSelectedRow();
                    if (row >= 0) {
                        String saleNo = String.valueOf(recentSalesModel.getValueAt(row, 0));
                        String total = String.valueOf(recentSalesModel.getValueAt(row, 3));
                        Theme.showSuccess(DashboardPanel.this,
                                "Transaksi " + saleNo + " — Total " + total);
                    }
                }
            }
        });
        tablesGrid.add(wrapTableCard("Transaksi Terbaru", recentSalesTable));

        body.add(tablesGrid, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel wrapTableCard(String title, JTable table) {
        JPanel card = createCardPanel(new BorderLayout(0, Theme.PADDING_SM));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.FONT_SECTION);
        titleLabel.setForeground(Theme.FOREGROUND);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    @Override
    public void refreshData() {
        try {
            DashboardSummary summary = appContext.getDashboardSummary(LocalDate.now());
            revenueCard.setValue(Theme.formatRupiah(summary.getTodayRevenue()));
            transactionCard.setValue(String.valueOf(summary.getTodayTransactionCount()));
            productCard.setValue(String.valueOf(summary.getTotalProducts()));
            lowStockCard.setValue(String.valueOf(summary.getLowStockCount()));

            lowStockModel.setRowCount(0);
            for (Product p : summary.getLowStockProducts()) {
                lowStockModel.addRow(new Object[]{
                        p.getName(),
                        p.getCategoryName() != null ? p.getCategoryName() : "-",
                        p.getStock(),
                        p.getMinStock()
                });
            }

            recentSalesModel.setRowCount(0);
            for (Sale s : summary.getRecentSales()) {
                recentSalesModel.addRow(new Object[]{
                        s.getSaleNumber(),
                        s.getServiceType().getDisplayName(),
                        s.getCashierName() != null ? s.getCashierName() : "-",
                        Theme.formatRupiah(s.getTotalAmount()),
                        Theme.formatDateTime(s.getSaleDate())
                });
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat data dashboard: " + ex.getMessage());
        }
    }
}
