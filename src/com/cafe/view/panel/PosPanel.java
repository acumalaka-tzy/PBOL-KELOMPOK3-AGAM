package com.cafe.view.panel;

import com.cafe.model.master.Category;
import com.cafe.model.master.Product;
import com.cafe.model.master.ProductOptionGroup;
import com.cafe.model.master.ProductOptionValue;
import com.cafe.model.transaction.Sale;
import com.cafe.model.transaction.SaleDetail;
import com.cafe.model.transaction.SaleDetailOption;
import com.cafe.model.transaction.ServiceType;
import com.cafe.view.AppContext;
import com.cafe.view.component.DangerButton;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.component.RupiahField;
import com.cafe.view.component.SearchField;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.component.base.BasePanel;
import com.cafe.view.dialog.ProductOptionDialog;
import com.cafe.view.dialog.ReceiptDialog;
import com.cafe.view.theme.Theme;
import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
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
 * Halaman Point of Sale (POS) untuk kasir: katalog menu, pilihan varian, keranjang,
 * layanan Dine-in/Takeaway, dan pembayaran tunai.
 */
public class PosPanel extends BasePanel {
    private final AppContext appContext;

    private final SearchField searchField;
    private final JComboBox<CategoryItem> categoryFilter;
    private final DefaultTableModel catalogModel;
    private final JTable catalogTable;

    private final JComboBox<ServiceType> serviceTypeCombo;
    private final JTextField tableNumberField;
    private final DefaultTableModel cartModel;
    private final JTable cartTable;
    private final JLabel totalLabel;
    private final RupiahField cashField;
    private final JLabel changeLabel;

    private List<Product> catalogProducts = new ArrayList<>();
    private final List<SaleDetail> cartItems = new ArrayList<>();

