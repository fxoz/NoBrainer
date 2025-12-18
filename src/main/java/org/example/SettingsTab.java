package org.example;

import org.example.Openrouter.OpenrouterTab;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;


public class SettingsTab {
    public JPanel settingsPanel;
    private JPasswordField passwordField;
    private JTextField apiUrlField;
    private JFormattedTextField modelsListField;

    public void refreshModelsList() {
        String[] enabledModels = SettingsUtils.getEnabledOpenrouterModels();
        StringBuilder modelsText = new StringBuilder();

        if (enabledModels.length == 0) modelsText.append(" - none - ");
        else {
            for (String model : enabledModels) {
                modelsText.append(model).append(", ");
            }
            modelsText.setLength(modelsText.length() - 2);
        }

        modelsListField.setText(modelsText.toString());
    }

    public SettingsTab() {
        settingsPanel = new JPanel(new BorderLayout());
        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));
        fieldsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel apiKeyPanel = new JPanel(new BorderLayout());
        apiKeyPanel.setBorder(new TitledBorder("OpenAI API Key"));
        this.passwordField = new JPasswordField(20);
        apiKeyPanel.add(passwordField, BorderLayout.CENTER);
        fieldsPanel.add(apiKeyPanel);
        fieldsPanel.add(Box.createVerticalStrut(10));

        JPanel apiUrlPanel = new JPanel(new BorderLayout());
        apiUrlPanel.setBorder(new TitledBorder("OpenAI API URL"));
        this.apiUrlField = new JTextField(20);
        apiUrlPanel.add(apiUrlField, BorderLayout.CENTER);
        apiUrlPanel.setToolTipText("Format: https://api.openai.com/v1");
        fieldsPanel.add(apiUrlPanel);

        // Models List
        modelsListField = new JFormattedTextField();
        modelsListField.setEditable(false);

        String[] enabledModels = SettingsUtils.getEnabledOpenrouterModels();
        StringBuilder modelsText = new StringBuilder();
        if (enabledModels.length == 0) modelsText.append(" - none - ");
        else {
            for (String model : enabledModels) {
                modelsText.append(model).append(", ");
            }
            modelsText.setLength(modelsText.length() - 2);
        }

        modelsListField.setText(modelsText.toString());
        modelsListField.setBorder(new TitledBorder("Enabled Models"));
        modelsListField.setBorder(BorderFactory.createCompoundBorder(
                modelsListField.getBorder(),
                BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        modelsListField.setToolTipText("Change enabled models in the OpenRouter tab.");
        fieldsPanel.add(Box.createVerticalStrut(10));
        fieldsPanel.add(modelsListField);

        JButton clearModelsButton = new JButton("Clear all models");
        clearModelsButton.addActionListener(e -> {
            SettingsUtils.clearAllOpenrouterModels();
            refreshModelsList();
        });
        JPanel clearButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        clearButtonPanel.add(clearModelsButton);
        fieldsPanel.add(Box.createVerticalStrut(5));
        fieldsPanel.add(clearButtonPanel);

        settingsPanel.add(fieldsPanel, BorderLayout.NORTH);

        // BOTTOM

        JButton saveButton = new JButton("Save");
        saveButton.setBackground(UIManager.getColor("Component.accentColor"));
        saveButton.addActionListener(e -> SettingsUtils.saveValues(settingsPanel, passwordField, apiUrlField));

        JButton importButton = new JButton("Revert changes");
        importButton.addActionListener(e -> SettingsUtils.loadValues(passwordField, apiUrlField));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(saveButton);
        bottom.add(importButton);

        settingsPanel.add(bottom, BorderLayout.SOUTH);

        SettingsUtils.loadValues(passwordField, apiUrlField);
    }
}
