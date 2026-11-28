package com.cafe.view.component.base;

import com.cafe.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.LayoutManager;

/**
 * Abstract base panel untuk halaman konten aplikasi agar memiliki header, padding,
 * dan perilaku refresh data yang seragam.
 */
public abstract class BasePanel extends JPanel {
    protected BasePanel() {
        this(new BorderLayout(0, Theme.PADDING_MD));
    }

    protected BasePanel(LayoutManager layout) {
        super(layout);
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                Theme.PADDING_LG, Theme.PADDING_LG, Theme.PADDING_LG, Theme.PADDING_LG));
    }

    /**
     * Membangun header halaman standar dengan judul, subjudul opsional, dan panel aksi kanan.
     */
    protected JPanel createPageHeader(String title, String subtitle, JPanel rightActions) {
        JPanel header = new JPanel(new BorderLayout(Theme.PADDING_MD, 0));
        header.setOpaque(false);

        JPanel titleBox = new JPanel(new BorderLayout(0, 2));
        titleBox.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.FOREGROUND);
        titleBox.add(titleLabel, BorderLayout.NORTH);

        if (subtitle != null && !subtitle.isBlank()) {
            JLabel subLabel = new JLabel(subtitle);
            subLabel.setFont(Theme.FONT_SMALL);
            subLabel.setForeground(Theme.MUTED_FOREGROUND);
            titleBox.add(subLabel, BorderLayout.SOUTH);
        }

        header.add(titleBox, BorderLayout.WEST);

        if (rightActions != null) {
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.PADDING_XS, 0));
            wrapper.setOpaque(false);
            wrapper.add(rightActions);
            header.add(wrapper, BorderLayout.EAST);
        }

        return header;
    }

    /**
     * Membungkus komponen ke dalam kartu permukaan putih dengan border halus.
     */
    protected JPanel createCardPanel(LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createEmptyBorder(
                        Theme.PADDING_MD, Theme.PADDING_MD, Theme.PADDING_MD, Theme.PADDING_MD)));
        return card;
    }

    /**
     * Dipanggil saat halaman ditampilkan agar data selalu sinkron dengan database.
     */
    public abstract void refreshData();
}