    public PosPanel(AppContext appContext) {
        this.appContext = appContext;

        add(createPageHeader("Point of Sale (POS)", "Pilih menu, atur varian, dan proses pembayaran tunai.", null),
                BorderLayout.NORTH);

        // Panel Kiri: Katalog Produk
        JPanel leftCard = createCardPanel(new BorderLayout(0, Theme.PADDING_SM));
        JPanel filterBar = new JPanel(new BorderLayout(Theme.PADDING_XS, 0));
        filterBar.setOpaque(false);

        searchField = new SearchField("Cari menu...", 12);
        searchField.addActionListener(e -> loadCatalog());

        categoryFilter = new JComboBox<>();
        categoryFilter.setPreferredSize(new Dimension(160, Theme.CONTROL_HEIGHT));
        categoryFilter.addActionListener(e -> loadCatalog());

        PrimaryButton searchBtn = new PrimaryButton("Cari");
        searchBtn.addActionListener(e -> loadCatalog());

        JPanel filterEast = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.PADDING_XS, 0));
        filterEast.setOpaque(false);
        filterEast.add(categoryFilter);
        filterEast.add(searchBtn);

        filterBar.add(searchField, BorderLayout.CENTER);
        filterBar.add(filterEast, BorderLayout.EAST);
        leftCard.add(filterBar, BorderLayout.NORTH);

        catalogModel = new DefaultTableModel(new String[]{"Menu", "Kategori", "Harga", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        catalogTable = new JTable(catalogModel);
        Theme.styleTable(catalogTable);
        catalogTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        catalogTable.getColumnModel().getColumn(3).setMaxWidth(70);
        catalogTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    addSelectedProductToCart();
                }
            }
        });
        leftCard.add(new JScrollPane(catalogTable), BorderLayout.CENTER);

        JPanel catalogFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        catalogFooter.setOpaque(false);
        PrimaryButton addToCartBtn = new PrimaryButton("+ Tambah ke Keranjang");
        addToCartBtn.addActionListener(e -> addSelectedProductToCart());
        catalogFooter.add(addToCartBtn);
        leftCard.add(catalogFooter, BorderLayout.SOUTH);

        // Panel Kanan: Keranjang & Pembayaran
        JPanel rightCard = createCardPanel(new BorderLayout(0, Theme.PADDING_SM));

        JPanel orderHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.PADDING_XS, 0));
        orderHeader.setOpaque(false);
        serviceTypeCombo = new JComboBox<>(ServiceType.values());
        serviceTypeCombo.setPreferredSize(new Dimension(130, Theme.CONTROL_HEIGHT));

        tableNumberField = new JTextField(8);
        tableNumberField.setPreferredSize(new Dimension(95, Theme.CONTROL_HEIGHT));
        tableNumberField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "No. Meja");

        serviceTypeCombo.addActionListener(e -> {
            boolean dineIn = serviceTypeCombo.getSelectedItem() == ServiceType.DINE_IN;
            tableNumberField.setEnabled(dineIn);
            if (!dineIn) {
                tableNumberField.setText("");
            }
        });

        JLabel srvLbl = new JLabel("Layanan:");
        srvLbl.setFont(Theme.FONT_BODY_BOLD);
        orderHeader.add(srvLbl);
        orderHeader.add(serviceTypeCombo);
        orderHeader.add(tableNumberField);
        rightCard.add(orderHeader, BorderLayout.NORTH);

        cartModel = new DefaultTableModel(new String[]{"Item & Varian", "Qty", "Harga", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartModel);
        Theme.styleTable(cartTable);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.getColumnModel().getColumn(1).setMaxWidth(55);

        JPanel cartCenter = new JPanel(new BorderLayout(0, Theme.PADDING_XS));
        cartCenter.setOpaque(false);
        cartCenter.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel cartControls = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.PADDING_XS, 0));
        cartControls.setOpaque(false);
        SecondaryButton plusBtn = new SecondaryButton("+ Qty");
        plusBtn.addActionListener(e -> changeCartQty(1));
        SecondaryButton minusBtn = new SecondaryButton("- Qty");
        minusBtn.addActionListener(e -> changeCartQty(-1));
        DangerButton removeBtn = new DangerButton("Hapus Item");
        removeBtn.addActionListener(e -> removeCartItem());
        SecondaryButton clearCartBtn = new SecondaryButton("Kosongkan");
        clearCartBtn.addActionListener(e -> {
            cartItems.clear();
            refreshCartTable();
        });
        cartControls.add(plusBtn);
        cartControls.add(minusBtn);
        cartControls.add(removeBtn);
        cartControls.add(clearCartBtn);
        cartCenter.add(cartControls, BorderLayout.SOUTH);
        rightCard.add(cartCenter, BorderLayout.CENTER);

        // Ringkasan pembayaran
        JPanel payBox = new JPanel(new GridBagLayout());
        payBox.setBackground(Theme.SECONDARY_BG);
        payBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        totalLabel = new JLabel("Rp0");
        totalLabel.setFont(Theme.FONT_TITLE);
        totalLabel.setForeground(Theme.PRIMARY);

        cashField = new RupiahField(12);
        cashField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateChangeLabel();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateChangeLabel();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateChangeLabel();
            }
        });

        changeLabel = new JLabel("Rp0");
        changeLabel.setFont(Theme.FONT_SUBTITLE);
        changeLabel.setForeground(Theme.SUCCESS);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.4;
        payBox.add(boldLabel("Total Tagihan"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.6;
        payBox.add(totalLabel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        payBox.add(boldLabel("Uang Tunai (Rp)"), gbc);
        gbc.gridx = 1;
        payBox.add(cashField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        payBox.add(boldLabel("Kembalian"), gbc);
        gbc.gridx = 1;
        payBox.add(changeLabel, gbc);

        PrimaryButton payBtn = new PrimaryButton("Bayar & Cetak Struk");
        payBtn.setPreferredSize(new Dimension(200, 42));
        payBtn.addActionListener(e -> processCheckout());
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 4, 2, 4);
        payBox.add(payBtn, gbc);

        rightCard.add(payBox, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftCard, rightCard);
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

    private void loadCategories() {
        try {
            List<Category> cats = appContext.getCategoryService().getAllCategories();
            categoryFilter.removeAllItems();
            categoryFilter.addItem(new CategoryItem(null, "Semua Kategori"));
            for (Category c : cats) {
                categoryFilter.addItem(new CategoryItem(c.getId(), c.getName()));
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat kategori: " + ex.getMessage());
        }
    }

    private void loadCatalog() {
        try {
            CategoryItem cat = (CategoryItem) categoryFilter.getSelectedItem();
            Integer catId = cat != null ? cat.id : null;
            catalogProducts = appContext.getProductService()
                    .searchProducts(searchField.getTrimmedText(), catId, Boolean.TRUE);
            catalogModel.setRowCount(0);
            for (Product p : catalogProducts) {
                catalogModel.addRow(new Object[]{
                        p.getName(),
                        p.getCategoryName() != null ? p.getCategoryName() : "-",
                        Theme.formatRupiah(p.getPrice()),
                        p.getStock()
                });
            }
        } catch (Exception ex) {
            Theme.showError(this, "Gagal memuat katalog menu: " + ex.getMessage());
        }
    }

    private void addSelectedProductToCart() {
        int row = catalogTable.getSelectedRow();
        if (row < 0 || row >= catalogProducts.size()) {
            Theme.showWarning(this, "Pilih menu terlebih dahulu dari daftar.");
            return;
        }
        Product selected = catalogProducts.get(row);
        int inCartQty = getCartQtyForProduct(selected.getId());
        if (selected.getStock() <= inCartQty) {
            Theme.showWarning(this, "Stok '" + selected.getName() + "' tidak mencukupi (tersedia: "
                    + selected.getStock() + ").");
            return;
        }

        try {
            Product fullProduct = appContext.getProductService().getProductById(selected.getId());
            List<ProductOptionGroup> groups = fullProduct.getOptionGroups();
            List<ProductOptionValue> chosenOptions = new ArrayList<>();

            if (groups != null && !groups.isEmpty()) {
                ProductOptionDialog dialog = new ProductOptionDialog(
                        SwingUtilities.getWindowAncestor(this), fullProduct, groups);
                dialog.setVisible(true);
                if (!dialog.isConfirmed()) {
                    return;
                }
                chosenOptions = dialog.getSelectedOptions();
            }

            BigDecimal unitPrice = fullProduct.calculatePriceWithOptions(chosenOptions);
            SaleDetail detail = new SaleDetail(
                    fullProduct.getId(),
                    fullProduct.getName(),
                    1,
                    unitPrice,
                    unitPrice);

            List<SaleDetailOption> optionSnapshots = new ArrayList<>();
            for (ProductOptionValue val : chosenOptions) {
                optionSnapshots.add(new SaleDetailOption(
                        val.getId(), val.getOptionName(), val.getAdditionalPrice()));
            }
            detail.setSelectedOptions(optionSnapshots);

            cartItems.add(detail);
            refreshCartTable();
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    private int getCartQtyForProduct(int productId) {
        int sum = 0;
        for (SaleDetail d : cartItems) {
            if (d.getProductId() == productId) {
                sum += d.getQuantity();
            }
        }
        return sum;
    }

    private void changeCartQty(int delta) {
        int row = cartTable.getSelectedRow();
        if (row < 0 || row >= cartItems.size()) {
            return;
        }
        SaleDetail item = cartItems.get(row);
        int nextQty = item.getQuantity() + delta;
        if (nextQty <= 0) {
            cartItems.remove(row);
        } else {
            item.setQuantity(nextQty);
            item.setSubtotal(item.getUnitPriceSnapshot().multiply(BigDecimal.valueOf(nextQty)));
        }
        refreshCartTable();
    }

    private void removeCartItem() {
        int row = cartTable.getSelectedRow();
        if (row >= 0 && row < cartItems.size()) {
            cartItems.remove(row);
            refreshCartTable();
        }
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (SaleDetail d : cartItems) {
            StringBuilder nameWithOpts = new StringBuilder(d.getProductNameSnapshot());
            if (d.getSelectedOptions() != null && !d.getSelectedOptions().isEmpty()) {
                nameWithOpts.append(" [");
                for (int i = 0; i < d.getSelectedOptions().size(); i++) {
                    if (i > 0) {
                        nameWithOpts.append(", ");
                    }
                    nameWithOpts.append(d.getSelectedOptions().get(i).getOptionNameSnapshot());
                }
                nameWithOpts.append("]");
            }
            BigDecimal sub = d.getUnitPriceSnapshot().multiply(BigDecimal.valueOf(d.getQuantity()));
            d.setSubtotal(sub);
            total = total.add(sub);

            cartModel.addRow(new Object[]{
                    nameWithOpts.toString(),
                    d.getQuantity(),
                    Theme.formatRupiah(d.getUnitPriceSnapshot()),
                    Theme.formatRupiah(sub)
            });
        }
        totalLabel.setText(Theme.formatRupiah(total));
        updateChangeLabel();
    }

    private BigDecimal computeCartTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleDetail d : cartItems) {
            total = total.add(d.getUnitPriceSnapshot().multiply(BigDecimal.valueOf(d.getQuantity())));
        }
        return total;
    }

    private void updateChangeLabel() {
        BigDecimal total = computeCartTotal();
        BigDecimal paid = cashField.parseAmountOrZero();
        BigDecimal diff = paid.subtract(total);
        if (diff.compareTo(BigDecimal.ZERO) < 0) {
            changeLabel.setForeground(Theme.ERROR);
            changeLabel.setText("Kurang " + Theme.formatRupiah(diff.abs()));
        } else {
            changeLabel.setForeground(Theme.SUCCESS);
            changeLabel.setText(Theme.formatRupiah(diff));
        }
    }

    private void processCheckout() {
        if (cartItems.isEmpty()) {
            Theme.showWarning(this, "Keranjang masih kosong.");
            return;
        }
        try {
            BigDecimal amountPaid = cashField.parseAmount("Uang tunai");
            ServiceType serviceType = (ServiceType) serviceTypeCombo.getSelectedItem();
            Sale saved = appContext.checkoutSale(
                    serviceType, tableNumberField.getText(), new ArrayList<>(cartItems), amountPaid);

            new ReceiptDialog(
                    SwingUtilities.getWindowAncestor(this),
                    appContext.getCafeSetting(),
                    saved,
                    saved.getPayment()).setVisible(true);

            cartItems.clear();
            cashField.setText("");
            tableNumberField.setText("");
            refreshCartTable();
            loadCatalog();
        } catch (Exception ex) {
            Theme.showError(this, ex.getMessage());
        }
    }

    @Override
    public void refreshData() {
        loadCategories();
        loadCatalog();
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
