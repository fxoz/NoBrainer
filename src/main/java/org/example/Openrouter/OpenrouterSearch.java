package org.example.Openrouter;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

public final class OpenrouterSearch {
    private static String normalize(String s) {
        if (s == null) return "";
        return s.replaceAll("[^A-Za-z0-9]", "").toLowerCase();
    }

    public static void init(JPanel openrouterPanel, TableModel model, TableRowSorter<TableModel> sorter) {
        JLabel searchLabel = new JLabel("Search " + model.getRowCount() + " models: ");

        JTextField searchField = new JTextField();
        JPanel topPanel = new JPanel(new BorderLayout(6, 0));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        topPanel.add(searchLabel, BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);
        openrouterPanel.add(topPanel, BorderLayout.NORTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                final String raw = searchField.getText();
                final String normalized = normalize(raw);
                if (normalized.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(new RowFilter<>() {
                        @Override
                        public boolean include(Entry<? extends TableModel, ? extends Integer> entry) {
                            String prov = normalize(entry.getStringValue(1));
                            String model = normalize(entry.getStringValue(2));
                            return prov.contains(normalized) || model.contains(normalized);
                        }
                    });

                    searchLabel.setText("Search " + sorter.getViewRowCount() + " of " + model.getRowCount() + " models: ");
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) { update(); }

            @Override
            public void removeUpdate(DocumentEvent e) { update(); }

            @Override
            public void changedUpdate(DocumentEvent e) { update(); }
        });
    }
}
