package com.cafe.model.transaction;

import com.cafe.model.contract.Printable;
import com.cafe.model.master.CafeSetting;

import com.cafe.util.FormatUtil;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Dokumen struk pembayaran tunai yang dapat dicetak maupun disimpan sebagai teks (menerapkan {@link Printable}).
 */
public class Receipt implements Printable {
    private static final String DOUBLE_LINE = "========================================\n";
    private static final String SINGLE_LINE = "----------------------------------------\n";

    private final CafeSetting cafeSetting;
    private final Sale sale;
    private final Payment payment;

    public Receipt(CafeSetting cafeSetting, Sale sale) {
        this(cafeSetting, sale, sale != null ? sale.getPayment() : null);
    }

    public Receipt(CafeSetting cafeSetting, Sale sale, Payment payment) {
        this.cafeSetting = Objects.requireNonNull(cafeSetting, "CafeSetting tidak boleh null");
        this.sale = Objects.requireNonNull(sale, "Sale tidak boleh null");
        this.payment = payment != null ? payment : sale.getPayment();
    }

    public CafeSetting getCafeSetting() {
        return cafeSetting;
    }

    public Sale getSale() {
        return sale;
    }

    public Payment getPayment() {
        return payment;
    }

    public String getSaleNumber() {
        return sale.getSaleNumber();
    }

    @Override
    public String formatForPrint() {
        StringBuilder sb = new StringBuilder();
        sb.append(DOUBLE_LINE);
        sb.append("         ").append(safeText(cafeSetting.getCafeName(), "Warkop Agam Medan")).append("\n");
        if (cafeSetting.getAddress() != null && !cafeSetting.getAddress().isBlank()) {
            sb.append("  ").append(cafeSetting.getAddress().trim()).append("\n");
        }
        if (cafeSetting.getPhone() != null && !cafeSetting.getPhone().isBlank()) {
            sb.append("  Telp: ").append(cafeSetting.getPhone().trim()).append("\n");
        }
        sb.append(DOUBLE_LINE);

        sb.append("No. Struk : ").append(safeText(sale.getSaleNumber(), "-")).append("\n");
        sb.append("Tanggal   : ").append(FormatUtil.formatDateTime(sale.getSaleDate())).append("\n");
        sb.append("Kasir     : ").append(safeText(sale.getCashierName(), "-")).append("\n");
        sb.append("Layanan   : ").append(sale.getServiceType() != null
                ? sale.getServiceType().getDisplayName() : ServiceType.DINE_IN.getDisplayName());
        if (sale.getTableNumber() != null && !sale.getTableNumber().isBlank()) {
            sb.append(" (Meja ").append(sale.getTableNumber().trim()).append(")");
        }
        sb.append("\n");
        sb.append(SINGLE_LINE);

        List<SaleDetail> details = sale.getDetails();
        if (details != null) {
            for (SaleDetail detail : details) {
                sb.append(detail.getProductNameSnapshot()).append("\n");
                List<SaleDetailOption> options = detail.getSelectedOptions();
                if (options != null && !options.isEmpty()) {
                    sb.append("  + ");
                    for (int i = 0; i < options.size(); i++) {
                        SaleDetailOption opt = options.get(i);
                        if (i > 0) {
                            sb.append(", ");
                        }
                        sb.append(opt.getOptionNameSnapshot());
                        if (opt.getAdditionalPriceSnapshot() != null
                                && opt.getAdditionalPriceSnapshot().compareTo(BigDecimal.ZERO) > 0) {
                            sb.append(" (+").append(FormatUtil.formatRupiah(opt.getAdditionalPriceSnapshot())).append(")");
                        }
                    }
                    sb.append("\n");
                }
                sb.append(String.format("  %dx %s = %s%n",
                        detail.getQuantity(),
                        FormatUtil.formatRupiah(detail.getUnitPriceSnapshot()),
                        FormatUtil.formatRupiah(detail.getSubtotal())));
            }
        }

        sb.append(SINGLE_LINE);
        sb.append(String.format("TOTAL     : %s%n", FormatUtil.formatRupiah(sale.getTotalAmount())));
        if (payment != null) {
            sb.append(String.format("METODE    : %s%n", safeText(payment.getPaymentMethod(), Payment.METHOD_CASH)));
            sb.append(String.format("TUNAI     : %s%n", FormatUtil.formatRupiah(payment.getAmountPaid())));
            sb.append(String.format("KEMBALIAN : %s%n", FormatUtil.formatRupiah(payment.getChangeAmount())));
        }
        sb.append(DOUBLE_LINE);
        if (cafeSetting.getReceiptFooter() != null && !cafeSetting.getReceiptFooter().isBlank()) {
            sb.append(cafeSetting.getReceiptFooter().trim()).append("\n");
        }
        return sb.toString();
    }

    private String safeText(String text, String fallback) {
        return (text != null && !text.isBlank()) ? text.trim() : fallback;
    }

    @Override
    public String toString() {
        return formatForPrint();
    }
}
