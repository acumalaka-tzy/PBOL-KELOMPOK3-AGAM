package com.cafe.view.dialog;

import com.cafe.model.master.Product;
import com.cafe.model.master.ProductOptionGroup;
import com.cafe.model.master.ProductOptionValue;
import com.cafe.view.component.PrimaryButton;
import com.cafe.view.component.SecondaryButton;
import com.cafe.view.theme.Theme;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dialog pemilihan varian/opsi menu (panas/dingin, level pedas, porsi, topping)
 * beserta perhitungan harga akhir otomatis.
 */
public class ProductOptionDialog extends JDialog {
    private final Product product;
    private final Map<AbstractButton, ProductOptionValue> buttonToValue = new LinkedHashMap<>();
    private final List<ProductOptionGroup> groups;
    private final JLabel totalLabel;
    private boolean confirmed = false;
    private List<ProductOptionValue> selectedOptions = new ArrayList<>();

    public ProductOptionDialog(Window owner, Product product, List<ProductOptionGroup> groups) {
        super(owner, "Pilih Varian — " + product.getName(), ModalityType.APPLICATION_MODAL);
        this.product = product;
        this.groups = groups != null ? groups : new ArrayList<>();

        setSize(460, 500);
        setMinimumSize(new Dimension(380, 360));
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, Theme.PADDING_SM));
        getContentPane().setBackground(Theme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(Theme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        JLabel title = new JLabel(product.getName());
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.FOREGROUND);
        JLabel basePrice = new JLabel("Harga dasar: " + Theme.formatRupiah(product.getPrice()));
        basePrice.setFont(Theme.FONT_SMALL);
        basePrice.setForeground(Theme.MUTED_FOREGROUND);
        header.add(title, BorderLayout.NORTH);
        header.add(basePrice, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel groupsContainer = new JPanel();
        groupsContainer.setLayout(new BoxLayout(groupsContainer, BoxLayout.Y_AXIS));
        groupsContainer.setBackground(Theme.BACKGROUND);
        groupsContainer.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        for (ProductOptionGroup group : this.groups) {
            JPanel groupCard = new JPanel();
            groupCard.setLayout(new BoxLayout(groupCard, BoxLayout.Y_AXIS));
            groupCard.setBackground(Theme.SURFACE);
            groupCard.setAlignmentX(LEFT_ALIGNMENT);
            groupCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BORDER, 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)));

            String reqSuffix = group.isRequired() ? " (Wajib)" : " (Opsional)";
            JLabel groupTitle = new JLabel(group.getGroupName() + reqSuffix);
            groupTitle.setFont(Theme.FONT_BODY_BOLD);
            groupTitle.setForeground(Theme.FOREGROUND);
            groupCard.add(groupTitle);
            groupCard.add(Box.createVerticalStrut(6));

            boolean single = ProductOptionGroup.SELECTION_SINGLE.equalsIgnoreCase(group.getSelectionType());
            ButtonGroup btnGroup = single ? new ButtonGroup() : null;
            boolean firstSelected = false;

            for (ProductOptionValue val : group.getOptionValues()) {
                if (!val.isActive()) {
                    continue;
                }
                String addText = val.getAdditionalPrice().compareTo(BigDecimal.ZERO) > 0
                        ? " (+" + Theme.formatRupiah(val.getAdditionalPrice()) + ")"
                        : "";
                AbstractButton choice = single
                        ? new JRadioButton(val.getOptionName() + addText)
                        : new JCheckBox(val.getOptionName() + addText);
                choice.setFont(Theme.FONT_BODY);
                choice.setOpaque(false);
                choice.addActionListener(e -> updateTotalPreview());

                if (single) {
                    btnGroup.add(choice);
                    if (group.isRequired() && !firstSelected) {
                        choice.setSelected(true);
                        firstSelected = true;
                    }
                }
                buttonToValue.put(choice, val);
                groupCard.add(choice);
            }

            groupsContainer.add(groupCard);
            groupsContainer.add(Box.createVerticalStrut(10));
        }

        add(new JScrollPane(groupsContainer), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(Theme.PADDING_SM, 0));
        footer.setBackground(Theme.SURFACE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        totalLabel = new JLabel("Total: " + Theme.formatRupiah(product.getPrice()));
        totalLabel.setFont(Theme.FONT_SUBTITLE);
        totalLabel.setForeground(Theme.PRIMARY);
        footer.add(totalLabel, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.PADDING_XS, 0));
        btns.setOpaque(false);
        SecondaryButton cancelBtn = new SecondaryButton("Batal");
        cancelBtn.addActionListener(e -> dispose());
        PrimaryButton addBtn = new PrimaryButton("Tambah ke Keranjang");
        addBtn.addActionListener(e -> onConfirm());
        btns.add(cancelBtn);
        btns.add(addBtn);
        footer.add(btns, BorderLayout.EAST);

        add(footer, BorderLayout.SOUTH);
        updateTotalPreview();
    }

    private List<ProductOptionValue> collectSelected() {
        List<ProductOptionValue> list = new ArrayList<>();
        for (Map.Entry<AbstractButton, ProductOptionValue> entry : buttonToValue.entrySet()) {
            if (entry.getKey().isSelected()) {
                list.add(entry.getValue());
            }
        }
        return list;
    }

    private void updateTotalPreview() {
        BigDecimal total = product.calculatePriceWithOptions(collectSelected());
        totalLabel.setText("Total: " + Theme.formatRupiah(total));
    }

    private void onConfirm() {
        List<ProductOptionValue> chosen = collectSelected();
        for (ProductOptionGroup group : groups) {
            int count = 0;
            for (ProductOptionValue val : group.getOptionValues()) {
                if (chosen.contains(val)) {
                    count++;
                }
            }
            if (group.isRequired() && count < Math.max(1, group.getMinSelect())) {
                Theme.showWarning(this, "Pilihan '" + group.getGroupName() + "' wajib dipilih.");
                return;
            }
            if (group.getMaxSelect() > 0 && count > group.getMaxSelect()) {
                Theme.showWarning(this, "Pilihan '" + group.getGroupName()
                        + "' maksimal " + group.getMaxSelect() + " item.");
                return;
            }
        }
        this.selectedOptions = chosen;
        this.confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public List<ProductOptionValue> getSelectedOptions() {
        return selectedOptions;
    }
}
