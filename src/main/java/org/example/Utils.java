package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class Utils {
    public static final String CONFIG_FILENAME = "config.properties";
    public static final Path externalConfigPath = Path.of(CONFIG_FILENAME);

    static public InputStream loadConfigInputStream() throws IOException {
        if (Files.exists(externalConfigPath)) {
            return Files.newInputStream(externalConfigPath);
        }

        return Utils.class.getClassLoader().getResourceAsStream(CONFIG_FILENAME);
    }

    static public String getValueOrDefault(String key, String defaultValue) {
        try (InputStream input = loadConfigInputStream()) {
            if (input != null) {
                java.util.Properties props = new java.util.Properties();
                props.load(input);
                return props.getProperty(key, defaultValue);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return defaultValue;
    }
}
