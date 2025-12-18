package org.example.Openrouter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.SettingsUtils;

import javax.swing.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public final class OpenrouterData {
    public static Object[][] fetch(JPanel openrouterPanel) {
        try {
            String json = HttpClient.newHttpClient()
                .send(
                    HttpRequest.newBuilder(URI.create("https://openrouter.ai/api/v1/models")).GET().build(),
                    HttpResponse.BodyHandlers.ofString()
                )
                .body();

            JsonNode data = new ObjectMapper()
                .readTree(json)
                .get("data");

            if (data == null || !data.isArray()) {
                throw new IllegalStateException("Response does not contain 'data' array");
            }

            var rows = new ArrayList<Object[]>();
            String[] enabledModels = SettingsUtils.getEnabledOpenrouterModels();

            for (JsonNode n : data) {
                String id = n.path("id").asText("");
                int slash = id.indexOf('/');
                if (slash <= 0 || slash == id.length() - 1) continue;

                Set<String> sp = new HashSet<>();
                JsonNode arr = n.path("supported_parameters");
                if (arr.isArray()) for (JsonNode x : arr) sp.add(x.asText());

                String details = (sp.contains("reasoning") ? "R" : "")
                    + (sp.contains("include_reasoning") ? "I" : "")
                    + (sp.contains("tools") ? "T" : "")
                    + (sp.contains("structured_outputs") ? "S" : "")
                    + (sp.contains("response_format") ? "F" : "");

                float blendedPerMillion = -1;
                if (n.has("pricing") && n.get("pricing").has("prompt") && n.get("pricing").has("completion")) {
                    float promptCost = (float) n.get("pricing").get("prompt").asDouble(0);
                    float completionCost = (float) n.get("pricing").get("completion").asDouble(0);
                    blendedPerMillion = (promptCost + completionCost) * 1_000_000;
                    if (blendedPerMillion < 0) blendedPerMillion = 0;
                }

                rows.add(new Object[]{
                    java.util.Arrays.asList(enabledModels).contains(id),
                    id.substring(0, slash),
                    id.substring(slash + 1),
                    details,
                    blendedPerMillion
                });
            }

            return rows.toArray(Object[][]::new);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                openrouterPanel,
                "Failed to load models:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
            return new Object[0][0];
        }
    }
}
