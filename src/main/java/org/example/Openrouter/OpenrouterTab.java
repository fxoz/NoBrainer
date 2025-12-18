package org.example.Openrouter;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

import static org.example.SettingsUtils.updateOpenrouterModelUsage;

public class OpenrouterTab {
    public JPanel openrouterPanel;

    private static DefaultTableModel tableModel;
    private static final int USE_COL = 0;

    public static void disableAllModels() {
        if (tableModel == null) return;

        SwingUtilities.invokeLater(() -> {
            for (int row = 0; row < tableModel.getRowCount(); row++) {
                Boolean current = (Boolean) tableModel.getValueAt(row, USE_COL);
                if (Boolean.TRUE.equals(current)) {
                    tableModel.setValueAt(Boolean.FALSE, row, USE_COL);
                }
            }
        });
    }

    public OpenrouterTab() {
        openrouterPanel = new JPanel(new BorderLayout());

        Integer[] numericColumns = {4};

        String[] columnNames = {"Use", "Provider", "Model", "Details", "$ blended/1M"};

        DefaultTableModel model = new DefaultTableModel(OpenrouterData.fetch(openrouterPanel), columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == USE_COL;
            }
            @Override public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == USE_COL)  return Boolean.class;
                if (java.util.Arrays.asList(numericColumns).contains(columnIndex)) return Float.class;
                return String.class;
            }
        };

        tableModel = model;

        model.addTableModelListener(e -> {
            if (e.getType() != javax.swing.event.TableModelEvent.UPDATE) return;

            int row = e.getFirstRow();
            int col = e.getColumn();
            if (col != USE_COL || row < 0) return;

            Boolean checked = (Boolean) model.getValueAt(row, USE_COL);

            String provider = (String) model.getValueAt(row, 1);
            String modelName = (String) model.getValueAt(row, 2);
            String fullModelId = provider + "/" + modelName;

            updateOpenrouterModelUsage(fullModelId, checked);
        });

        JTable infoTable = new JTable(model);
        infoTable.setFillsViewportHeight(true);
        infoTable.getColumnModel().getColumn(USE_COL).setPreferredWidth(45);
        infoTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        infoTable.getColumnModel().getColumn(2).setPreferredWidth(250);
        infoTable.getColumnModel().getColumn(4).setPreferredWidth(100);

        infoTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableRowSorter<TableModel> sorter = new TableRowSorter<>(model);
        OpenrouterSearch.init(openrouterPanel, model, sorter);
        infoTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(infoTable);
        JPanel fieldsPanel = new JPanel(new BorderLayout());
        fieldsPanel.add(scrollPane, BorderLayout.CENTER);
        fieldsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        openrouterPanel.add(fieldsPanel, BorderLayout.CENTER);
    }
}
