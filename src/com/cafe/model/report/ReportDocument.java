package com.cafe.model.report;

import com.cafe.model.contract.Exportable;

import com.cafe.util.FormatUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representasi dokumen laporan tabular yang dapat diekspor ke format CSV maupun TXT
 * (menerapkan {@link Exportable}).
 */
public class ReportDocument implements Exportable {
    private final String title;
    private final String subtitle;
    private final String[] headers;
    private final List<String[]> rows;
    private final LocalDateTime generatedAt;

    public ReportDocument(String title, String[] headers, List<String[]> rows) {
        this(title, null, headers, rows);
    }

    public ReportDocument(String title, String subtitle, String[] headers, List<String[]> rows) {
        this.title = (title != null && !title.isBlank()) ? title.trim() : "Laporan Operasional Warkop Agam Medan";
        this.subtitle = subtitle != null ? subtitle.trim() : "";
        this.headers = headers != null ? headers.clone() : new String[0];
        this.rows = rows != null ? new ArrayList<>(rows) : new ArrayList<>();
        this.generatedAt = LocalDateTime.now();
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String[] getHeaders() {
        return headers.clone();
    }

    public List<String[]> getRows() {
        return Collections.unmodifiableList(rows);
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    @Override
    public String toCsv() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < headers.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(FormatUtil.escapeCsv(headers[i]));
        }
        sb.append('\n');

        for (String[] row : rows) {
            for (int i = 0; i < headers.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                String cell = (row != null && i < row.length && row[i] != null) ? row[i] : "";
                sb.append(FormatUtil.escapeCsv(cell));
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    @Override
    public String toPlainText() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================\n");
        sb.append("WARKOP AGAM MEDAN - ").append(title.toUpperCase()).append("\n");
        if (!subtitle.isBlank()) {
            sb.append(subtitle).append("\n");
        }
        sb.append("Dicetak pada: ").append(FormatUtil.formatDateTime(generatedAt)).append("\n");
        sb.append("========================================================================\n");

        for (int i = 0; i < headers.length; i++) {
            if (i > 0) {
                sb.append(" | ");
            }
            sb.append(headers[i]);
        }
        sb.append("\n------------------------------------------------------------------------\n");

        if (rows.isEmpty()) {
            sb.append("(Tidak ada data)\n");
        } else {
            for (String[] row : rows) {
                for (int i = 0; i < headers.length; i++) {
                    if (i > 0) {
                        sb.append(" | ");
                    }
                    String cell = (row != null && i < row.length && row[i] != null) ? row[i] : "-";
                    sb.append(cell);
                }
                sb.append('\n');
            }
        }
        sb.append("========================================================================\n");
        sb.append("Total baris: ").append(rows.size()).append("\n");
        return sb.toString();
    }
}
