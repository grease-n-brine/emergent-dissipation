package greasenbrine.affinitybias.ui.simulation;

import java.awt.Color;
import java.awt.Component;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import greasenbrine.affinitybias.config.AffinityParameters;
import greasenbrine.affinitybias.rule.InteractionMatrix;

final class VectorEditor {
    private VectorEditor() {
    }

    /**
     * Opens the type-by-type grid.
     *
     * @param parent component the dialog sits over
     * @param parameters values currently in the sidebar
     * @return the updated hand-set pairs, or null if cancelled
     */
    static Map<String, Double> edit(Component parent, AffinityParameters parameters) {
        InteractionMatrix matrix = new InteractionMatrix(parameters);
        JTable inner = grid(matrix, parameters.typeCount(), true);
        JTable outer = grid(matrix, parameters.typeCount(), false);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inner", new JScrollPane(inner));
        tabs.addTab("Outer", new JScrollPane(outer));
        if (JOptionPane.showConfirmDialog(parent, tabs, "Interaction vectors", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return null;
        }
        Map<String, Double> overrides = new TreeMap<>(parameters.overrides());
        store(overrides, "inner", inner, matrix, true);
        store(overrides, "outer", outer, matrix, false);
        return overrides;
    }

    static JTable grid(InteractionMatrix matrix, int count, boolean innerBand) {
        Object[] header = new Object[count + 1];
        Object[][] rows = new Object[count][count + 1];
        header[0] = "type";
        for (int p = 0; p < count; p++) {
            header[p + 1] = p;
            rows[p][0] = p;
            for (int q = 0; q < count; q++) {
                rows[p][q + 1] = format(matrix.coefficient(p, q, innerBand));
            }
        }
        DefaultTableModel model = new DefaultTableModel(rows, header) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column > 0;
            }
        };
        // Keep the grid symmetric while typing.
        model.addTableModelListener(event -> {
            int row = event.getFirstRow(), column = event.getColumn();
            Object value = model.getValueAt(row, column);
            if (!value.equals(model.getValueAt(column - 1, row + 1))) {
                model.setValueAt(value, column - 1, row + 1);
            }
        });
        JTable table = new JTable(model);
        table.getColumnModel().getColumn(0).setCellRenderer((source, value, selected, focused, row, column) -> {
            JLabel label = new JLabel(" " + value);
            label.setOpaque(true);
            label.setBackground(NodeFieldPanel.PALETTE[row]);
            label.setForeground(Color.WHITE);
            return label;
        });
        return table;
    }

    /** Records each edited cell as a hand-set pair. A cleared cell goes back to its generated value. */
    static void store(Map<String, Double> overrides, String band, JTable table, InteractionMatrix matrix,
            boolean innerBand) {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        for (int p = 0; p < table.getRowCount(); p++) {
            for (int q = p; q < table.getRowCount(); q++) {
                String typed = table.getValueAt(p, q + 1).toString().trim();
                if (typed.equals(format(matrix.coefficient(p, q, innerBand)))) {
                    continue;
                }
                overrides.remove(band + "_" + q + "_" + p);
                if (typed.isEmpty()) {
                    overrides.remove(band + "_" + p + "_" + q);
                } else {
                    overrides.put(band + "_" + p + "_" + q, Double.parseDouble(typed));
                }
            }
        }
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.3f", value);
    }
}
