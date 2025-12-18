package org.example;

import javax.swing.*;
import java.awt.*;

public class HomeTab {
    private final JTextArea outputTextArea, analysisTextArea;
    private final JButton startButton;
    private final JTextField inputText;
    private final JComboBox<String> modelChooser;
    public final JPanel llmCheckerPanel;

    private void startStreaming() {
        startButton.setEnabled(false);
        new Thread(() -> {
            new AiBackend().run(startButton, modelChooser, inputText, outputTextArea, analysisTextArea);
        }).start();
        startButton.setEnabled(true);
    }

    public HomeTab() {
        outputTextArea = new JTextArea("LLM response will show up here.", 15, 40);
        outputTextArea.setToolTipText("LLM response");
        outputTextArea.setEditable(false);
        outputTextArea.setLineWrap(true);
        outputTextArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(outputTextArea);

        this.analysisTextArea = new JTextArea("Analysis will show up here.");
        analysisTextArea.setToolTipText("Response analysis");
        analysisTextArea.setEditable(false);
        analysisTextArea.setLineWrap(true);
        analysisTextArea.setWrapStyleWord(true);

        JPanel resultPanel = new JPanel();
        resultPanel.setLayout(new GridLayout(2, 1, 5, 5));
        resultPanel.add(scrollPane);
        resultPanel.add(analysisTextArea);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(1, 3, 5, 5));
        inputPanel.setToolTipText("Input message");

        this.inputText = new JTextField(40);
        inputText.setToolTipText("User message input");

        startButton = new JButton("Ask");
        startButton.addActionListener(e -> startStreaming());

        String[] models = {
                "x-ai/grok-4-fast",
                "openai/gpt-oss-20B",
                "openai/gpt-oss-120b",
        };
        this.modelChooser = new JComboBox<>(models);
        modelChooser.setToolTipText("Model");

        inputPanel.add(inputText);
        inputPanel.add(modelChooser);
        inputPanel.add(startButton);

        this.llmCheckerPanel = new JPanel(new BorderLayout());
        llmCheckerPanel.add(inputPanel, BorderLayout.NORTH);
        llmCheckerPanel.add(resultPanel, BorderLayout.CENTER);
    }
}
