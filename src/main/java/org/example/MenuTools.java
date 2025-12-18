package org.example;

import javax.swing.*;
import java.net.URI;
import java.net.http.HttpRequest;

public class MenuTools {
    public void checkApiEndpoint(JFrame parentFrame) {
        String apiUrl = Utils.getValueOrDefault("openai.api.url", "https://api.openai.com/v1/");

        try {
            HttpRequest request = HttpRequest.newBuilder().uri(new URI(apiUrl)).GET().build();
            java.net.http.HttpResponse<String> response = java.net.http.HttpClient.newHttpClient().send(request, java.net.http.HttpResponse.BodyHandlers.ofString());

            JOptionPane.showMessageDialog(parentFrame,
                    "API endpoint is reachable.\nResponse code: " + response.statusCode(),
                    "API Endpoint Check",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parentFrame,
                    "Failed to reach API endpoint:\n" + ex.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

}
