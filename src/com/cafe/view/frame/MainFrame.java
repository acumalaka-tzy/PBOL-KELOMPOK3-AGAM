package com.cafe.view.frame;

import com.cafe.model.Feature;
import com.cafe.model.User;
import com.cafe.view.AppContext;
import com.cafe.view.component.DangerButton;
import com.cafe.view.component.base.BasePanel;
import com.cafe.view.dialog.CafeSettingDialog;
import com.cafe.view.panel.CategoryPanel;
import com.cafe.view.panel.DashboardPanel;
import com.cafe.view.panel.PosPanel;
import com.cafe.view.panel.ProductPanel;
import com.cafe.view.panel.PurchasePanel;
import com.cafe.view.panel.ReportPanel;
import com.cafe.view.panel.StockPanel;
import com.cafe.view.panel.SupplierPanel;
import com.cafe.view.panel.UserPanel;
import com.cafe.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Jendela utama aplikasi dengan JMenuBar, sidebar navigasi berbasis hak akses,
 * dan CardLayout untuk perpindahan halaman yang responsif.
 */
public class MainFrame extends JFrame {
    public static final String PAGE_DASHBOARD = "DASHBOARD";
    public static final String PAGE_POS = "POS";
    public static final String PAGE_CATEGORY = "CATEGORY";
    public static final String PAGE_PRODUCT = "PRODUCT";
    public static final String PAGE_SUPPLIER = "SUPPLIER";
    public static final String PAGE_USER = "USER";
    public static final String PAGE_PURCHASE = "PURCHASE";
    public static final String PAGE_STOCK = "STOCK";
    public static final String PAGE_REPORT = "REPORT";

    private static final Color SIDEBAR_ACTIVE = Theme.PRIMARY;
    private static final Color SIDEBAR_TEXT = new Color(0xF1, 0xEA, 0xE0);
    private static final Color SIDEBAR_MUTED = new Color(0xB8, 0xA9, 0x9E);

    private final AppContext appContext;
    private final User currentUser;
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final JPanel navListPanel;

    private final Map<String, BasePanel> pages = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String currentPageKey;

    public MainFrame(AppContext appContext, User currentUser) {
        this.appContext = appContext;
        this.currentUser = currentUser;

        setTitle("Warkop Agam Medan — POS & Manajemen Kafe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BACKGROUND);

        navListPanel = new JPanel();
        navListPanel.setLayout(new BoxLayout(navListPanel, BoxLayout.Y_AXIS));
        navListPanel.setOpaque(false);

        add(buildSidebar(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        registerAccessiblePages();
        setJMenuBar(buildMenuBar());

        if (!pages.isEmpty()) {
            String firstKey = pages.keySet().iterator().next();
            navigateTo(firstKey);
        }
    }

    private void registerAccessiblePages() {
        if (hasAccess(Feature.DASHBOARD)) {
            addPage(PAGE_DASHBOARD, "Dashboard", new DashboardPanel(appContext));
        }
        if (hasAccess(Feature.POS_SALES)) {
            addPage(PAGE_POS, "POS Kasir", new PosPanel(appContext));
        }
        if (hasAccess(Feature.MASTER_CATEGORY)) {
            addPage(PAGE_CATEGORY, "Kategori", new CategoryPanel(appContext));
        }
        if (hasAccess(Feature.MASTER_PRODUCT)) {
            addPage(PAGE_PRODUCT, "Produk & Menu", new ProductPanel(appContext));
        }
        if (hasAccess(Feature.MASTER_SUPPLIER)) {
            addPage(PAGE_SUPPLIER, "Supplier", new SupplierPanel(appContext));
        }
        if (hasAccess(Feature.USER_MANAGEMENT)) {
            addPage(PAGE_USER, "Pengguna", new UserPanel(appContext));
        }
        if (hasAccess(Feature.STOCK_PURCHASE)) {
            addPage(PAGE_PURCHASE, "Pembelian Stok", new PurchasePanel(appContext));
        }
        if (hasAccess(Feature.STOCK_ADJUSTMENT)) {
            addPage(PAGE_STOCK, "Manajemen Stok", new StockPanel(appContext));
        }
        if (hasAccess(Feature.TRANSACTION_HISTORY)) {
            addPage(PAGE_REPORT, "Laporan & Riwayat", new ReportPanel(appContext));
        }
    }

    protected void addPage(String key, String label, BasePanel panel) {
        pages.put(key, panel);
        contentPanel.add(panel, key);

        JButton navBtn = createSidebarButton(label);
        navBtn.addActionListener(e -> navigateTo(key));
        navButtons.put(key, navBtn);
        navListPanel.add(navBtn);
        navListPanel.add(Box.createVerticalStrut(4));
    }

    private boolean hasAccess(Feature feature) {
        return appContext.getAuthService().hasAccess(feature);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, Theme.PADDING_MD));
        sidebar.setBackground(Theme.BRAND_DARK);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 16, 14));

