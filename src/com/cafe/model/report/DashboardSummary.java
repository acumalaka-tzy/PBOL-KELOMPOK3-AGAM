package com.cafe.model.report;

import com.cafe.model.master.Product;
import com.cafe.model.transaction.Sale;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Ringkasan metrik operasional untuk halaman Dashboard dari data database real-time.
 */
public class DashboardSummary {
    private BigDecimal todayRevenue;
    private int todayTransactionCount;
    private int totalProducts;
    private int lowStockCount;
    private List<Product> lowStockProducts;
    private List<Sale> recentSales;

    public DashboardSummary() {
        this.todayRevenue = BigDecimal.ZERO;
        this.lowStockProducts = new ArrayList<>();
        this.recentSales = new ArrayList<>();
    }

    public DashboardSummary(BigDecimal todayRevenue, int todayTransactionCount,
                            int totalProducts, int lowStockCount,
                            List<Product> lowStockProducts, List<Sale> recentSales) {
        this.todayRevenue = todayRevenue != null ? todayRevenue : BigDecimal.ZERO;
        this.todayTransactionCount = todayTransactionCount;
        this.totalProducts = totalProducts;
        this.lowStockCount = lowStockCount;
        this.lowStockProducts = lowStockProducts != null ? lowStockProducts : new ArrayList<>();
        this.recentSales = recentSales != null ? recentSales : new ArrayList<>();
    }

    public BigDecimal getTodayRevenue() {
        return todayRevenue;
    }

    public void setTodayRevenue(BigDecimal todayRevenue) {
        this.todayRevenue = todayRevenue;
    }

    public int getTodayTransactionCount() {
        return todayTransactionCount;
    }

    public void setTodayTransactionCount(int todayTransactionCount) {
        this.todayTransactionCount = todayTransactionCount;
    }

    public int getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(int totalProducts) {
        this.totalProducts = totalProducts;
    }

    public int getLowStockCount() {
        return lowStockCount;
    }

    public void setLowStockCount(int lowStockCount) {
        this.lowStockCount = lowStockCount;
    }

    public List<Product> getLowStockProducts() {
        return lowStockProducts;
    }

    public void setLowStockProducts(List<Product> lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }

    public List<Sale> getRecentSales() {
        return recentSales;
    }

    public void setRecentSales(List<Sale> recentSales) {
        this.recentSales = recentSales;
    }
}
