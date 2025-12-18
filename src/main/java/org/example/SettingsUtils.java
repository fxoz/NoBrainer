package org.example;

import org.example.Openrouter.OpenrouterTab;

import javax.swing.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Properties;

import static org.example.Utils.externalConfigPath;

public final class SettingsUtils {
    private SettingsUtils() {}

    private static final String OPENAI_API_KEY = "openai.api.key";
    private static final String OPENAI_API_URL = "openai.api.url";
    private static final String DEFAULT_OPENAI_URL = "https://api.openai.com/v1/";

    private static final String OPENROUTER_MODEL_PREFIX = "openrouter.model.";
    private static final String OPENROUTER_MODEL_SUFFIX = ".enabled";

    public static void loadValues(JPasswordField passwordField, JTextField apiUrlField) {
        passwordField.setText(Utils.getValueOrDefault(OPENAI_API_KEY, ""));
        apiUrlField.setText(Utils.getValueOrDefault(OPENAI_API_URL, DEFAULT_OPENAI_URL));
    }

    public static void saveValues(JPanel settingsPanel, JPasswordField passwordField, JTextField apiUrlField) {
        Properties props = loadProperties();

        props.setProperty(OPENAI_API_KEY, new String(passwordField.getPassword()));
        props.setProperty(OPENAI_API_URL, apiUrlField.getText());

        try {
            storeProperties(props);
            showInfo(settingsPanel, "Configuration saved successfully.", "Success");
        } catch (IOException e) {
            e.printStackTrace();
            showError(settingsPanel, "Error saving configuration: " + e.getMessage(), "Error");
        }
    }

    public static void updateOpenrouterModelUsage(String modelId, boolean enabled) {
        Properties props = loadProperties();
        String key = openrouterModelKey(modelId);

        if (enabled) {
            props.setProperty(key, "true");
        } else {
            props.remove(key);
        }

        storeQuietly(props);
        refreshModelsUI();
    }

    public static void clearAllOpenrouterModels() {
        Properties props = loadProperties();

        var keysToRemove = props.stringPropertyNames().stream()
                .filter(SettingsUtils::isOpenrouterModelEnabledKey)
                .toList();

        keysToRemove.forEach(props::remove);

        storeQuietly(props);

        OpenrouterTab.disableAllModels();
        refreshModelsUI();
    }

    public static String[] getEnabledOpenrouterModels() {
        Properties props = loadProperties();

        return props.stringPropertyNames().stream()
                .filter(SettingsUtils::isOpenrouterModelEnabledKey)
                .map(SettingsUtils::extractModelIdFromKey)
                .toArray(String[]::new);
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        if (!Files.exists(externalConfigPath)) return props;

        try (InputStream input = Files.newInputStream(externalConfigPath)) {
            props.load(input);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return props;
    }

    private static void storeProperties(Properties props) throws IOException {
        try (OutputStream output = Files.newOutputStream(externalConfigPath)) {
            props.store(output, "User configuration");
        }
    }

    private static void storeQuietly(Properties props) {
        try {
            storeProperties(props);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String openrouterModelKey(String modelId) {
        return OPENROUTER_MODEL_PREFIX + modelId + OPENROUTER_MODEL_SUFFIX;
    }

    private static boolean isOpenrouterModelEnabledKey(String key) {
        return key.startsWith(OPENROUTER_MODEL_PREFIX) && key.endsWith(OPENROUTER_MODEL_SUFFIX);
    }

    private static String extractModelIdFromKey(String key) {
        return key.substring(
                OPENROUTER_MODEL_PREFIX.length(),
                key.length() - OPENROUTER_MODEL_SUFFIX.length()
        );
    }

    private static void refreshModelsUI() {
        Main.settingsTab.refreshModelsList();
    }

    private static void showInfo(JComponent parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private static void showError(JComponent parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }
}