        // Brand header
        JPanel brandBox = new JPanel(new BorderLayout(0, 2));
        brandBox.setOpaque(false);
        brandBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BRAND_DARK_BORDER),
                BorderFactory.createEmptyBorder(0, 4, 14, 4)));

        JLabel brandName = new JLabel("WARKOP AGAM");
        brandName.setFont(Theme.FONT_SUBTITLE);
        brandName.setForeground(Color.WHITE);

        JLabel brandSub = new JLabel("POS & Manajemen Kafe");
        brandSub.setFont(Theme.FONT_SMALL);
        brandSub.setForeground(SIDEBAR_MUTED);

        brandBox.add(brandName, BorderLayout.NORTH);
        brandBox.add(brandSub, BorderLayout.SOUTH);
        sidebar.add(brandBox, BorderLayout.NORTH);

        sidebar.add(navListPanel, BorderLayout.CENTER);

        // User info & logout
        JPanel footer = new JPanel(new BorderLayout(0, Theme.PADDING_SM));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BRAND_DARK_BORDER),
                BorderFactory.createEmptyBorder(12, 4, 0, 4)));

        JPanel userBox = new JPanel(new BorderLayout(0, 2));
        userBox.setOpaque(false);
        JLabel nameLabel = new JLabel(currentUser.getFullName());
        nameLabel.setFont(Theme.FONT_BODY_BOLD);
        nameLabel.setForeground(Color.WHITE);

        JLabel roleLabel = new JLabel("Role: " + currentUser.getRole().getDisplayName());
        roleLabel.setFont(Theme.FONT_SMALL);
        roleLabel.setForeground(SIDEBAR_MUTED);

        userBox.add(nameLabel, BorderLayout.NORTH);
        userBox.add(roleLabel, BorderLayout.SOUTH);

        DangerButton logoutBtn = new DangerButton("Logout");
        logoutBtn.addActionListener(e -> performLogout());

        footer.add(userBox, BorderLayout.NORTH);
        footer.add(logoutBtn, BorderLayout.SOUTH);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setForeground(SIDEBAR_TEXT);
        btn.setBackground(Theme.BRAND_DARK);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(200, 40));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return btn;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Aplikasi");
        JMenuItem refreshItem = new JMenuItem("Segarkan Halaman");
        refreshItem.addActionListener(e -> refreshCurrentPage());
        fileMenu.add(refreshItem);
        if (currentUser.isAdmin()) {
            JMenuItem settingItem = new JMenuItem("Pengaturan Kafe & Struk");
            settingItem.addActionListener(e -> new CafeSettingDialog(this, appContext).setVisible(true));
            fileMenu.add(settingItem);
        }
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> performLogout());
        JMenuItem exitItem = new JMenuItem("Keluar");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.addSeparator();
        fileMenu.add(logoutItem);
        fileMenu.add(exitItem);

        JMenu navMenu = new JMenu("Navigasi");
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JMenuItem item = new JMenuItem(entry.getValue().getText());
            item.addActionListener(e -> navigateTo(entry.getKey()));
            navMenu.add(item);
        }

        JMenu helpMenu = new JMenu("Bantuan");
        JMenuItem aboutItem = new JMenuItem("Tentang Warkop Agam POS");
        aboutItem.addActionListener(e -> Theme.showSuccess(this,
                "Warkop Agam Medan — Cafe Management & POS\n"
                        + "Login sebagai: " + currentUser.getFullName()
                        + " (" + currentUser.getRole().getDisplayName() + ")"));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(navMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    public void navigateTo(String pageKey) {
        BasePanel target = pages.get(pageKey);
        if (target == null) {
            return;
        }
        currentPageKey = pageKey;
        cardLayout.show(contentPanel, pageKey);
        target.refreshData();

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(pageKey);
            JButton btn = entry.getValue();
            btn.setBackground(active ? SIDEBAR_ACTIVE : Theme.BRAND_DARK);
            btn.setForeground(active ? Color.WHITE : SIDEBAR_TEXT);
        }
    }

    private void refreshCurrentPage() {
        if (currentPageKey != null && pages.containsKey(currentPageKey)) {
            pages.get(currentPageKey).refreshData();
        }
    }

    private void performLogout() {
        if (Theme.confirm(this, "Apakah Anda yakin ingin logout?")) {
            appContext.getAuthService().logout();
            new LoginFrame(appContext).setVisible(true);
            dispose();
        }
    }
}
