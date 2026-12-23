package com.joysistvi.libraryinventory.ui;

import java.util.ArrayList;
import java.util.List;

public class ConsoleGrid {
    public enum Align { LEFT, RIGHT }

    private final List<String> headers;
    private final List<Integer> maxWidths;
    private final List<Align> aligns;
    private final List<List<String>> rows = new ArrayList<>();
    private boolean showTotal = true;

    public ConsoleGrid(List<String> headers, List<Integer> maxWidths, List<Align> aligns) {
        this.headers = headers;
        this.maxWidths = maxWidths;
        this.aligns = aligns;
    }

    public ConsoleGrid showTotal(boolean showTotal) {
        this.showTotal = showTotal;
        return this;
    }

    public void addRow(String... cells) {
        List<String> row = new ArrayList<>(headers.size());
        for (int i = 0; i < headers.size(); i++) {
            String raw = i < cells.length ? cells[i] : null;
            int cap = i < maxWidths.size() ? maxWidths.get(i) : Integer.MAX_VALUE;
            row.add(truncate(safe(raw), cap));
        }
        rows.add(row);
    }

    public void print() {
        if (headers.isEmpty()) {
            return;
        }

        int cols = headers.size();
        int[] widths = new int[cols];
        for (int i = 0; i < cols; i++) {
            widths[i] = safe(headers.get(i)).length();
        }
        for (List<String> row : rows) {
            for (int i = 0; i < cols; i++) {
                String cell = i < row.size() ? row.get(i) : "";
                widths[i] = Math.max(widths[i], cell.length());
            }
        }

        String top = buildBorder('┌', '┬', '┐', widths);
        String sep = buildBorder('├', '┼', '┤', widths);
        String bot = buildBorder('└', '┴', '┘', widths);

        System.out.println(top);
        printRow(headers, widths, true);
        System.out.println(sep);
        for (List<String> row : rows) {
            printRow(row, widths, false);
        }
        System.out.println(bot);
        if (showTotal) {
            System.out.println("Total: " + rows.size());
        }
    }

    private void printRow(List<String> cells, int[] widths, boolean isHeader) {
        StringBuilder sb = new StringBuilder("│");
        for (int i = 0; i < widths.length; i++) {
            String cell = i < cells.size() ? safe(cells.get(i)) : "";
            Align align = (!isHeader && i < aligns.size()) ? aligns.get(i) : Align.LEFT;
            int pad = Math.max(0, widths[i] - cell.length());
            if (align == Align.RIGHT) {
                sb.append(" ").append(" ".repeat(pad)).append(cell).append(" │");
            } else {
                sb.append(" ").append(cell).append(" ".repeat(pad)).append(" │");
            }
        }
        System.out.println(sb);
    }

    private static String buildBorder(char left, char mid, char right, int[] widths) {
        StringBuilder sb = new StringBuilder().append(left);
        for (int i = 0; i < widths.length; i++) {
            sb.append("─".repeat(widths[i] + 2));
            if (i < widths.length - 1) {
                sb.append(mid);
            }
        }
        return sb.append(right).toString();
    }

    private static String safe(String value) {
        return (value == null || value.isBlank()) ? "N/A" : value.replaceAll("\\r?\\n", " ");
    }

    private static String truncate(String value, int maxLength) {
        if (value.length() <= maxLength) {
            return value;
        }
        return maxLength > 3 ? value.substring(0, maxLength - 3) + "..." : value.substring(0, maxLength);
    }
}