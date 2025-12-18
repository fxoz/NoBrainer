package org.example;

import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import org.example.Openrouter.OpenrouterTab;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public class Main extends JFrame {
    public static SettingsTab settingsTab;

    public Main() {
        super("NoBrainer v2.5 - 2025 Dec");
        settingsTab = new SettingsTab();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        
        JMenuBar menuBar = new JMenuBar();

        JMenu menu = new JMenu("Tools");
        menuBar.add(menu);

        JMenuItem menuItem = new JMenuItem("Check API endpoint");
        menuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.ALT_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));
        menuItem.addActionListener((ActionEvent e) -> {
            new MenuTools().checkApiEndpoint(this);
        });
        menu.add(menuItem);

        setJMenuBar(menuBar);

        JTabbedPane tabbedPane = new JTabbedPane();
        ImageIcon icon = null;

        tabbedPane.addTab("LLM Analysis", icon, (new HomeTab().llmCheckerPanel),
                "Interface for analyzing LLM responses");
        tabbedPane.setMnemonicAt(0, KeyEvent.VK_1);

        tabbedPane.addTab("OpenRouter Models", icon, (new OpenrouterTab()).openrouterPanel,
                "Information about OpenRouter models");
        tabbedPane.setMnemonicAt(1, KeyEvent.VK_2);

        tabbedPane.addTab("Settings", icon, settingsTab.settingsPanel,
                "Application settings");
        tabbedPane.setMnemonicAt(2, KeyEvent.VK_0);

        add(tabbedPane, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    static void main() {
        FlatMacDarkLaf.setup();
        SwingUtilities.invokeLater(Main::new);
    }
}