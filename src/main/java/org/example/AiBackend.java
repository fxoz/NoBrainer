package org.example;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.http.StreamResponse;
import com.openai.models.chat.completions.ChatCompletionChunk;
import com.openai.models.chat.completions.ChatCompletionCreateParams;

import javax.swing.*;
import java.util.Objects;
import java.util.Optional;

public class AiBackend {
    void processChunk(int[] chunkCount, long[] timeToFirstChunk, double startTime, ChatCompletionChunk chunk, JTextArea outputTextArea, JTextArea analysisTextArea) {
        if (!chunk.isValid() || chunk.choices().isEmpty()) {
            SwingUtilities.invokeLater(() -> {
                outputTextArea.append("\n[Error: Invalid chunk received]");
            });
        }

        Optional<String> contentOptional = chunk.choices().getFirst().delta().content();
        contentOptional.ifPresent(content -> {
            System.out.println(content + "#");

            if (chunkCount[0] == 0) {
                timeToFirstChunk[0] = System.currentTimeMillis() - (long)startTime;
            }

            chunkCount[0]++;


            long now = System.currentTimeMillis();
            double elapsedSeconds = (now - startTime) / 1000.0;
            double elapsedSecondsSinceFirstToken = elapsedSeconds - (timeToFirstChunk[0] / 1000.0);
            double tps = elapsedSecondsSinceFirstToken > 0 ? chunkCount[0] / elapsedSecondsSinceFirstToken : 0;

            SwingUtilities.invokeLater(() -> {
                outputTextArea.append(content);

                analysisTextArea.setText("");
                analysisTextArea.append("\nTotal time: " + (now - startTime) + " ms");
                analysisTextArea.append("\nTime to first token: " + (timeToFirstChunk[0] >= 0 ? (timeToFirstChunk[0] + " ms") : "N/A"));
                analysisTextArea.append("\nTime since first token: " + (now - startTime - timeToFirstChunk[0]) + " ms");
                analysisTextArea.append("\n");
                analysisTextArea.append("\nTokens: " + chunkCount[0]);
                analysisTextArea.append("\nTokens per second: " + String.format("%.2f", tps));
                analysisTextArea.append("\n");

            });
        });
    }

    void run(JButton startButton, JComboBox modelChooser, JTextField inputText, JTextArea outputTextArea, JTextArea analysisTextArea) {
        try {
            OpenAIClient client = OpenAIOkHttpClient.builder().baseUrl(Utils.getValueOrDefault("openai.api.url", "https://api.openai.com/v1/"))
                    .apiKey(Utils.getValueOrDefault("openai.api.key", ""))
                    .build();
            System.out.println((String)modelChooser.getSelectedItem());

            ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                    .model((String) Objects.requireNonNull(modelChooser.getSelectedItem()))
                    .addUserMessage(inputText.getText())
                    .build();

            System.out.println("[<<<] " + inputText.getText());
            outputTextArea.setText("");

            final long startTime = System.currentTimeMillis();
            final int[] tokenCount = {0};
            final long[] timeToFirstToken = {0};

            try (StreamResponse<ChatCompletionChunk> streamResponse = client.chat().completions().createStreaming(params)) {
                streamResponse.stream().forEach(chunk -> {
                    processChunk(tokenCount, timeToFirstToken, startTime, chunk, outputTextArea, analysisTextArea);
                });

                SwingUtilities.invokeLater(() -> {
                    startButton.setEnabled(true);
                });

            }

        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                outputTextArea.append("\n\n--- EXCEPTION ---\n");
                outputTextArea.append(e.getMessage() != null ? e.getMessage() : e.getClass().getName());
                startButton.setEnabled(true);
            });
            e.printStackTrace();
        }
    }
}
